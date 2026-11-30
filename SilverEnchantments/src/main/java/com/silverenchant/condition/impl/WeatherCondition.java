package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

import java.util.Locale;

public final class WeatherCondition implements EnchantCondition {

    @Override
    public String id() {
        return "weather";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        String type = args.string("type", "clear").toLowerCase(Locale.ROOT);
        return switch (type) {
            case "rain", "storm" -> context.world().hasStorm() && !context.world().isThundering();
            case "thunder" -> context.world().isThundering();
            default -> !context.world().hasStorm();
        };
    }
}
