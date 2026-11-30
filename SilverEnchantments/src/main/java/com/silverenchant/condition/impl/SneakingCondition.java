package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

public final class SneakingCondition implements EnchantCondition {

    @Override
    public String id() {
        return "sneaking";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        return context.player().isSneaking() == args.bool("value", true);
    }
}
