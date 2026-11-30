package com.silverenchant.gui;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.enchant.EnchantDefinition;
import com.silverenchant.enchant.EnchantStorage;
import com.silverenchant.util.ItemUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class EquipmentGui extends Gui {

    public EquipmentGui(SilverEnchantments plugin, Player player) {
        super(plugin, player);
    }

    @Override
    protected String title() {
        return "✦ 装备附魔总览 ✦";
    }

    @Override
    protected int size() {
        return 54;
    }

    @Override
    protected void build() {
        fill(filler());

        set(4, item(Material.PLAYER_HEAD, "<gold>" + player.getName(),
                List.of(
                        "<gray>生命: <red>" + String.format("%.1f", player.getHealth()) + "/" + String.format("%.1f", player.getMaxHealth()),
                        "<gray>等级: <white>" + player.getLevel(),
                        "<gray>世界: <white>" + player.getWorld().getName(),
                        "",
                        "<gray>数字为该附魔在全身装备上的等级总和"
                ), false), null);

        ItemStack[] armor = player.getInventory().getArmorContents();
        set(9, piece(armor.length > 3 ? armor[3] : null, "头盔", Material.DIAMOND_HELMET), null);
        set(11, piece(armor.length > 2 ? armor[2] : null, "胸甲", Material.DIAMOND_CHESTPLATE), null);
        set(13, piece(armor.length > 1 ? armor[1] : null, "护腿", Material.DIAMOND_LEGGINGS), null);
        set(15, piece(armor.length > 0 ? armor[0] : null, "靴子", Material.DIAMOND_BOOTS), null);

        set(21, piece(player.getInventory().getItemInMainHand(), "主手", Material.DIAMOND_SWORD), null);
        set(23, piece(player.getInventory().getItemInOffHand(), "副手", Material.SHIELD), null);
        set(31, summary(), null);

        set(45, button(Material.BOOK, "<aqua>附魔百科", List.of("<gray>浏览全部自定义附魔")),
                event -> new EnchantBrowserGui(plugin, player).open());
        set(49, button(Material.ANVIL, "<green>刷新", List.of("<gray>重新读取当前装备")), event -> refresh());
        set(53, button(Material.BARRIER, "<red>关闭", List.of()), event -> player.closeInventory());
    }

    private ItemStack piece(ItemStack item, String label, Material placeholder) {
        if (ItemUtils.isEmpty(item)) {
            return item(placeholder, "<dark_gray>" + label + "（空）", List.of("<gray>未装备"), false);
        }

        ItemStack display = item.clone();
        ItemMeta meta = display.getItemMeta();
        if (meta == null) {
            return display;
        }

        meta.displayName(com.silverenchant.text.Text.parse("<gold>" + label + ": <white>"
                + ItemUtils.humanize(item.getType())).decoration(TextDecoration.ITALIC, false));

        // 总览界面使用自己的 Lore，先清掉原物品 Lore（含已渲染的自定义附魔）避免重复
        meta.lore(null);
        List<Component> lore = new ArrayList<>();
        Map<String, Integer> enchants = EnchantStorage.getEnchants(item);
        if (enchants.isEmpty()) {
            lore.add(Component.text("无自定义附魔").decoration(TextDecoration.ITALIC, false));
        } else {
            lore.add(Component.text(""));
            lore.add(Component.text("自定义附魔").decoration(TextDecoration.ITALIC, false));
            for (Map.Entry<String, Integer> entry : enchants.entrySet()) {
                EnchantDefinition definition = plugin.enchants().get(entry.getKey());
                String name = definition == null
                        ? entry.getKey()
                        : definition.rarity().color() + definition.displayName();
                lore.add(com.silverenchant.text.Text.parse("<gray>• " + name + " <white>" + entry.getValue())
                        .decoration(TextDecoration.ITALIC, false));
                if (definition != null) {
                    for (String line : definition.descriptionAt(entry.getValue())) {
                        lore.add(com.silverenchant.text.Text.parse("<dark_gray>  " + line)
                                .decoration(TextDecoration.ITALIC, false));
                    }
                }
            }
        }
        meta.lore(lore);
        display.setItemMeta(meta);
        return display;
    }

    private ItemStack summary() {
        Map<String, Integer> totals = new LinkedHashMap<>();
        List<ItemStack> pieces = new ArrayList<>();
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            pieces.add(armor);
        }
        pieces.add(player.getInventory().getItemInMainHand());
        pieces.add(player.getInventory().getItemInOffHand());

        for (ItemStack piece : pieces) {
            if (ItemUtils.isEmpty(piece)) {
                continue;
            }
            for (Map.Entry<String, Integer> entry : EnchantStorage.getEnchants(piece).entrySet()) {
                totals.merge(entry.getKey(), entry.getValue(), Integer::sum);
            }
        }

        List<String> lore = new ArrayList<>();
        if (totals.isEmpty()) {
            lore.add("<gray>当前装备没有自定义附魔");
        } else {
            totals.forEach((id, level) -> {
                EnchantDefinition definition = plugin.enchants().get(id);
                String name = definition == null ? id : definition.rarity().color() + definition.displayName();
                lore.add("<gray>• " + name + " <white>" + level + " 级");
                if (definition != null) {
                    for (String line : definition.descriptionAt(Math.min(level, definition.maxLevel()))) {
                        lore.add("<dark_gray>  " + line);
                    }
                }
            });
        }

        return item(Material.NETHER_STAR, "<gold>附魔汇总", lore, !totals.isEmpty());
    }
}
