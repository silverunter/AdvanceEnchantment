package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;

public final class HealthCondition implements EnchantCondition {

    @Override
    public String id() {
        return "health";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        AttributeInstance attribute = context.player().getAttribute(Attribute.MAX_HEALTH);
        double max = attribute == null ? 20 : attribute.getValue();
        if (max <= 0) {
            return false;
        }
        double percent = context.player().getHealth() / max * 100.0;
        double above = args.number("above", -1);
        double below = args.number("below", 101);
        return percent > above && percent < below;
    }
}
