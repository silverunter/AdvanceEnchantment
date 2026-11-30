package com.silverenchant.listener;

import com.silverenchant.SilverEnchantments;
import com.silverenchant.api.event.EnchantTriggerEvent;
import com.silverenchant.condition.ConditionRegistry;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EffectRegistry;
import com.silverenchant.effect.EnchantEffect;
import com.silverenchant.effect.Trigger;
import com.silverenchant.enchant.EffectConfig;
import com.silverenchant.enchant.EnchantDefinition;
import com.silverenchant.enchant.EnchantStorage;
import com.silverenchant.util.ItemUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 所有触发器共用一个监听器，避免每个附魔各注册一堆事件。
 */
public final class TriggerListener implements Listener {

    /** 防止爆炸/闪电等二次伤害递归触发。 */
    private static final Set<UUID> BUSY = ConcurrentHashMap.newKeySet();
    private static final Set<String> WARNED_EFFECTS = ConcurrentHashMap.newKeySet();

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        Player attacker = resolveAttacker(event.getDamager());
        LivingEntity victim = event.getEntity() instanceof LivingEntity living ? living : null;

        if (attacker != null && !attacker.equals(event.getEntity())) {
            Trigger trigger = event.getDamager() instanceof Projectile ? Trigger.PROJECTILE_HIT : Trigger.MELEE_ATTACK;
            dispatch(trigger, attacker, attacker.getInventory().getItemInMainHand(), event, victim);
        }

        if (event.getEntity() instanceof Player defender && !defender.equals(attacker)) {
            dispatch(Trigger.TAKE_DAMAGE, defender, defender.getInventory().getItemInOffHand(), event, defender);
            for (ItemStack armor : defender.getInventory().getArmorContents()) {
                dispatch(Trigger.TAKE_DAMAGE, defender, armor, event, defender);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            return;
        }
        dispatch(Trigger.KILL_ENTITY, killer, killer.getInventory().getItemInMainHand(), event, event.getEntity());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        dispatch(Trigger.BLOCK_BREAK, event.getPlayer(), event.getPlayer().getInventory().getItemInMainHand(), event, null);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onItemDamage(PlayerItemDamageEvent event) {
        dispatch(Trigger.ITEM_DAMAGE, event.getPlayer(), event.getItem(), event, null);
    }

    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player player) {
            return player;
        }
        return null;
    }

    private void dispatch(Trigger trigger, Player player, ItemStack item, Event event, LivingEntity victim) {
        if (ItemUtils.isEmpty(item)) {
            return;
        }
        SilverEnchantments plugin = SilverEnchantments.get();
        if (plugin == null) {
            return;
        }

        Map<String, Integer> enchants = EnchantStorage.getEnchants(item);
        if (enchants.isEmpty()) {
            return;
        }

        if (!BUSY.add(player.getUniqueId())) {
            return;
        }

        try {
            for (Map.Entry<String, Integer> entry : enchants.entrySet()) {
                EnchantDefinition definition = plugin.enchants().get(entry.getKey());
                if (definition == null || !definition.enabled() || !definition.hasTrigger(trigger)) {
                    continue;
                }

                EffectContext context = new EffectContext(plugin, player, victim, item, definition,
                        entry.getValue(), trigger, event);
                if (!ConditionRegistry.testAll(definition.conditions(), context)) {
                    continue;
                }

                EnchantTriggerEvent apiEvent = new EnchantTriggerEvent(context);
                Bukkit.getPluginManager().callEvent(apiEvent);
                if (apiEvent.isCancelled()) {
                    continue;
                }

                for (EffectConfig effect : definition.effects()) {
                    if (!effect.runsOn(trigger)) {
                        continue;
                    }
                    if (!ConditionRegistry.testAll(effect.conditions(), context)) {
                        continue;
                    }

                    EnchantEffect implementation = EffectRegistry.get(effect.id());
                    if (implementation == null) {
                        if (WARNED_EFFECTS.add(effect.id())) {
                            plugin.getLogger().warning("未知效果: " + effect.id() + "（附魔 " + definition.id() + "）");
                        }
                        continue;
                    }

                    try {
                        implementation.execute(context, new Args(effect.args(), context));
                    } catch (RuntimeException exception) {
                        plugin.getLogger().warning("执行效果 " + effect.id() + " 失败（附魔 "
                                + definition.id() + "）: " + exception.getMessage());
                        if (plugin.config().debug()) {
                            exception.printStackTrace();
                        }
                    }
                }
            }
        } finally {
            BUSY.remove(player.getUniqueId());
        }
    }

}
