package com.silverenchant.api.event;

import com.silverenchant.effect.EffectContext;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * 附魔即将执行效果前触发，可取消本次触发。
 */
public class EnchantTriggerEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final EffectContext context;
    private boolean cancelled;

    public EnchantTriggerEvent(@NotNull EffectContext context) {
        this.context = context;
    }

    @NotNull
    public EffectContext getContext() {
        return context;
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
