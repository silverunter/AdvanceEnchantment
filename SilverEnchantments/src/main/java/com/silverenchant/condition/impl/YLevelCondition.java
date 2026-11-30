package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

public final class YLevelCondition implements EnchantCondition {

    @Override
    public String id() {
        return "y-level";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        double y = context.location().getY();
        return y > args.number("above", -1000) && y < args.number("below", 1000);
    }
}
