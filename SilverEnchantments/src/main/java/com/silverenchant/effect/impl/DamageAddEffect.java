package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;

public final class DamageAddEffect implements EnchantEffect {

    @Override
    public String id() {
        return "damage_add";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        double amount = args.number("amount", 0);
        if (amount != 0) {
            context.addDamage(amount);
        }
    }
}
