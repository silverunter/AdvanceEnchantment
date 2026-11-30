package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

public final class TimeCondition implements EnchantCondition {

    @Override
    public String id() {
        return "time";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        int min = args.integer("min", 0);
        int max = args.integer("max", 24000);
        long time = context.world().getTime() % 24000L;
        if (min <= max) {
            return time >= min && time <= max;
        }
        return time >= min || time <= max;
    }
}
