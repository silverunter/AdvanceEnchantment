package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;
import org.bukkit.event.entity.EntityDeathEvent;

public final class XpEffect implements EnchantEffect {

    @Override
    public String id() {
        return "xp";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        if (!(context.event() instanceof EntityDeathEvent event)) {
            return;
        }
        double multiplier = Math.max(0, args.number("multiplier", 1));
        int amount = args.integer("amount", 0);
        int result = (int) Math.round(event.getDroppedExp() * multiplier) + amount;
        event.setDroppedExp(Math.max(0, result));
    }
}
