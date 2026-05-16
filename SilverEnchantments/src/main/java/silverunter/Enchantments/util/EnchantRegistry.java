package silverunter.Enchantments.util;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public class EnchantRegistry {

    public record EnchantData(
            String id,
            String displayName,
            int maxLevel,
            boolean enabled,
            Set<Material> applicableMaterials,
            EnchantSources sources
    ) {
    }

    public record AcquisitionSettings(
            int villagerMaxTradesPerLibrarian,
            List<String> lootTableFilters
    ) {
        public boolean matchesLootTable(String lootTableKey) {
            if (lootTableFilters == null || lootTableFilters.isEmpty()) {
                return true;
            }
            if (lootTableKey == null) {
                return false;
            }
            String key = lootTableKey.toLowerCase(Locale.ROOT);
            return lootTableFilters.stream()
                    .anyMatch(filter -> key.contains(filter.toLowerCase(Locale.ROOT)));
        }
    }

    private static final Map<String, EnchantData> ENCHANTS = new HashMap<>();
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static AcquisitionSettings acquisitionSettings = new AcquisitionSettings(2, List.of());

    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    public static void load(JavaPlugin plugin) {
        ENCHANTS.clear();
        File file = new File(plugin.getDataFolder(), "enchants.yml");
        if (!file.exists()) {
            plugin.saveResource("enchants.yml", false);
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        loadAcquisitionSettings(config.getConfigurationSection("acquisition"));

        ConfigurationSection section = config.getConfigurationSection("enchants");
        if (section != null) {
            for (String id : section.getKeys(false)) {
                ConfigurationSection enchantSection = section.getConfigurationSection(id);
                if (enchantSection == null) {
                    continue;
                }
                List<String> applicable = enchantSection.getStringList("applicable");
                register(
                        id,
                        enchantSection.getString("display_name", id),
                        enchantSection.getInt("max_level", 10),
                        enchantSection.getBoolean("enabled", true),
                        EnchantApplicability.parseApplicable(applicable),
                        EnchantSources.fromConfig(enchantSection)
                );
            }
        }
    }

    private static void loadAcquisitionSettings(ConfigurationSection acquisition) {
        if (acquisition == null) {
            acquisitionSettings = new AcquisitionSettings(2, List.of());
            return;
        }
        ConfigurationSection villager = acquisition.getConfigurationSection("villager");
        int maxTrades = villager != null ? villager.getInt("max_trades_per_librarian", 2) : 2;
        ConfigurationSection loot = acquisition.getConfigurationSection("loot");
        List<String> filters = loot != null ? loot.getStringList("loot_tables") : List.of();
        acquisitionSettings = new AcquisitionSettings(maxTrades, filters);
    }

    private static void register(
            String id,
            String name,
            int max,
            boolean enabled,
            Set<Material> applicable,
            EnchantSources sources
    ) {
        ENCHANTS.put(id.toLowerCase(), new EnchantData(
                id.toLowerCase(), name, max, enabled, applicable, sources
        ));
    }

    public static String getDisplayName(String id) {
        return get(id).map(data -> parseAdvancedColor(data.displayName())).orElse(id);
    }

    private static String parseAdvancedColor(String message) {
        if (message == null || message.isEmpty()) {
            return "";
        }
        var component = MINI_MESSAGE.deserialize(message);
        return LEGACY_SERIALIZER.serialize(component);
    }

    public static Optional<EnchantData> get(String id) {
        return Optional.ofNullable(ENCHANTS.get(id.toLowerCase()));
    }

    public static Set<String> getRegisteredIds() {
        return ENCHANTS.keySet();
    }

    public static Collection<EnchantData> getAllEnabled() {
        return ENCHANTS.values().stream().filter(EnchantData::enabled).toList();
    }

    public static AcquisitionSettings getAcquisitionSettings() {
        return acquisitionSettings;
    }

    public static ItemStack createEnchantedBook(String enchantId, int level) {
        Optional<EnchantData> enchantOpt = get(enchantId);
        if (enchantOpt.isEmpty()) {
            return null;
        }
        EnchantData data = enchantOpt.get();
        if (!data.enabled() || !data.sources().book()) {
            return null;
        }
        int finalLevel = Math.max(1, Math.min(level, data.maxLevel()));
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantPDCUtil.setEnchant(book, data.id(), finalLevel);
        return book;
    }
}
