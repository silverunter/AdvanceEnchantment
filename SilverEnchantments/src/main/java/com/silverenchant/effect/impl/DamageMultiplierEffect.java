package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;

public final class DamageMultiplierEffect implements EnchantEffect {

    @Override
    public String id() {
        return "damage_multiplier";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        double multiplier = args.number("multiplier", 1.0);
        if (multiplier != 1.0) {
            context.multiplyDamage(multiplier);
        }
    }
}
