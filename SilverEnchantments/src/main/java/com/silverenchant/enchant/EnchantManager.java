package com.silverenchant.enchant;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.effect.Trigger;
import com.silverenchant.expression.Expressions;
import com.silverenchant.util.ItemUtils;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

public final class EnchantManager {

    private final SilverEnchantments plugin;
    private final Map<String, EnchantDefinition> enchants = new LinkedHashMap<>();
    private final Map<String, String> aliases = new HashMap<>();

    public EnchantManager(SilverEnchantments plugin) {
        this.plugin = plugin;
    }

    // ------------------------------------------------------------------
    // 加载
    // ------------------------------------------------------------------

    public void load() {
        enchants.clear();
        aliases.clear();

        File directory = new File(plugin.getDataFolder(), "enchants");
        if (!directory.exists() && !directory.mkdirs()) {
            plugin.getLogger().severe("无法创建 enchants 目录");
            return;
        }

        saveDefaults(directory);

        List<File> files = new ArrayList<>();
        collectFiles(directory, files);
        if (files.isEmpty()) {
            plugin.getLogger().warning("enchants 目录中没有找到任何 .yml 配置");
        }

        for (File file : files) {
            try {
                EnchantDefinition definition = parse(file);
                if (definition == null) {
                    continue;
                }
                if (enchants.containsKey(definition.id())) {
                    plugin.getLogger().warning("附魔 ID 重复，已跳过: " + definition.id() + " (" + file.getName() + ")");
                    continue;
                }
                enchants.put(definition.id(), definition);
                registerAlias(definition.id(), definition.id());
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("解析附魔配置失败 " + file.getName() + ": " + exception.getMessage());
                if (plugin.config() != null && plugin.config().debug()) {
                    exception.printStackTrace();
                }
            }
        }

        File legacy = new File(plugin.getDataFolder(), "enchants.yml");
        if (legacy.exists()) {
            plugin.getLogger().warning("检测到旧版 enchants.yml，v2 起附魔定义已迁移到 enchants/ 目录，旧文件不会被读取。");
        }

        plugin.getLogger().info("已加载 " + enchants.size() + " 个自定义附魔");
    }

