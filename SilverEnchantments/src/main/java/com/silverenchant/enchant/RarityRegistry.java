package com.silverenchant.enchant;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class RarityRegistry {

    private static final Map<String, Rarity> RARITIES = new HashMap<>();
    private static Rarity fallback = Rarity.fallback();

    private RarityRegistry() {
    }

    public static void load(JavaPlugin plugin) {
        RARITIES.clear();

        File file = new File(plugin.getDataFolder(), "rarities.yml");
        if (!file.exists()) {
            plugin.saveResource("rarities.yml", false);
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("rarities");
        if (section == null) {
            section = config;
        }

        for (String id : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(id);
            if (entry == null) {
                continue;
            }
            String key = id.toLowerCase(Locale.ROOT);
            Rarity rarity = new Rarity(
                    key,
                    entry.getString("display-name", id),
                    entry.getString("color", "<gray>"),
                    Math.max(0.0, entry.getDouble("weight", 100)),
                    entry.getInt("order", RARITIES.size())
            );
            RARITIES.put(key, rarity);
        }

        if (RARITIES.isEmpty()) {
            RARITIES.put("common", Rarity.fallback());
        }
        fallback = RARITIES.getOrDefault("common", RARITIES.values().iterator().next());
    }

    public static Rarity get(String id) {
        if (id == null) {
            return fallback;
        }
        return RARITIES.getOrDefault(id.toLowerCase(Locale.ROOT), fallback);
    }

    public static Collection<Rarity> all() {
        return RARITIES.values();
    }
}
