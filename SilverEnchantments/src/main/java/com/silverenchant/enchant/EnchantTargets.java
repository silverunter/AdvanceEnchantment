package com.silverenchant.enchant;

import org.bukkit.Material;
import org.bukkit.Tag;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 物品适用范围解析。
 *
 * <p>targets 支持类别（SWORD / AXE / HELMET / WEAPON / ARMOR / ALL …）、
 * 原版物品标签以及具体 Material 名。</p>
 */
public final class EnchantTargets {

    private static final Map<String, List<Tag<Material>>> CATEGORY_TAGS = Map.of(
            "SWORD", List.of(Tag.ITEMS_SWORDS),
            "AXE", List.of(Tag.ITEMS_AXES),
            "PICKAXE", List.of(Tag.ITEMS_PICKAXES),
            "SHOVEL", List.of(Tag.ITEMS_SHOVELS),
            "HOE", List.of(Tag.ITEMS_HOES),
            "HELMET", List.of(Tag.ITEMS_HEAD_ARMOR),
            "CHESTPLATE", List.of(Tag.ITEMS_CHEST_ARMOR),
            "LEGGINGS", List.of(Tag.ITEMS_LEG_ARMOR),
            "BOOTS", List.of(Tag.ITEMS_FOOT_ARMOR)
    );

    private static final Map<String, List<Material>> CATEGORY_MATERIALS = Map.of(
            "BOW", List.of(Material.BOW),
            "CROSSBOW", List.of(Material.CROSSBOW),
            "TRIDENT", List.of(Material.TRIDENT),
            "MACE", List.of(Material.MACE),
            "SHIELD", List.of(Material.SHIELD),
            "ELYTRA", List.of(Material.ELYTRA),
            "FISHING_ROD", List.of(Material.FISHING_ROD)
    );

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("SWORD", "剑"),
            Map.entry("AXE", "斧"),
            Map.entry("PICKAXE", "镐"),
            Map.entry("SHOVEL", "锹"),
            Map.entry("HOE", "锄"),
            Map.entry("HELMET", "头盔"),
            Map.entry("CHESTPLATE", "胸甲"),
            Map.entry("LEGGINGS", "护腿"),
            Map.entry("BOOTS", "靴子"),
            Map.entry("BOW", "弓"),
            Map.entry("CROSSBOW", "弩"),
            Map.entry("TRIDENT", "三叉戟"),
            Map.entry("MACE", "重锤"),
            Map.entry("SHIELD", "盾牌"),
            Map.entry("ELYTRA", "鞘翅"),
            Map.entry("FISHING_ROD", "钓鱼竿")
    );

    private EnchantTargets() {
    }

    public static Set<Material> parse(List<String> entries) {
        Set<Material> materials = EnumSet.noneOf(Material.class);
        if (entries == null || entries.isEmpty()) {
            return weaponTargets();
        }

        for (String raw : entries) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String key = raw.trim().toUpperCase(Locale.ROOT);
            switch (key) {
                case "WEAPON" -> materials.addAll(weaponTargets());
                case "ARMOR" -> materials.addAll(armorTargets());
                case "TOOL" -> {
                    materials.addAll(Tag.ITEMS_PICKAXES.getValues());
                    materials.addAll(Tag.ITEMS_SHOVELS.getValues());
                    materials.addAll(Tag.ITEMS_HOES.getValues());
                }
                case "RANGED" -> {
                    materials.add(Material.BOW);
                    materials.add(Material.CROSSBOW);
                    materials.add(Material.TRIDENT);
                }
                case "ALL" -> {
                    for (Material material : Material.values()) {
                        if (material.isItem() && !material.isAir()) {
                            materials.add(material);
                        }
                    }
                }
                default -> {
                    List<Tag<Material>> tags = CATEGORY_TAGS.get(key);
                    if (tags != null) {
                        for (Tag<Material> tag : tags) {
                            materials.addAll(tag.getValues());
                        }
                        continue;
                    }
                    List<Material> singles = CATEGORY_MATERIALS.get(key);
                    if (singles != null) {
                        materials.addAll(singles);
                        continue;
                    }
                    Material material = Material.matchMaterial(key);
                    if (material != null && material.isItem()) {
                        materials.add(material);
                    }
                }
            }
        }

        return materials.isEmpty() ? weaponTargets() : materials;
    }

    public static List<String> describe(Set<Material> targets) {
        Set<String> labels = new LinkedHashSet<>();
        Set<Material> remaining = targets.isEmpty() ? EnumSet.noneOf(Material.class) : EnumSet.copyOf(targets);

        for (Map.Entry<String, List<Tag<Material>>> entry : CATEGORY_TAGS.entrySet()) {
            Set<Material> values = new LinkedHashSet<>();
            for (Tag<Material> tag : entry.getValue()) {
                values.addAll(tag.getValues());
            }
            if (!values.isEmpty() && remaining.containsAll(values)) {
                labels.add(LABELS.getOrDefault(entry.getKey(), entry.getKey()));
                remaining.removeAll(values);
            }
        }
        for (Map.Entry<String, List<Material>> entry : CATEGORY_MATERIALS.entrySet()) {
            if (remaining.containsAll(entry.getValue())) {
                labels.add(LABELS.getOrDefault(entry.getKey(), entry.getKey()));
                remaining.removeAll(entry.getValue());
            }
        }
        for (Material material : remaining) {
            labels.add(com.silverenchant.util.ItemUtils.humanize(material));
        }

        return new ArrayList<>(labels);
    }

    private static Set<Material> weaponTargets() {
        Set<Material> materials = EnumSet.noneOf(Material.class);
        materials.addAll(Tag.ITEMS_SWORDS.getValues());
        materials.addAll(Tag.ITEMS_AXES.getValues());
        return materials;
    }

    private static Set<Material> armorTargets() {
        Set<Material> materials = EnumSet.noneOf(Material.class);
        materials.addAll(Tag.ITEMS_HEAD_ARMOR.getValues());
        materials.addAll(Tag.ITEMS_CHEST_ARMOR.getValues());
        materials.addAll(Tag.ITEMS_LEG_ARMOR.getValues());
        materials.addAll(Tag.ITEMS_FOOT_ARMOR.getValues());
        return materials;
    }
}
