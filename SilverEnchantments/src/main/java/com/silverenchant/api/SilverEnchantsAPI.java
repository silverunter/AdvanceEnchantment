package com.silverenchant.api;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.enchant.EnchantDefinition;
import com.silverenchant.enchant.EnchantService;
import com.silverenchant.enchant.EnchantStorage;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * 给其他插件使用的公开接口。
 */
public final class SilverEnchantsAPI {

    private static SilverEnchantments plugin;

    private SilverEnchantsAPI() {
    }

    public static void init(SilverEnchantments instance) {
        plugin = instance;
    }

    public static boolean isAvailable() {
        return plugin != null;
    }

    public static Optional<EnchantDefinition> getEnchant(String id) {
        return plugin == null ? Optional.empty() : plugin.enchants().find(id);
    }

    public static Collection<EnchantDefinition> getEnchants() {
        return plugin == null ? java.util.List.of() : plugin.enchants().all();
    }

    public static boolean isCustomEnchant(String id) {
        return getEnchant(id).isPresent();
    }

    public static Map<String, Integer> getEnchantsOn(ItemStack item) {
        return EnchantStorage.getEnchants(item);
    }

    public static int getLevel(ItemStack item, String id) {
        return EnchantStorage.getLevel(item, id);
    }

    public static EnchantService.Result apply(ItemStack item, String id, int level, Player player, boolean force) {
        if (plugin == null) {
            return EnchantService.Result.NOT_APPLICABLE;
        }
        EnchantDefinition definition = plugin.enchants().get(id);
        return definition == null
                ? EnchantService.Result.NOT_APPLICABLE
                : plugin.service().apply(item, definition, level, player, force);
    }

    public static boolean remove(ItemStack item, String id) {
        return plugin != null && plugin.service().remove(item, id);
    }

    public static ItemStack createBook(String id, int level) {
        if (plugin == null) {
            return null;
        }
        EnchantDefinition definition = plugin.enchants().get(id);
        return definition == null ? null : plugin.service().createBook(definition, level);
    }

    public static void refreshDisplay(ItemStack item) {
        EnchantStorage.refresh(item);
    }
}
