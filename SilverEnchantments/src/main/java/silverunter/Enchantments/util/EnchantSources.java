package silverunter.Enchantments.util;

import org.bukkit.configuration.ConfigurationSection;

public record EnchantSources(
        boolean enchantingTable,
        double enchantingTableChance,
        int enchantingTableMinLevel,
        int enchantingTableMaxLevel,
        boolean anvil,
        boolean book,
        boolean villager,
        double villagerWeight,
        int villagerMinLevel,
        int villagerMaxLevel,
        int villagerEmeraldCost,
        boolean loot,
        double lootChance,
        int lootMinLevel,
        int lootMaxLevel
) {

    public static EnchantSources defaults() {
        return new EnchantSources(
                true, 0.1, 1, 1,
                true, true,
                true, 5, 1, 1, 15,
                true, 0.05, 1, 1
        );
    }

    public static EnchantSources fromConfig(ConfigurationSection enchantSection) {
        ConfigurationSection src = enchantSection.getConfigurationSection("sources");
        if (src == null) {
            return defaults();
        }

        ConfigurationSection table = src.getConfigurationSection("enchanting_table");
        ConfigurationSection villager = src.getConfigurationSection("villager");
        ConfigurationSection loot = src.getConfigurationSection("loot");

        boolean tableEnabled = table != null && table.getBoolean("enabled", true);
        double tableChance = table != null ? table.getDouble("chance", 0.1) : 0.1;
        int tableMin = table != null ? table.getInt("min_level", 1) : 1;
        int tableMax = table != null ? table.getInt("max_level", 1) : 1;

        boolean villagerEnabled = villager != null && villager.getBoolean("enabled", true);
        double villagerWeight = villager != null ? villager.getDouble("weight", 5) : 5;
        int villagerMin = villager != null ? villager.getInt("min_level", 1) : 1;
        int villagerMax = villager != null ? villager.getInt("max_level", 1) : 1;
        int villagerCost = villager != null ? villager.getInt("emerald_cost", 15) : 15;

        boolean lootEnabled = loot != null && loot.getBoolean("enabled", true);
        double lootChance = loot != null ? loot.getDouble("chance", 0.05) : 0.05;
        int lootMin = loot != null ? loot.getInt("min_level", 1) : 1;
        int lootMax = loot != null ? loot.getInt("max_level", 1) : 1;

        return new EnchantSources(
                tableEnabled, tableChance, tableMin, tableMax,
                src.getBoolean("anvil", true),
                src.getBoolean("book", true),
                villagerEnabled, villagerWeight, villagerMin, villagerMax, villagerCost,
                lootEnabled, lootChance, lootMin, lootMax
        );
    }
}
