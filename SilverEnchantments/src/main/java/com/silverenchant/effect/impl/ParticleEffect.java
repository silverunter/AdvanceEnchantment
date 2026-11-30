package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EffectSupport;
import com.silverenchant.effect.EnchantEffect;
import org.bukkit.Particle;

public final class ParticleEffect implements EnchantEffect {

    @Override
    public String id() {
        return "particle";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        Particle particle = EffectSupport.particle(args.string("particle", "crit"));
        if (particle == null) {
            context.warn("未知粒子: " + args.string("particle", ""));
            return;
        }
        int count = Math.max(1, args.integer("count", 8));
        double offset = Math.max(0, args.number("offset", 0.5));
        double extra = args.number("extra", 0);
        context.world().spawnParticle(particle, context.location().add(0, 1, 0),
                count, offset, offset, offset, extra);
    }
}
