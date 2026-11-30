package com.silverenchant;

import com.silverenchant.acquisition.AnvilListener;
import com.silverenchant.acquisition.LootListener;
import com.silverenchant.acquisition.TableListener;
import com.silverenchant.acquisition.VillagerListener;
import com.silverenchant.api.SilverEnchantsAPI;
import com.silverenchant.command.SilverCommand;
import com.silverenchant.condition.ConditionRegistry;
import com.silverenchant.config.Messages;
import com.silverenchant.config.PluginConfig;
import com.silverenchant.effect.EffectRegistry;
import com.silverenchant.enchant.EnchantManager;
import com.silverenchant.enchant.EnchantService;
import com.silverenchant.enchant.RarityRegistry;
import com.silverenchant.gui.GuiListener;
import com.silverenchant.listener.DisplayListener;
import com.silverenchant.listener.DragDropListener;
import com.silverenchant.listener.TriggerListener;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class SilverEnchantments extends JavaPlugin {

    /** 首次启动时释放到 enchants/ 的默认附魔文件。 */
    public static final List<String> DEFAULT_ENCHANTS = List.of(
            "lightning.yml",
            "life_steal.yml",
            "venom_aspect.yml",
            "freeze.yml",
            "explosion.yml",
            "shadow_strike.yml",
            "soul_harvest.yml",
            "shield.yml",
            "weaken.yml"
    );

    private static SilverEnchantments instance;

    private PluginConfig config;
    private Messages messages;
    private EnchantManager enchants;
    private EnchantService service;
    private NamespacedKey customTradesKey;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        config = new PluginConfig(this);
        messages = new Messages(this);

        EffectRegistry.init();
        ConditionRegistry.init();
        RarityRegistry.load(this);

        enchants = new EnchantManager(this);
        enchants.load();

        service = new EnchantService(this);
        customTradesKey = new NamespacedKey(this, "custom_trades");

        registerListeners();
        registerCommands();

        SilverEnchantsAPI.init(this);

        getLogger().info("SilverEnchantments 已启用："
                + enchants.size() + " 个附魔，"
                + EffectRegistry.ids().size() + " 种效果，"
                + ConditionRegistry.ids().size() + " 种条件");
    }

    @Override
    public void onDisable() {
        instance = null;
    }

    public void reload() {
        config.load();
        messages.load();
        RarityRegistry.load(this);
        enchants.load();
    }

    private void registerListeners() {
        registerListener(new TriggerListener());
        registerListener(new TableListener(this));
        registerListener(new VillagerListener(this));
        registerListener(new LootListener(this));
        registerListener(new AnvilListener(this));
        registerListener(new DragDropListener(this));
        registerListener(new DisplayListener(this));
        registerListener(new GuiListener());
    }

    private void registerCommands() {
        SilverCommand executor = new SilverCommand(this);
        for (String name : List.of("silverenchant", "enchantbook", "enchanthelp")) {
            PluginCommand command = getCommand(name);
            if (command == null) {
                getLogger().warning("plugin.yml 中缺少命令: " + name);
                continue;
            }
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }

    private void registerListener(Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    public static SilverEnchantments get() {
        return instance;
    }

    public PluginConfig config() {
        return config;
    }

    public Messages messages() {
        return messages;
    }

    public EnchantManager enchants() {
        return enchants;
    }

    public EnchantService service() {
        return service;
    }

    public NamespacedKey customTradesKey() {
        return customTradesKey;
    }
}
