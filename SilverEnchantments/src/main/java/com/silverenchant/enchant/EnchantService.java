package com.silverenchant.enchant;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.api.event.CustomEnchantApplyEvent;
import com.silverenchant.text.Text;
import com.silverenchant.util.ItemUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

/**
 * 附魔的写入/移除逻辑，所有入口（命令、API、铁砧、拖放）都走这里，保证规则一致。
 */
public final class EnchantService {

    public enum Result {
        SUCCESS,
        DISABLED,
        NOT_APPLICABLE,
        NO_BOOK_SUPPORT,
        CONFLICT,
        LIMIT_REACHED,
        CANCELLED
    }

    private final SilverEnchantments plugin;

    public EnchantService(SilverEnchantments plugin) {
        this.plugin = plugin;
    }

    public Result apply(ItemStack item, EnchantDefinition definition, int level, Player player, boolean force) {
        if (definition == null || ItemUtils.isEmpty(item)) {
            return Result.NOT_APPLICABLE;
        }
        if (!definition.enabled()) {
            return Result.DISABLED;
        }

        boolean book = ItemUtils.isBook(item);
        if (book) {
            if (!definition.supportsBook()) {
                return Result.NO_BOOK_SUPPORT;
            }
        } else if (!definition.applicableTo(item.getType())) {
            return Result.NOT_APPLICABLE;
        }

        Map<String, Integer> current = EnchantStorage.getEnchants(item);

        if (!force) {
            List<String> conflicts = plugin.enchants().conflictsOn(item, definition);
            if (!conflicts.isEmpty()) {
                return Result.CONFLICT;
            }
            int limit = plugin.config().maxEnchantsPerItem();
            if (limit > 0 && !current.containsKey(definition.id()) && current.size() >= limit) {
                return Result.LIMIT_REACHED;
            }
        }

        CustomEnchantApplyEvent event = new CustomEnchantApplyEvent(item, definition, level, player);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return Result.CANCELLED;
        }

        if (item.getType() == Material.BOOK && level > 0) {
            item.setType(Material.ENCHANTED_BOOK);
        }

        EnchantStorage.setLevel(item, definition.id(), Math.max(0, Math.min(level, definition.maxLevel())));
        return Result.SUCCESS;
    }

    public boolean remove(ItemStack item, String enchantId) {
        if (ItemUtils.isEmpty(item) || enchantId == null) {
            return false;
        }
        String canonical = plugin.enchants().canonicalId(enchantId);
        if (EnchantStorage.getLevel(item, canonical) <= 0) {
            return false;
        }
        EnchantStorage.setLevel(item, canonical, 0);
        return true;
    }

    public ItemStack createBook(EnchantDefinition definition, int level) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();
        if (meta != null) {
            meta.itemName(Text.parse(definition.rarity().color() + definition.displayName()));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            book.setItemMeta(meta);
        }
        EnchantStorage.setLevel(book, definition.id(), Math.max(1, Math.min(level, definition.maxLevel())));
        return book;
    }

    public boolean giveBook(Player player, EnchantDefinition definition, int level, int amount) {
        ItemStack book = createBook(definition, level);
        boolean dropped = false;
        for (int i = 0; i < Math.max(1, amount); i++) {
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(book.clone());
            for (ItemStack remaining : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), remaining);
                dropped = true;
            }
        }
        return dropped;
    }
}
