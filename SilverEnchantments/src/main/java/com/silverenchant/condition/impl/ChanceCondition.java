package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

public final class ChanceCondition implements EnchantCondition {

    @Override
    public String id() {
        return "chance";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        return context.chance(args.number("chance", 0.1));
    }
}
