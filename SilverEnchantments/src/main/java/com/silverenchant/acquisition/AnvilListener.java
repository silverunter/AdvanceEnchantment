package com.silverenchant.acquisition;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.enchant.EnchantDefinition;
import com.silverenchant.enchant.EnchantStorage;
import com.silverenchant.util.ItemUtils;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 铁砧合并：自定义附魔书 + 物品 / 同物品叠加等级，并按配置重算费用。
 */
public final class AnvilListener implements Listener {

    private final SilverEnchantments plugin;

    public AnvilListener(SilverEnchantments plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        if (!plugin.config().anvilEnabled()) {
            return;
        }

        AnvilInventory inventory = event.getInventory();
        ItemStack left = inventory.getFirstItem();
        ItemStack right = inventory.getSecondItem();
        if (ItemUtils.isEmpty(left) || ItemUtils.isEmpty(right)) {
            return;
        }

        Map<String, Integer> leftEnchants = EnchantStorage.getEnchants(left);
        Map<String, Integer> rightEnchants = EnchantStorage.getEnchants(right);
        if (leftEnchants.isEmpty() && rightEnchants.isEmpty()) {
            return;
        }

        ItemStack result = event.getResult() != null ? event.getResult().clone() : createBaseResult(left, right);
        if (result == null) {
            return;
        }

        Map<String, Integer> resultEnchants = new LinkedHashMap<>(EnchantStorage.getEnchants(result));
        boolean rightIsBook = ItemUtils.isBook(right);
        double cost = 0;
        int applied = 0;

        for (Map.Entry<String, Integer> entry : rightEnchants.entrySet()) {
            EnchantDefinition definition = plugin.enchants().get(entry.getKey());
            if (definition == null || !definition.enabled() || !definition.acquisition().anvil()) {
                continue;
            }
            if (rightIsBook && !definition.supportsBook()) {
                continue;
            }
            if (!rightIsBook && !definition.applicableTo(result.getType())) {
                continue;
            }
            if (!plugin.enchants().conflictsOn(result, definition).isEmpty()) {
                continue;
            }

            int current = resultEnchants.getOrDefault(definition.id(), 0);
            int incoming = entry.getValue();
            int merged;
            if (current == 0) {
                merged = incoming;
            } else if (incoming > current) {
                merged = incoming;
            } else if (incoming == current) {
                merged = current + 1;
            } else {
                merged = current;
            }
            merged = Math.min(merged, definition.maxLevel());
            if (merged <= current) {
                continue;
            }

            resultEnchants.put(definition.id(), merged);
            cost += plugin.config().anvilBaseCost() + plugin.config().anvilCostPerLevel() * merged;
            applied++;
        }

        int limit = plugin.config().anvilEnchantLimit();
        if (limit > 0 && resultEnchants.size() > limit) {
            event.setResult(null);
            return;
        }

        if (applied == 0) {
            return;
        }

        // 原版附魔冲突检查（配置 conflicts 中写了原版附魔键名时生效）
        for (Enchantment enchantment : result.getEnchantments().keySet()) {
            String key = enchantment.getKey().getKey();
            for (String id : resultEnchants.keySet()) {
                EnchantDefinition definition = plugin.enchants().get(id);
                if (definition != null && definition.conflicts().contains(key)) {
                    resultEnchants.remove(id);
                }
            }
        }

        EnchantStorage.applyAll(result, resultEnchants);
        event.setResult(result);

        int finalCost = (int) Math.min(1000, Math.max(1, Math.round(cost)));
        if (event.getView() instanceof AnvilView view) {
            int maximum = plugin.config().anvilMaxRepairCost();
            if (maximum > 0) {
                view.setMaximumRepairCost(Math.max(maximum, finalCost));
            }
            view.setRepairCost(finalCost);
        }
    }

    private ItemStack createBaseResult(ItemStack left, ItemStack right) {
        if (right.getType() == Material.ENCHANTED_BOOK) {
            return left.clone();
        }
        if (left.getType() == right.getType()) {
            return left.clone();
        }
        return null;
    }
}
