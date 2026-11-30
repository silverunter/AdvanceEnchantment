package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

public final class SprintingCondition implements EnchantCondition {

    @Override
    public String id() {
        return "sprinting";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        return context.player().isSprinting() == args.bool("value", true);
    }
}
