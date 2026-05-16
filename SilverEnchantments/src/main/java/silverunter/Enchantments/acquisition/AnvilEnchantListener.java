package silverunter.Enchantments.acquisition;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import silverunter.Enchantments.util.EnchantMergeUtil;
import silverunter.Enchantments.util.EnchantPDCUtil;

import java.util.Map;

public class AnvilEnchantListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inventory = event.getInventory();
        ItemStack left = inventory.getFirstItem();
        ItemStack right = inventory.getSecondItem();

        if (left == null || left.getType().isAir()) {
            return;
        }

        Map<String, Integer> leftEnchants = EnchantPDCUtil.getAllEnchants(left);
        Map<String, Integer> rightEnchants = right != null ? EnchantPDCUtil.getAllEnchants(right) : Map.of();
        if (leftEnchants.isEmpty() && rightEnchants.isEmpty()) {
            return;
        }

        ItemStack result = event.getResult();
        if (result == null) {
            result = createBaseResult(left, right);
            if (result == null) {
                return;
            }
        } else {
            result = result.clone();
        }

        boolean changed = false;
        if (right != null && !right.getType().isAir()) {
            changed = EnchantMergeUtil.mergeFromRight(result, right);
        }

        Map<String, Integer> resultEnchants = EnchantPDCUtil.getAllEnchants(result);
        if (!resultEnchants.isEmpty() || changed) {
            event.setResult(result);
            int cost = EnchantMergeUtil.estimateRepairCost(resultEnchants);
            if (event.getView() instanceof AnvilView anvilView) {
                int maxCost = anvilView.getMaximumRepairCost();
                anvilView.setRepairCost(Math.min(maxCost, cost));
            } else {
                int maxCost = inventory.getMaximumRepairCost();
                inventory.setRepairCost(Math.min(maxCost, cost));
            }
        }
    }

    private ItemStack createBaseResult(ItemStack left, ItemStack right) {
        if (right == null || right.getType().isAir()) {
            return null;
        }

        Material leftType = left.getType();
        Material rightType = right.getType();

        if (leftType == Material.ENCHANTED_BOOK && rightType == Material.ENCHANTED_BOOK) {
            return left.clone();
        }
        if (isBookLike(rightType) && !isBookLike(leftType)) {
            return left.clone();
        }
        if (leftType == rightType) {
            return left.clone();
        }
        return null;
    }

    private boolean isBookLike(Material type) {
        return type == Material.ENCHANTED_BOOK || type == Material.BOOK;
    }
}
