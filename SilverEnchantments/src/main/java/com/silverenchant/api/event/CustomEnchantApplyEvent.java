package com.silverenchant.api.event;

import com.silverenchant.enchant.EnchantDefinition;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 附魔即将被写入物品时触发，可取消。
 */
public class CustomEnchantApplyEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final ItemStack item;
    private final EnchantDefinition enchant;
    private final int level;
    private final Player player;
    private boolean cancelled;

    public CustomEnchantApplyEvent(@NotNull ItemStack item, @NotNull EnchantDefinition enchant,
                                   int level, @Nullable Player player) {
        this.item = item;
        this.enchant = enchant;
        this.level = level;
        this.player = player;
    }

    public ItemStack getItem() {
        return item;
    }

    public EnchantDefinition getEnchant() {
        return enchant;
    }

    public int getLevel() {
        return level;
    }

    @Nullable
    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
