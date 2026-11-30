package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import org.bukkit.entity.LivingEntity;

public final class FireCondition implements EnchantCondition {

    @Override
    public String id() {
        return "on-fire";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        LivingEntity target = "victim".equalsIgnoreCase(args.string("target", "self"))
                ? context.victim()
                : context.player();
        return target != null && target.getFireTicks() > 0;
    }
}
