package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public final class KnockbackEffect implements EnchantEffect {

    @Override
    public String id() {
        return "knockback";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        LivingEntity victim = context.victim();
        if (victim == null) {
            return;
        }
        double strength = Math.max(0, args.number("strength", 0.4));
        double vertical = args.number("vertical", 0.25);
        if (strength <= 0) {
            return;
        }

        Vector direction = victim.getLocation().toVector().subtract(context.player().getLocation().toVector());
        direction.setY(0);
        if (direction.lengthSquared() < 1.0E-6) {
            direction = context.player().getLocation().getDirection().setY(0);
        }
        if (direction.lengthSquared() < 1.0E-6) {
            return;
        }

        direction.normalize().multiply(strength).setY(vertical);
        victim.setVelocity(victim.getVelocity().add(direction));
    }
}
