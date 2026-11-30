package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;

public final class HealEffect implements EnchantEffect {

    @Override
    public String id() {
        return "heal";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        context.heal(args.number("amount", 2));
    }
}
