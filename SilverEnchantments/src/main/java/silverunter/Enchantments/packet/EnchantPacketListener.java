package silverunter.Enchantments.packet;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientClickWindow;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientCreativeInventoryAction;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowItems;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import silverunter.Enchantments.util.EnchantPDCUtil;
import silverunter.Enchantments.util.EnchantRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EnchantPacketListener extends PacketListenerAbstract {

    // 隐形标识符：紧跟在等级后面，用于精准识别并清洗假 Lore
    private static final String IDENTIFIER = "§r§z";

    public EnchantPacketListener() {
        // 设为最高优先级，确保在服务器逻辑读包前完成清洗
        super(PacketListenerPriority.HIGHEST);
    }

    // ==========================================
    // 发包 (Server -> Client): 渲染视觉效果
    // ==========================================
    @Override
    public void onPacketSend(PacketSendEvent event) {
        // 处理单个槽位更新
        if (event.getPacketType() == PacketType.Play.Server.SET_SLOT) {
            WrapperPlayServerSetSlot packet = new WrapperPlayServerSetSlot(event);
            ItemStack newItem = process(packet.getItem());
            if (newItem != null) {
                packet.setItem(SpigotConversionUtil.fromBukkitItemStack(newItem));
            }
        }
        // 处理整个窗口更新
        else if (event.getPacketType() == PacketType.Play.Server.WINDOW_ITEMS) {
            WrapperPlayServerWindowItems packet = new WrapperPlayServerWindowItems(event);
            List<com.github.retrooper.packetevents.protocol.item.ItemStack> items = new ArrayList<>(packet.getItems());
            boolean changed = false;

            for (int i = 0; i < items.size(); i++) {
                ItemStack processed = process(items.get(i));
                if (processed != null) {
                    items.set(i, SpigotConversionUtil.fromBukkitItemStack(processed));
                    changed = true;
                }
            }

            if (changed) {
                packet.setItems(items);
            }
        }
    }

    // ==========================================
    // 收包 (Client -> Server): 拦截并清洗假数据
    // ==========================================
    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        // 1. 核心：清洗创造模式同步包 (防止 Lore 写回 NBT)
        if (event.getPacketType() == PacketType.Play.Client.CREATIVE_INVENTORY_ACTION) {
            WrapperPlayClientCreativeInventoryAction packet = new WrapperPlayClientCreativeInventoryAction(event);
            ItemStack item = SpigotConversionUtil.toBukkitItemStack(packet.getItemStack());

            if (cleanFakeData(item)) {
                packet.setItemStack(SpigotConversionUtil.fromBukkitItemStack(item));
            }
        }
        // 2. 处理窗口点击包
        else if (event.getPacketType() == PacketType.Play.Client.CLICK_WINDOW) {
            WrapperPlayClientClickWindow packet = new WrapperPlayClientClickWindow(event);

            // 清理鼠标指针上的物品
            ItemStack carried = SpigotConversionUtil.toBukkitItemStack(packet.getCarriedItemStack());
            if (cleanFakeData(carried)) {
                packet.setCarriedItemStack(SpigotConversionUtil.fromBukkitItemStack(carried));
            }
        }
    }

    // ==========================================
    // 处理逻辑：生成带标识符的 Lore
    // ==========================================
    private ItemStack process(com.github.retrooper.packetevents.protocol.item.ItemStack internal) {
        ItemStack original = SpigotConversionUtil.toBukkitItemStack(internal);
        if (original == null || original.getType().isAir()) return null;

        Map<String, Integer> enchants = EnchantPDCUtil.getAllEnchants(original);
        if (enchants.isEmpty()) return null;

        ItemStack item = original.clone();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        // --- 新增：处理物品标题颜色 ---
        // 获取物品当前的名字（如果没有改过名，则获取默认译名）
        String currentName = meta.hasDisplayName() ? meta.getDisplayName() : null;

        // 如果名字还没被这个插件染过色，我们就给它染上颜色（比如浅紫色 §d）
        // 或者你可以根据附魔类型来决定颜色
        if (currentName == null || !currentName.startsWith("§")) {
            // 获取物品类型的默认名称（例如：下界合金剑）
            String baseName = meta.hasDisplayName() ? meta.getDisplayName() : getFriendlyName(item.getType());
            meta.setDisplayName("§d" + baseName); // 强制改为浅紫色
        }

        // --- 原有的 Lore 处理逻辑 ---
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.removeIf(line -> line.contains(IDENTIFIER));

        int index = 0;
        for (Map.Entry<String, Integer> entry : enchants.entrySet()) {
            String name = EnchantRegistry.getDisplayName(entry.getKey());
            String levelRoman = toRoman(entry.getValue());
            // 确保这里不要在 name 前面加 §7，否则渐变会失效
            String line = name + " §7" + levelRoman + IDENTIFIER;
            lore.add(index++, line);
        }

        meta.setLore(lore);
        meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        return item;
    }

    // 辅助方法：获取物品的默认名称
    private String getFriendlyName(org.bukkit.Material material) {
        // 简单的转换逻辑，实际开发中建议用 Paper 的 TranslatableComponent
        String name = material.name().toLowerCase().replace("_", " ");
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    // ==========================================
    // 清洗逻辑：利用标识符一键剔除
    // ==========================================
    private boolean cleanFakeData(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        boolean changed = false;

        if (meta.hasLore()) {
            List<String> lore = meta.getLore();
            // 只要行内包含标识符，无论是什么附魔名统统移除
            if (lore.removeIf(line -> line.contains(IDENTIFIER))) {
                meta.setLore(lore);
                changed = true;
            }
        }

        // 清除视觉发光
        if (meta.hasEnchantmentGlintOverride()) {
            meta.setEnchantmentGlintOverride(null);
            changed = true;
        }

        if (changed) {
            item.setItemMeta(meta);
        }
        return changed;
    }



    private String toRoman(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> String.valueOf(level);
        };
    }
}