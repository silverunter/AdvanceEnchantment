package com.silverenchant.acquisition;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.enchant.EnchantStorage;
import com.silverenchant.util.ItemUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.Material;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TableListener implements Listener {

    private final SilverEnchantments plugin;

    public TableListener(SilverEnchantments plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        if (!plugin.config().tableEnabled()) {
            return;
        }

        ItemStack item = event.getItem();
        if (ItemUtils.isEmpty(item)) {
            return;
        }

        List<TableRoller.Roll> rolls = TableRoller.roll(plugin, item, event.getExpLevelCost());
        if (rolls.isEmpty()) {
            return;
        }

        Map<String, Integer> existing = EnchantStorage.getEnchants(item);
        Map<String, Integer> changes = new LinkedHashMap<>();

        for (TableRoller.Roll roll : rolls) {
            String id = roll.definition().id();
            if (existing.containsKey(id)) {
                continue;
            }
            int limit = plugin.config().maxEnchantsPerItem();
            if (limit > 0 && existing.size() + changes.size() >= limit) {
                break;
            }
            changes.put(id, roll.level());
        }

        if (!changes.isEmpty()) {
            // 附魔台对书的结果是新建的 ENCHANTED_BOOK，若不提前转换类型，PDC 会随原书一起被丢弃
            if (item.getType() == Material.BOOK) {
                item.setType(Material.ENCHANTED_BOOK);
            }
            EnchantStorage.applyAll(item, changes);
        }
    }
}
