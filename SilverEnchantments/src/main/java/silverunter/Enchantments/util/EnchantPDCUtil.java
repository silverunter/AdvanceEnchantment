package silverunter.Enchantments.util;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class EnchantPDCUtil {
    private static JavaPlugin pluginInstance;
    private static final String IDENTIFIER_PREFIX = "se_";

    public static void init(JavaPlugin plugin) {
        pluginInstance = plugin;
    }

    /**
     * 写入附魔
     */
    public static void setEnchant(ItemStack item, String enchantId, int level) {
        // 1. 只检查插件实例、物品是否为空、以及物品是否为空气（空气无法拥有 Meta）
        if (pluginInstance == null || item == null || item.getType().isAir()) return;

        // 2. 获取 Meta。即便物品是“干净”的，这里也会返回一个可用的 Meta 对象
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        NamespacedKey key = new NamespacedKey(pluginInstance, IDENTIFIER_PREFIX + enchantId.toLowerCase());

        if (level <= 0) {
            meta.getPersistentDataContainer().remove(key);
        } else {
            // 校验注册表中的上限
            int max = getMaxLevel(enchantId);
            int finalLevel = Math.min(level, max);

            // 写入数据
            meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, finalLevel);

            // --- 可选：让物品产生附魔光泽 ---
            // 如果你希望物品加上自定义附魔后像原版一样“发光”，
            // 但又不显示原版附魔文字，可以加下面两行：
        /*
        meta.addEnchant(org.bukkit.enchantments.Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS);
        */
        }

        // 3. 关键：必须把修改后的 Meta 写回 ItemStack
        item.setItemMeta(meta);
    }

    /**
     * ✅ 核心：不再硬编码，而是直接转发给 EnchantRegistry
     */
    public static int getMaxLevel(String enchantId) {
        return EnchantRegistry.get(enchantId)
                .map(EnchantRegistry.EnchantData::maxLevel)
                .orElse(10); // 如果注册表没找到，给个默认兜底值
    }

    /**
     * 获取物品上的所有自定义附魔
     */
    public static Map<String, Integer> getAllEnchants(ItemStack item) {
        Map<String, Integer> enchants = new HashMap<>();
        if (item == null || !item.hasItemMeta()) return enchants;

        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();

        for (NamespacedKey key : pdc.getKeys()) {
            // 确保只读取本项目生成的 Key
            if (key.getNamespace().equals(pluginInstance.getName().toLowerCase())
                    && key.getKey().startsWith(IDENTIFIER_PREFIX)) {

                String id = key.getKey().substring(IDENTIFIER_PREFIX.length());
                Integer level = pdc.get(key, PersistentDataType.INTEGER);
                if (level != null) enchants.put(id, level);
            }
        }
        return enchants;
    }

    /**
     * 快速获取特定附魔等级
     */
    public static int getLevel(ItemStack item, String enchantId) {
        if (item == null || !item.hasItemMeta()) return 0;
        NamespacedKey key = new NamespacedKey(pluginInstance, IDENTIFIER_PREFIX + enchantId.toLowerCase());
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }
}