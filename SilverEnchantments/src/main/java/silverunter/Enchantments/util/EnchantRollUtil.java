package silverunter.Enchantments.util;

import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class EnchantRollUtil {

    public enum SourceType {
        ENCHANTING_TABLE,
        LOOT
    }

    private EnchantRollUtil() {
    }

    public record RollResult(String enchantId, int level) {
    }

    public static List<RollResult> rollForItem(ItemStack item, SourceType sourceType) {
        List<RollResult> results = new ArrayList<>();
        for (EnchantRegistry.EnchantData data : EnchantRegistry.getAllEnabled()) {
            EnchantSources sources = data.sources();
            double chance;
            int minLevel;
            int maxLevel;

            switch (sourceType) {
                case ENCHANTING_TABLE -> {
                    if (!sources.enchantingTable()) {
                        continue;
                    }
                    chance = sources.enchantingTableChance();
                    minLevel = sources.enchantingTableMinLevel();
                    maxLevel = sources.enchantingTableMaxLevel();
                }
                case LOOT -> {
                    if (!sources.loot()) {
                        continue;
                    }
                    chance = sources.lootChance();
                    minLevel = sources.lootMinLevel();
                    maxLevel = sources.lootMaxLevel();
                }
                default -> {
                    continue;
                }
            }

            if (!EnchantApplicability.canApply(item, data)) {
                continue;
            }
            if (ThreadLocalRandom.current().nextDouble() >= chance) {
                continue;
            }

            int level = randomLevel(minLevel, maxLevel, data.maxLevel());
            results.add(new RollResult(data.id(), level));
        }
        return results;
    }

    public static RollResult rollWeightedVillagerEnchant() {
        List<EnchantRegistry.EnchantData> pool = new ArrayList<>();
        double totalWeight = 0;
        for (EnchantRegistry.EnchantData data : EnchantRegistry.getAllEnabled()) {
            if (!data.sources().villager()) {
                continue;
            }
            double weight = Math.max(0, data.sources().villagerWeight());
            if (weight <= 0) {
                continue;
            }
            pool.add(data);
            totalWeight += weight;
        }
        if (pool.isEmpty() || totalWeight <= 0) {
            return null;
        }

        double roll = ThreadLocalRandom.current().nextDouble() * totalWeight;
        double cumulative = 0;
        EnchantRegistry.EnchantData chosen = pool.getLast();
        for (EnchantRegistry.EnchantData data : pool) {
            cumulative += Math.max(0, data.sources().villagerWeight());
            if (roll <= cumulative) {
                chosen = data;
                break;
            }
        }

        EnchantSources sources = chosen.sources();
        int level = randomLevel(sources.villagerMinLevel(), sources.villagerMaxLevel(), chosen.maxLevel());
        return new RollResult(chosen.id(), level);
    }

    public static int randomLevel(int min, int max, int cap) {
        int hi = Math.min(cap, Math.max(min, max));
        int lo = Math.max(1, Math.min(min, hi));
        return lo == hi ? lo : ThreadLocalRandom.current().nextInt(lo, hi + 1);
    }
}
