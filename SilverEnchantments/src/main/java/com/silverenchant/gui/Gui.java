package com.silverenchant.gui;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.text.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 基于 InventoryHolder 的 GUI 基类。相比旧版按标题匹配，这种方式不会被玩家改名或本地化影响。
 */
public abstract class Gui implements InventoryHolder {

    protected final SilverEnchantments plugin;
    protected final Player player;

    private Inventory inventory;
    private final Map<Integer, Consumer<InventoryClickEvent>> actions = new HashMap<>();

    protected Gui(SilverEnchantments plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    protected abstract String title();

    protected abstract int size();

    protected abstract void build();

    public final void open() {
        inventory = Bukkit.createInventory(this, size(), Text.parse(title()));
        rebuild(true);
        player.openInventory(inventory);
    }

    public final void rebuild(boolean clear) {
        if (inventory == null) {
            return;
        }
        actions.clear();
        if (clear) {
            inventory.clear();
        }
        build();
    }

    public final void refresh() {
        rebuild(true);
    }

    @Override
    public final Inventory getInventory() {
        return inventory;
    }

    public final Player player() {
        return player;
    }

    public final void handleClick(int slot, InventoryClickEvent event) {
        Consumer<InventoryClickEvent> action = actions.get(slot);
        if (action != null) {
            action.accept(event);
        }
    }

    protected final void set(int slot, ItemStack item) {
        if (inventory != null) {
            inventory.setItem(slot, item);
        }
    }

    protected final void set(int slot, ItemStack item, Consumer<InventoryClickEvent> action) {
        set(slot, item);
        if (action != null) {
            actions.put(slot, action);
        }
    }

    protected final void fill(ItemStack item) {
        if (inventory == null) {
            return;
        }
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, item);
        }
    }

    // ------------------------------------------------------------------
    // 物品构建
    // ------------------------------------------------------------------

    protected ItemStack item(Material material, String name, List<String> lore) {
        return item(material, name, lore, false);
    }

    protected ItemStack item(Material material, String name, List<String> lore, boolean glow) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Text.parse(name).decoration(TextDecoration.ITALIC, false));
            List<Component> lines = new ArrayList<>();
            for (String line : lore) {
                lines.add(Text.parse(line).decoration(TextDecoration.ITALIC, false));
            }
            if (!lines.isEmpty()) {
                meta.lore(lines);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
            if (glow) {
                meta.setEnchantmentGlintOverride(true);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    protected ItemStack filler() {
        return item(Material.BLACK_STAINED_GLASS_PANE, " ", List.of(), false);
    }

    protected ItemStack button(Material material, String name, List<String> lore) {
        return item(material, name, lore, false);
    }
}
