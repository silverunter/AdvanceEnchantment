package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;

public final class DamageReductionEffect implements EnchantEffect {

    @Override
    public String id() {
        return "damage_reduction";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        double percent = Math.max(0, Math.min(1, args.number("percent", 0.2)));
        context.multiplyDamage(1 - percent);
    }
}
