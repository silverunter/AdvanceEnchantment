package com.silverenchant.condition;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

public interface EnchantCondition {

    String id();

    boolean test(EffectContext context, Args args);
}
