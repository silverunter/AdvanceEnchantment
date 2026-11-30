package com.silverenchant.gui;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.enchant.EnchantDefinition;
import com.silverenchant.enchant.EnchantTargets;
import com.silverenchant.text.Text;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class EnchantDetailGui extends Gui {

    private final EnchantDefinition definition;
    private final EnchantBrowserGui.Category category;
    private final int page;

    public EnchantDetailGui(SilverEnchantments plugin, Player player, EnchantDefinition definition,
                            EnchantBrowserGui.Category category, int page) {
        super(plugin, player);
        this.definition = definition;
        this.category = category;
        this.page = page;
    }

    @Override
    protected String title() {
        return "✦ " + Text.plain(definition.displayName()) + " ✦";
    }

    @Override
    protected int size() {
        return 54;
    }

    @Override
    protected void build() {
        fill(filler());

        set(4, item(Material.ENCHANTED_BOOK, definition.rarity().color() + definition.displayName(),
                List.of(
                        "<gray>ID: <white>" + definition.id(),
                        "<gray>稀有度: " + definition.rarity().color() + definition.rarity().displayName(),
                        "<gray>类型: <white>" + typeName(),
                        "<gray>最高等级: <white>" + definition.maxLevel(),
                        "<gray>状态: " + (definition.enabled() ? "<green>启用" : "<red>禁用")
                ), true), null);

        set(20, item(Material.PAPER, "<aqua>附魔描述", wrapDescription(1)), null);
        set(22, item(Material.EXPERIENCE_BOTTLE, "<yellow>等级效果", levelTable()), null);
        set(24, item(Material.MAP, "<green>获取途径", acquisitionLines()), null);
        set(30, item(Material.ITEM_FRAME, "<light_purple>适用物品",
                List.of("<gray>" + String.join("、", EnchantTargets.describe(definition.targets())))), null);
        set(32, item(Material.IRON_BARS, "<red>冲突附魔",
                definition.conflicts().isEmpty()
                        ? List.of("<green>无")
                        : definition.conflicts().stream().map(id -> "<gray>• <white>" + id).toList()), null);

        if (player.hasPermission("silverenchant.admin")) {
            set(40, item(Material.WRITABLE_BOOK, "<gold>获取附魔书", List.of(
                    "<gray>获得一本最高等级的附魔书",
                    "<gray>仅管理员可用"
            )), event -> {
                plugin.service().giveBook(player, definition, definition.maxLevel(), 1);
                plugin.messages().send(player, "book-given",
                        "name", definition.displayName(),
                        "level", definition.maxLevel());
            });
        }

        set(49, button(Material.ARROW, "<gold>◀ 返回百科", List.of("<gray>回到附魔列表")),
                event -> new EnchantBrowserGui(plugin, player, category, page).open());
    }

    private String typeName() {
        return switch (definition.type()) {
            case SPECIAL -> "特殊";
            case CURSE -> "诅咒";
            default -> "普通";
        };
    }

    private List<String> wrapDescription(int level) {
        List<String> lines = new ArrayList<>();
        if (definition.description().isEmpty()) {
            lines.add("<gray>这个附魔还没有配置描述");
            return lines;
        }
        for (String line : definition.descriptionAt(level)) {
            lines.add("<white>" + line);
        }
        lines.add("");
        lines.add("<dark_gray>以下数值会随等级变化");
        return lines;
    }

    private List<String> levelTable() {
        List<String> lines = new ArrayList<>();
        int max = definition.maxLevel();
        int shown = Math.min(max, 5);
        for (int level = 1; level <= shown; level++) {
            lines.add("<gold>" + level + " 级");
            List<String> description = definition.descriptionAt(level);
            if (description.isEmpty()) {
                lines.add("<dark_gray>  -");
            } else {
                for (String line : description) {
                    lines.add("<dark_gray>  " + line);
                }
            }
        }
        if (max > shown) {
            lines.add("<gray>…… 最高 " + max + " 级");
        }
        return lines;
    }

    private List<String> acquisitionLines() {
        EnchantDefinition.Acquisition acquisition = definition.acquisition();
        List<String> lines = new ArrayList<>();
        lines.add(sourceLine("附魔台", acquisition.table(), false));
        lines.add(sourceLine("村民交易", acquisition.villager(), true));
        lines.add(sourceLine("战利品", acquisition.loot(), false));
        lines.add("<gray>铁砧合并: " + (acquisition.anvil() ? "<green>允许" : "<red>禁止"));
        lines.add("<gray>附魔书: " + (acquisition.book() ? "<green>允许" : "<red>禁止"));
        return lines;
    }

    private String sourceLine(String label, EnchantDefinition.Source source, boolean showPrice) {
        if (!source.enabled()) {
            return "<gray>" + label + ": <red>不可用";
        }
        StringBuilder builder = new StringBuilder("<gray>").append(label).append(": <green>可用");
        builder.append(" <dark_gray>(").append(source.minLevel()).append("-").append(source.maxLevel()).append(" 级)");
        if (showPrice) {
            builder.append(" <dark_gray>· ").append(source.price()).append(" 绿宝石");
        }
        return builder.toString();
    }
}
