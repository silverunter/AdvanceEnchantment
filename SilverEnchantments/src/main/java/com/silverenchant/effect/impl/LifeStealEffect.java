package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;

public final class LifeStealEffect implements EnchantEffect {

    @Override
    public String id() {
        return "life_steal";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        double percent = args.number("percent", 0.05);
        if (percent <= 0) {
            return;
        }
        double base = context.finalDamage() > 0 ? context.finalDamage() : context.damage();
        context.heal(base * percent);
    }
}
