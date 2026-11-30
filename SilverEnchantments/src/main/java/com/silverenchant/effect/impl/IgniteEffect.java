package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;
import org.bukkit.entity.LivingEntity;

public final class IgniteEffect implements EnchantEffect {

    @Override
    public String id() {
        return "ignite";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        LivingEntity target = "self".equalsIgnoreCase(args.string("target", "victim"))
                ? context.player()
                : context.victim();
        if (target == null) {
            return;
        }
        int ticks = Math.max(1, args.integer("ticks", 60));
        target.setFireTicks(Math.max(target.getFireTicks(), ticks));
    }
}
