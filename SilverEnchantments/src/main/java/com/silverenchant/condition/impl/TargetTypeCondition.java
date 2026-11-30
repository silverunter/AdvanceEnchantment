package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import org.bukkit.entity.LivingEntity;

import java.util.List;
import java.util.Locale;

public final class TargetTypeCondition implements EnchantCondition {

    @Override
    public String id() {
        return "target-type";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        LivingEntity victim = context.victim();
        if (victim == null) {
            return false;
        }
        List<String> types = args.list("types");
        if (types.isEmpty()) {
            return true;
        }

        String entityType = victim.getType().name().toLowerCase(Locale.ROOT);
        String category = victim.getCategory().name().toLowerCase(Locale.ROOT);

        for (String type : types) {
            String normalized = type.toLowerCase(Locale.ROOT);
            if (normalized.equals(entityType) || normalized.equals(category)) {
                return true;
            }
        }
        return false;
    }
}
