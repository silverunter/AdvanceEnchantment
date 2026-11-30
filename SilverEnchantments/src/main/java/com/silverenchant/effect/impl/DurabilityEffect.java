package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;
import org.bukkit.event.player.PlayerItemDamageEvent;

public final class DurabilityEffect implements EnchantEffect {

    @Override
    public String id() {
        return "durability";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        if (!(context.event() instanceof PlayerItemDamageEvent event)) {
            return;
        }
        double chance = Math.max(0, Math.min(1, args.number("chance", 0.2)));
        if (context.chance(chance)) {
            event.setDamage(0);
        }
    }
}
