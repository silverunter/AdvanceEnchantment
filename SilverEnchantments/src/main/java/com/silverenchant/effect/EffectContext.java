package com.silverenchant.effect;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.enchant.EnchantDefinition;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 效果执行上下文：把「谁、用哪件物品、什么附魔、多少级、触发了什么事件」打包在一起。
 */
public final class EffectContext {

    private final SilverEnchantments plugin;
    private final Player player;
    private final LivingEntity victim;
    private final ItemStack item;
    private final EnchantDefinition enchant;
    private final int level;
    private final Trigger trigger;
    private final Event event;

    public EffectContext(SilverEnchantments plugin, Player player, LivingEntity victim, ItemStack item,
                         EnchantDefinition enchant, int level, Trigger trigger, Event event) {
        this.plugin = plugin;
        this.player = player;
        this.victim = victim;
        this.item = item;
        this.enchant = enchant;
        this.level = level;
        this.trigger = trigger;
        this.event = event;
    }

    public SilverEnchantments plugin() {
        return plugin;
    }

    public Player player() {
        return player;
    }

    public LivingEntity victim() {
        return victim;
    }

    public ItemStack item() {
        return item;
    }

    public EnchantDefinition enchant() {
        return enchant;
    }

    public int level() {
        return level;
    }

    public Trigger trigger() {
        return trigger;
    }

    public Event event() {
        return event;
    }

    public Map<String, Double> variables() {
        return enchant.variables(level);
    }

    public double evaluate(String expression) {
        return enchant.evaluate(expression, level);
    }

    public double random() {
        return ThreadLocalRandom.current().nextDouble();
    }

    public boolean chance(double probability) {
        if (probability <= 0) {
            return false;
        }
        return probability >= 1 || random() < probability;
    }

    // ------------------------------------------------------------------
    // 伤害操作
    // ------------------------------------------------------------------

    public EntityDamageEvent damageEvent() {
        return event instanceof EntityDamageEvent damage ? damage : null;
    }

    public double damage() {
        EntityDamageEvent damage = damageEvent();
        return damage == null ? 0 : damage.getDamage();
    }

    public double finalDamage() {
        EntityDamageEvent damage = damageEvent();
        return damage == null ? 0 : damage.getFinalDamage();
    }

    public void setDamage(double value) {
        EntityDamageEvent damage = damageEvent();
        if (damage != null) {
            damage.setDamage(Math.max(0, value));
        }
    }

    public void multiplyDamage(double factor) {
        setDamage(damage() * Math.max(0, factor));
    }

    public void addDamage(double amount) {
        setDamage(damage() + amount);
    }

    public void reduceDamage(double amount) {
        setDamage(Math.max(0, damage() - Math.max(0, amount)));
    }

    public void cancelDamage() {
        setDamage(0);
    }

    // ------------------------------------------------------------------
    // 其他辅助
    // ------------------------------------------------------------------

    public void heal(double amount) {
        if (amount <= 0 || player.isDead()) {
            return;
        }
        AttributeInstance attribute = player.getAttribute(Attribute.MAX_HEALTH);
        double maxHealth = attribute == null ? 20.0 : attribute.getValue();
        player.setHealth(Math.min(maxHealth, player.getHealth() + amount));
    }

    public World world() {
        return player.getWorld();
    }

    public Location location() {
        return victim != null ? victim.getLocation() : player.getLocation();
    }

    public void warn(String message) {
        plugin.getLogger().warning("[" + enchant.id() + "/" + trigger.id() + "] " + message);
    }

    public void debug(String message) {
        if (plugin.config().debug()) {
            plugin.getLogger().info("[" + enchant.id() + "/" + trigger.id() + "] " + message);
        }
    }
}
