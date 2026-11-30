package com.silverenchant.util;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Locale;

public final class ItemUtils {

    private ItemUtils() {
    }

    public static boolean isEmpty(ItemStack item) {
        return item == null || item.getType().isAir();
    }

    public static boolean isBook(ItemStack item) {
        return !isEmpty(item) && (item.getType() == Material.ENCHANTED_BOOK || item.getType() == Material.BOOK);
    }

    public static boolean sameItem(ItemStack first, ItemStack second) {
        return first != null && second != null && first.isSimilar(second);
    }

    public static String humanize(Material material) {
        String name = material.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        StringBuilder builder = new StringBuilder(name.length());
        boolean upper = true;
        for (char c : name.toCharArray()) {
            if (c == ' ') {
                upper = true;
                builder.append(c);
            } else if (upper) {
                builder.append(Character.toUpperCase(c));
                upper = false;
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    public static String describePosition(Location location) {
        if (location == null || location.getWorld() == null) {
            return "?";
        }
        return location.getWorld().getName() + " " + location.getBlockX() + ", "
                + location.getBlockY() + ", " + location.getBlockZ();
    }

    public static ItemMeta metaOrNull(ItemStack item) {
        if (isEmpty(item) || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta();
    }
}
