package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

public final class FoodCondition implements EnchantCondition {

    @Override
    public String id() {
        return "food";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        int food = context.player().getFoodLevel();
        return food > args.number("above", -1) && food < args.number("below", 21);
    }
}
