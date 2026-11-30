package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;

/**
 * 护盾：按固定值吸收本次伤害，并限制单次最多吸收伤害的百分比。
 */
public final class AbsorbEffect implements EnchantEffect {

    @Override
    public String id() {
        return "absorb";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        double amount = args.number("amount", 2);
        double maxPercent = Math.max(0, Math.min(1, args.number("max-percent", 0.8)));
        double damage = context.damage();
        if (amount <= 0 || damage <= 0) {
            return;
        }
        double absorbed = Math.min(amount, damage * maxPercent);
        if (absorbed > 0) {
            context.reduceDamage(absorbed);
        }
    }
}
