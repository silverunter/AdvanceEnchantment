package com.silverenchant.effect;

public interface EnchantEffect {

    String id();

    void execute(EffectContext context, Args args);
}
