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
import org.bukkit.ChatColor;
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

        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.removeIf(line -> line.contains(IDENTIFIER));

        int index = 0;
        for (Map.Entry<String, Integer> entry : enchants.entrySet()) {
            String plainName = ChatColor.stripColor(EnchantRegistry.getDisplayName(entry.getKey()));
            String levelRoman = toRoman(entry.getValue());
            String line = "§7" + plainName + " §7" + levelRoman + IDENTIFIER;
            lore.add(index++, line);
        }

        meta.setLore(lore);
        meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        return item;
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