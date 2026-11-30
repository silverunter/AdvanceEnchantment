package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;
import org.bukkit.Location;

public final class LightningEffect implements EnchantEffect {

    @Override
    public String id() {
        return "lightning";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        Location location = context.location();
        boolean effectOnly = args.bool("effect-only", true);
        if (effectOnly) {
            context.world().strikeLightningEffect(location);
        } else {
            context.world().strikeLightning(location);
        }

        double damage = args.number("damage", 0);
        if (damage > 0 && context.victim() != null) {
            context.victim().damage(damage, context.player());
        }
    }
}
