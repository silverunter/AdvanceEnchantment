package silverunter.Enchantments.util;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public final class EnchantApplicability {

    private static final Map<String, Tag<Material>> CATEGORY_TAGS = Map.of(
            "SWORD", Tag.ITEMS_SWORDS,
            "AXE", Tag.ITEMS_AXES,
            "HELMET", Tag.ITEMS_HEAD_ARMOR,
            "CHESTPLATE", Tag.ITEMS_CHEST_ARMOR,
            "LEGGINGS", Tag.ITEMS_LEG_ARMOR,
            "BOOTS", Tag.ITEMS_FOOT_ARMOR
    );

    private static final Map<String, Material> CATEGORY_SINGLE = Map.of(
            "BOW", Material.BOW,
            "CROSSBOW", Material.CROSSBOW,
            "TRIDENT", Material.TRIDENT,
            "MACE", Material.MACE
    );

    private EnchantApplicability() {
    }

    public static Set<Material> parseApplicable(List<String> entries) {
        if (entries == null || entries.isEmpty()) {
            return defaultWeaponMaterials();
        }

        Set<Material> materials = EnumSet.noneOf(Material.class);
        for (String raw : entries) {
            String key = raw.trim().toUpperCase(Locale.ROOT);
            Tag<Material> tag = CATEGORY_TAGS.get(key);
            if (tag != null) {
                materials.addAll(tag.getValues());
                continue;
            }
            Material single = CATEGORY_SINGLE.get(key);
            if (single != null) {
                materials.add(single);
                continue;
            }
            Material material = Material.matchMaterial(key);
            if (material != null) {
                materials.add(material);
            }
        }
        return materials.isEmpty() ? defaultWeaponMaterials() : materials;
    }

    public static boolean canApply(ItemStack item, EnchantRegistry.EnchantData data) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        return data.applicableMaterials().contains(item.getType());
    }

    public static boolean canApplyToBook(ItemStack item, EnchantRegistry.EnchantData data) {
        if (item == null) {
            return false;
        }
        Material type = item.getType();
        return type == Material.BOOK || type == Material.ENCHANTED_BOOK;
    }

    private static Set<Material> defaultWeaponMaterials() {
        Set<Material> materials = EnumSet.noneOf(Material.class);
        materials.addAll(Tag.ITEMS_SWORDS.getValues());
        materials.addAll(Tag.ITEMS_AXES.getValues());
        return materials;
    }
}
