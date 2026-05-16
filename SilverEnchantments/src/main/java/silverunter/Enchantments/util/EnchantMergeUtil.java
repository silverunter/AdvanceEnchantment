package silverunter.Enchantments.util;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class EnchantMergeUtil {

    private EnchantMergeUtil() {
    }

    /**
     * 将右侧物品/附魔书上的自定义附魔合并到结果物品，返回是否发生变更。
     */
    public static boolean mergeFromRight(ItemStack result, ItemStack right) {
        if (result == null || right == null || right.getType().isAir()) {
            return false;
        }

        Map<String, Integer> rightEnchants = EnchantPDCUtil.getAllEnchants(right);
        if (rightEnchants.isEmpty()) {
            return false;
        }

        boolean changed = false;
        for (Map.Entry<String, Integer> entry : rightEnchants.entrySet()) {
            var enchantOpt = EnchantRegistry.get(entry.getKey());
            if (enchantOpt.isEmpty() || !enchantOpt.get().enabled()) {
                continue;
            }
            EnchantRegistry.EnchantData data = enchantOpt.get();
            if (!data.sources().anvil()) {
                continue;
            }
            boolean isBook = result.getType() == Material.ENCHANTED_BOOK || result.getType() == Material.BOOK;
            if (isBook) {
                if (!data.sources().book()) {
                    continue;
                }
            } else if (!EnchantApplicability.canApply(result, data)) {
                continue;
            }

            int incoming = entry.getValue();
            if (incoming <= 0) {
                continue;
            }

            int current = EnchantPDCUtil.getLevel(result, data.id());
            int merged = current == 0 ? incoming : current + 1;
            merged = Math.min(merged, data.maxLevel());

            if (merged != current) {
                EnchantPDCUtil.setEnchant(result, data.id(), merged);
                changed = true;
            }
        }
        return changed;
    }

    public static int estimateRepairCost(Map<String, Integer> applied) {
        int cost = 1;
        for (Map.Entry<String, Integer> entry : applied.entrySet()) {
            cost += entry.getValue() * 2;
        }
        return Math.min(39, Math.max(1, cost));
    }
}