    private void collectFiles(File directory, List<File> output) {
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                collectFiles(child, output);
            } else if (child.getName().toLowerCase(Locale.ROOT).endsWith(".yml")) {
                output.add(child);
            }
        }
    }

    private void saveDefaults(File directory) {
        for (String name : SilverEnchantments.DEFAULT_ENCHANTS) {
            File target = new File(directory, name);
            if (!target.exists()) {
                plugin.saveResource("enchants/" + name, false);
            }
        }
    }

    private EnchantDefinition parse(File file) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        String fileName = file.getName().substring(0, file.getName().length() - 4);
        String id = config.getString("id", fileName).toLowerCase(Locale.ROOT);

        ConfigurationSection placeholderSection = config.getConfigurationSection("placeholder");
        Map<String, String> placeholders = new LinkedHashMap<>();
        if (placeholderSection != null) {
            for (String key : placeholderSection.getKeys(false)) {
                placeholders.put(key.toLowerCase(Locale.ROOT), placeholderSection.getString(key, "0"));
            }
        }

        List<String> aliases = config.getStringList("aliases");

        Rarity rarity = RarityRegistry.get(config.getString("rarity", "common"));

        EnchantDefinition definition = EnchantDefinition.builder(id)
                .displayName(config.getString("display-name", fileName))
                .description(config.getStringList("description"))
                .maxLevel(config.getInt("max-level", 1))
                .enabled(config.getBoolean("enabled", true))
                .rarity(rarity)
                .type(EnchantDefinition.Type.parse(config.getString("type", "normal")))
                .targets(EnchantTargets.parse(config.getStringList("targets")))
                .conflicts(lower(config.getStringList("conflicts")))
                .placeholders(placeholders)
                .acquisition(parseAcquisition(config.getConfigurationSection("acquisition"), rarity))
                .effects(parseEffects(config.getMapList("effects")))
                .conditions(ConditionConfig.parseList(config.get("conditions")))
                .sourceFile(file.getName())
                .build();

        for (String alias : aliases) {
            registerAlias(alias, definition.id());
        }

        if (definition.effects().isEmpty()) {
            plugin.getLogger().warning("附魔 " + definition.id() + " 没有配置任何 effects，将不会产生效果");
        }
        return definition;
    }

    private EnchantDefinition.Acquisition parseAcquisition(ConfigurationSection section, Rarity rarity) {
        if (section == null) {
            return EnchantDefinition.Acquisition.defaults();
        }
        double defaultWeight = Math.max(1, rarity.weight());
        return new EnchantDefinition.Acquisition(
                parseSource(section.getConfigurationSection("enchanting-table"), defaultWeight, 0),
                parseSource(section.getConfigurationSection("villager"), defaultWeight, 20),
                parseSource(section.getConfigurationSection("loot"), defaultWeight, 0),
                section.getBoolean("anvil", true),
                section.getBoolean("book", true)
        );
    }

    private EnchantDefinition.Source parseSource(ConfigurationSection section, double defaultWeight, int defaultPrice) {
        if (section == null) {
            return EnchantDefinition.Source.disabled();
        }
        return new EnchantDefinition.Source(
                section.getBoolean("enabled", true),
                Math.max(0, section.getDouble("weight", defaultWeight)),
                Math.max(1, section.getInt("min-level", 1)),
                Math.max(1, section.getInt("max-level", 1)),
                Math.max(1, section.getInt("price", defaultPrice))
        );
    }

    private List<EffectConfig> parseEffects(List<Map<?, ?>> rawEffects) {
        List<EffectConfig> effects = new ArrayList<>();
        for (Map<?, ?> raw : rawEffects) {
            String effectId = raw.get("id") == null ? "" : String.valueOf(raw.get("id")).toLowerCase(Locale.ROOT);
            if (effectId.isEmpty()) {
                plugin.getLogger().warning("effects 中存在缺少 id 的条目，已跳过");
                continue;
            }

            List<Trigger> triggers = new ArrayList<>();
            Object rawTriggers = raw.get("triggers");
            if (rawTriggers instanceof List<?> list) {
                for (Object element : list) {
                    Trigger trigger = Trigger.parse(String.valueOf(element));
                    if (trigger == null) {
                        plugin.getLogger().warning("未知触发器: " + element + "（效果 " + effectId + "）");
                    } else {
                        triggers.add(trigger);
                    }
                }
            }

            Map<String, Object> args = new HashMap<>();
            for (Map.Entry<?, ?> entry : raw.entrySet()) {
                String key = String.valueOf(entry.getKey()).toLowerCase(Locale.ROOT);
                if (key.equals("id") || key.equals("triggers") || key.equals("conditions")) {
                    continue;
                }
                args.put(key, entry.getValue());
            }

            effects.add(new EffectConfig(
                    effectId,
                    List.copyOf(triggers),
                    ConditionConfig.parseList(raw.get("conditions")),
                    Map.copyOf(args)
            ));
        }
        return effects;
    }

    private void registerAlias(String alias, String id) {
        if (alias == null || alias.isBlank()) {
            return;
        }
        aliases.put(alias.toLowerCase(Locale.ROOT), id);
    }

    private static Set<String> lower(List<String> values) {
        Set<String> result = new HashSet<>();
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                result.add(value.trim().toLowerCase(Locale.ROOT));
            }
        }
        return result;
    }

    // ------------------------------------------------------------------
    // 查询
    // ------------------------------------------------------------------

    public Optional<EnchantDefinition> find(String id) {
        return Optional.ofNullable(get(id));
    }

    public EnchantDefinition get(String id) {
        if (id == null) {
            return null;
        }
        String key = id.toLowerCase(Locale.ROOT);
        EnchantDefinition definition = enchants.get(key);
        if (definition != null) {
            return definition;
        }
        String canonical = aliases.get(key);
        return canonical == null ? null : enchants.get(canonical);
    }

    /**
     * 把别名/大小写统一成规范 ID。
     */
    public String canonicalId(String id) {
        EnchantDefinition definition = get(id);
        return definition == null ? id.toLowerCase(Locale.ROOT) : definition.id();
    }

    public Collection<EnchantDefinition> all() {
        return enchants.values();
    }

    public List<EnchantDefinition> enabled() {
        List<EnchantDefinition> result = new ArrayList<>();
        for (EnchantDefinition definition : enchants.values()) {
            if (definition.enabled()) {
                result.add(definition);
            }
        }
        return result;
    }

    public int size() {
        return enchants.size();
    }

    public boolean applicable(ItemStack item, EnchantDefinition definition) {
        if (ItemUtils.isEmpty(item)) {
            return false;
        }
        if (ItemUtils.isBook(item)) {
            return definition.supportsBook();
        }
        return definition.applicableTo(item.getType());
    }

    /**
     * 返回与目标附魔冲突的已有附魔名称（自定义 + 原版）。
     */
    public List<String> conflictsOn(ItemStack item, EnchantDefinition definition) {
        List<String> conflicts = new ArrayList<>();
        if (ItemUtils.isEmpty(item)) {
            return conflicts;
        }

        for (Map.Entry<String, Integer> entry : EnchantStorage.getEnchants(item).entrySet()) {
            String otherId = entry.getKey();
            if (otherId.equals(definition.id())) {
                continue;
            }
            EnchantDefinition other = get(otherId);
            boolean conflict = definition.conflicts().contains(otherId)
                    || (other != null && other.conflicts().contains(definition.id()));
            if (conflict) {
                conflicts.add(other != null ? other.displayNamePlain() : otherId);
            }
        }

        for (Enchantment enchantment : item.getEnchantments().keySet()) {
            String key = enchantment.getKey().getKey().toLowerCase(Locale.ROOT);
            if (definition.conflicts().contains(key)) {
                String pretty = key.replace('_', ' ');
                conflicts.add(Character.toUpperCase(pretty.charAt(0)) + pretty.substring(1) + "（原版）");
            }
        }
        return conflicts;
    }

    /**
     * 按权重随机挑选。权重为 0 或负数的条目会被忽略。
     */
    public static EnchantDefinition pickWeighted(List<EnchantDefinition> pool, ToDoubleFunction<EnchantDefinition> weight) {
        double total = 0;
        for (EnchantDefinition definition : pool) {
            total += Math.max(0, weight.applyAsDouble(definition));
        }
        if (pool.isEmpty() || total <= 0) {
            return null;
        }

        double roll = ThreadLocalRandom.current().nextDouble() * total;
        double cumulative = 0;
        EnchantDefinition last = null;
        for (EnchantDefinition definition : pool) {
            double value = Math.max(0, weight.applyAsDouble(definition));
            if (value <= 0) {
                continue;
            }
            cumulative += value;
            last = definition;
            if (roll <= cumulative) {
                return definition;
            }
        }
        return last;
    }

    public List<EnchantDefinition> filter(Predicate<EnchantDefinition> predicate) {
        List<EnchantDefinition> result = new ArrayList<>();
        for (EnchantDefinition definition : enchants.values()) {
            if (definition.enabled() && predicate.test(definition)) {
                result.add(definition);
            }
        }
        return result;
    }
}
