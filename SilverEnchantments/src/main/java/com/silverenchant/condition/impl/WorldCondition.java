package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

import java.util.List;
import java.util.Locale;

public final class WorldCondition implements EnchantCondition {

    @Override
    public String id() {
        return "world";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        List<String> worlds = args.list("worlds");
        if (worlds.isEmpty()) {
            worlds = args.list("world");
        }
        if (worlds.isEmpty()) {
            return true;
        }

        String current = context.player().getWorld().getName().toLowerCase(Locale.ROOT);
        boolean hasIncludes = false;
        boolean matched = false;

        for (String world : worlds) {
            String normalized = world.toLowerCase(Locale.ROOT);
            if (normalized.startsWith("!")) {
                if (current.equals(normalized.substring(1))) {
                    return false;
                }
            } else {
                hasIncludes = true;
                if (current.equals(normalized)) {
                    matched = true;
                }
            }
        }
        return !hasIncludes || matched;
    }
}
