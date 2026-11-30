package com.silverenchant.listener;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.enchant.EnchantDefinition;
import com.silverenchant.enchant.EnchantService;
import com.silverenchant.enchant.EnchantStorage;
import com.silverenchant.util.ItemUtils;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * 手持附魔书右键点击背包物品即可附魔（EcoEnchant 的 drag-and-drop 机制，默认关闭）。
 */
public final class DragDropListener implements Listener {

    private final SilverEnchantments plugin;

    public DragDropListener(SilverEnchantments plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent event) {
        if (!plugin.config().dragDropEnabled() || event.getClick() != ClickType.RIGHT) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        Inventory clicked = event.getClickedInventory();
        if (clicked == null || (clicked.getType() != InventoryType.PLAYER && clicked.getType() != InventoryType.CRAFTING)) {
            return;
        }

        ItemStack cursor = event.getCursor();
        ItemStack target = event.getCurrentItem();
        if (!ItemUtils.isBook(cursor) || ItemUtils.isEmpty(target)) {
            return;
        }

        Map<String, Integer> bookEnchants = EnchantStorage.getEnchants(cursor);
        if (bookEnchants.isEmpty()) {
            return;
        }
        Map.Entry<String, Integer> entry = bookEnchants.entrySet().iterator().next();
        EnchantDefinition definition = plugin.enchants().get(entry.getKey());
        if (definition == null || !definition.enabled()) {
            return;
        }
        if (!definition.applicableTo(target.getType())) {
            return;
        }

        int cost = plugin.config().dragDropCostLevels();
        if (cost > 0 && player.getLevel() < cost) {
            event.setCancelled(true);
            plugin.messages().send(player, "drag-drop-no-levels", "levels", cost);
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            return;
        }

        event.setCancelled(true);

        EnchantService.Result result = plugin.service().apply(target, definition, entry.getValue(), player, false);
        switch (result) {
            case SUCCESS -> {
                int amount = cursor.getAmount();
                if (amount <= 1) {
                    player.setItemOnCursor(null);
                } else {
                    cursor.setAmount(amount - 1);
                    player.setItemOnCursor(cursor);
                }
                if (cost > 0) {
                    player.giveExpLevels(-cost);
                }
                event.setCurrentItem(target);
                plugin.messages().send(player, "drag-drop-applied",
                        "name", definition.displayName(),
                        "level", entry.getValue(),
                        "levels", cost);
                player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.4f);
            }
            case CONFLICT -> {
                player.sendMessage(plugin.messages().component("conflict",
                        "conflicts", String.join("、", plugin.enchants().conflictsOn(target, definition))));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
            }
            case LIMIT_REACHED -> plugin.messages().send(player, "limit-reached",
                    "limit", plugin.config().maxEnchantsPerItem());
            case NOT_APPLICABLE, NO_BOOK_SUPPORT -> event.setCancelled(false);
            default -> {
            }
        }
    }
}
