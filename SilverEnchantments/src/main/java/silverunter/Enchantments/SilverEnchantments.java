package silverunter.Enchantments;

import com.github.retrooper.packetevents.PacketEvents;
import org.bukkit.plugin.java.JavaPlugin;
import silverunter.Enchantments.Enchantments.LifeStealEnchantListener;
import silverunter.Enchantments.Enchantments.LightningEnchantListener;
import silverunter.Enchantments.Enchantments.VenomEnchantListener;
import silverunter.Enchantments.acquisition.AnvilEnchantListener;
import silverunter.Enchantments.acquisition.EnchantTableListener;
import silverunter.Enchantments.acquisition.LootEnchantListener;
import silverunter.Enchantments.acquisition.VillagerEnchantListener;
import silverunter.Enchantments.packet.EnchantPacketListener;
import silverunter.Enchantments.util.EnchantPDCUtil;
import silverunter.Enchantments.util.EnchantRegistry;

public final class SilverEnchantments extends JavaPlugin {

    public static SilverEnchantments INSTANCE;

    @Override
    public void onEnable() {
        INSTANCE = this;

        // 初始化 PDC
        EnchantPDCUtil.init(this);
        getCommand("se").setExecutor(new EnchantCommand(this));
        // 注册 PacketEvent 监听
        PacketEvents.getAPI().getEventManager().registerListener(new EnchantPacketListener());
        EnchantRegistry.load(this);
        getServer().getPluginManager().registerEvents(new LightningEnchantListener(), this);
        getServer().getPluginManager().registerEvents(new VenomEnchantListener(), this);
        getServer().getPluginManager().registerEvents(new LifeStealEnchantListener(), this);
        getServer().getPluginManager().registerEvents(new EnchantTableListener(), this);
        getServer().getPluginManager().registerEvents(new AnvilEnchantListener(), this);
        getServer().getPluginManager().registerEvents(new VillagerEnchantListener(this), this);
        getServer().getPluginManager().registerEvents(new LootEnchantListener(), this);
    }
}