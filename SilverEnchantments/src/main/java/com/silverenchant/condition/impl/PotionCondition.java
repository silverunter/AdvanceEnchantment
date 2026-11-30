package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EffectSupport;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffectType;

public final class PotionCondition implements EnchantCondition {

    @Override
    public String id() {
        return "has-potion-effect";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        PotionEffectType type = EffectSupport.potion(args.string("effect", ""));
        if (type == null) {
            context.warn("未知药水效果: " + args.string("effect", ""));
            return false;
        }
        LivingEntity target = "victim".equalsIgnoreCase(args.string("target", "self"))
                ? context.victim()
                : context.player();
        return target != null && target.hasPotionEffect(type);
    }
}
