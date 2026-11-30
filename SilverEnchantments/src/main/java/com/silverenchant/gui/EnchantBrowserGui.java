package com.silverenchant.gui;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.enchant.EnchantDefinition;
import com.silverenchant.enchant.EnchantManager;
import com.silverenchant.enchant.EnchantTargets;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class EnchantBrowserGui extends Gui {

    public enum Category {
        ALL("全部", Material.BOOK),
        WEAPON("武器", Material.DIAMOND_SWORD),
        ARMOR("护甲", Material.DIAMOND_CHESTPLATE),
        TOOL("工具", Material.DIAMOND_PICKAXE),
        RANGED("远程", Material.BOW),
        OTHER("其他", Material.ENDER_PEARL);

        private final String label;
        private final Material icon;

        Category(String label, Material icon) {
            this.label = label;
            this.icon = icon;
        }

        public String label() {
            return label;
        }

        public Material icon() {
            return icon;
        }
    }

    private static final int PER_PAGE = 36;
    private static final int CONTENT_START = 9;

    private static final Set<Material> WEAPON_MATERIALS = materials(
            Tag.ITEMS_SWORDS, Tag.ITEMS_AXES);
    private static final Set<Material> ARMOR_MATERIALS = materials(
            Tag.ITEMS_HEAD_ARMOR, Tag.ITEMS_CHEST_ARMOR, Tag.ITEMS_LEG_ARMOR, Tag.ITEMS_FOOT_ARMOR);
    private static final Set<Material> TOOL_MATERIALS = materials(
            Tag.ITEMS_PICKAXES, Tag.ITEMS_SHOVELS, Tag.ITEMS_HOES);

    static {
        WEAPON_MATERIALS.add(Material.MACE);
        WEAPON_MATERIALS.add(Material.TRIDENT);
        ARMOR_MATERIALS.add(Material.SHIELD);
        ARMOR_MATERIALS.add(Material.ELYTRA);
        TOOL_MATERIALS.add(Material.FISHING_ROD);
    }

    private final List<EnchantDefinition> all = new ArrayList<>();
    private Category category;
    private int page;

    public EnchantBrowserGui(SilverEnchantments plugin, Player player) {
        this(plugin, player, Category.ALL, 1);
    }

    public EnchantBrowserGui(SilverEnchantments plugin, Player player, Category category, int page) {
        super(plugin, player);
        this.category = category == null ? Category.ALL : category;
        this.page = Math.max(1, page);
        for (EnchantDefinition definition : plugin.enchants().enabled()) {
            all.add(definition);
        }
        all.sort((first, second) -> {
            int rarity = Integer.compare(first.rarity().order(), second.rarity().order());
            return rarity != 0 ? rarity : first.displayNamePlain().compareTo(second.displayNamePlain());
        });
    }

    public Category category() {
        return category;
    }

    public int page() {
        return page;
    }

    @Override
    protected String title() {
        return "✦ 附魔百科 ✦";
    }

    @Override
    protected int size() {
        return 54;
    }

    @Override
    protected void build() {
        fill(filler());

        set(0, button(Material.ARROW, "<gold>◀ 上一页", List.of("<gray>当前第 " + page + " 页")), event -> {
            if (page > 1) {
                page--;
                refresh();
            }
        });
        set(8, button(Material.ARROW, "<gold>下一页 ▶", List.of("<gray>当前第 " + page + " 页")), event -> {
            if (page < pages()) {
                page++;
                refresh();
            }
        });

        Category[] categories = Category.values();
        for (int index = 0; index < categories.length; index++) {
            Category entry = categories[index];
            boolean selected = entry == category;
            set(2 + index, item(entry.icon(), (selected ? "<green>" : "<white>") + entry.label(),
                    List.of(selected ? "<green>当前分类" : "<gray>点击筛选"), selected), event -> {
                category = entry;
                page = 1;
                refresh();
            });
        }

        List<EnchantDefinition> filtered = filtered();
        int pages = Math.max(1, (filtered.size() + PER_PAGE - 1) / PER_PAGE);
        if (page > pages) {
            page = pages;
        }

        int start = (page - 1) * PER_PAGE;
        for (int index = 0; index < PER_PAGE; index++) {
            int dataIndex = start + index;
            if (dataIndex >= filtered.size()) {
                break;
            }
            EnchantDefinition definition = filtered.get(dataIndex);
            set(CONTENT_START + index, bookItem(definition), event -> openDetail(definition));
        }

        set(47, button(Material.ARMOR_STAND, "<aqua>装备总览", List.of("<gray>查看当前装备上的自定义附魔")),
                event -> new EquipmentGui(plugin, player).open());
        set(49, button(Material.NAME_TAG, "<yellow>附魔百科",
                List.of("<gray>共 " + filtered.size() + " 个附魔", "<gray>第 " + page + "/" + pages + " 页")), null);
        set(51, button(Material.BARRIER, "<red>关闭", List.of("<gray>关闭界面")), event -> player.closeInventory());
    }

    private ItemStack bookItem(EnchantDefinition definition) {
        List<String> lore = new ArrayList<>();
        lore.add("<gray>稀有度: " + definition.rarity().color() + definition.rarity().displayName());
        lore.add("<gray>最高等级: <white>" + definition.maxLevel());
        lore.add("<gray>适用: <white>" + String.join("、", EnchantTargets.describe(definition.targets())));
        if (!definition.conflicts().isEmpty()) {
            lore.add("<gray>冲突: <red>" + String.join("、", definition.conflicts()));
        }
        if (!definition.description().isEmpty()) {
            lore.add("");
            definition.descriptionAt(1).forEach(line -> lore.add("<dark_gray>" + line));
        }
        lore.add("");
        lore.add("<yellow>点击查看详情");

        return item(Material.ENCHANTED_BOOK,
                definition.rarity().color() + definition.displayName(), lore, false);
    }

    private List<EnchantDefinition> filtered() {
        List<EnchantDefinition> result = new ArrayList<>();
        for (EnchantDefinition definition : all) {
            if (matches(definition)) {
                result.add(definition);
            }
        }
        return result;
    }

    private boolean matches(EnchantDefinition definition) {
        if (category == Category.ALL) {
            return true;
        }
        Set<Material> targets = definition.targets();
        return switch (category) {
            case WEAPON -> intersects(targets, WEAPON_MATERIALS);
            case ARMOR -> intersects(targets, ARMOR_MATERIALS);
            case TOOL -> intersects(targets, TOOL_MATERIALS);
            case RANGED -> targets.contains(Material.BOW) || targets.contains(Material.CROSSBOW);
            case OTHER -> !intersects(targets, WEAPON_MATERIALS)
                    && !intersects(targets, ARMOR_MATERIALS)
                    && !intersects(targets, TOOL_MATERIALS)
                    && !targets.contains(Material.BOW)
                    && !targets.contains(Material.CROSSBOW);
            default -> true;
        };
    }

    private int pages() {
        return Math.max(1, (filtered().size() + PER_PAGE - 1) / PER_PAGE);
    }

    private void openDetail(EnchantDefinition definition) {
        new EnchantDetailGui(plugin, player, definition, category, page).open();
    }

    private static boolean intersects(Set<Material> first, Set<Material> second) {
        for (Material material : first) {
            if (second.contains(material)) {
                return true;
            }
        }
        return false;
    }

    private static Set<Material> materials(Tag<Material>... tags) {
        Set<Material> result = EnumSet.noneOf(Material.class);
        for (Tag<Material> tag : tags) {
            result.addAll(tag.getValues());
        }
        return result;
    }
}
