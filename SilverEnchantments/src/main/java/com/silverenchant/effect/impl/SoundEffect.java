package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EffectSupport;
import com.silverenchant.effect.EnchantEffect;
import org.bukkit.Sound;

public final class SoundEffect implements EnchantEffect {

    @Override
    public String id() {
        return "sound";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        Sound sound = EffectSupport.sound(args.string("sound", "entity.player.attack.strong"));
        if (sound == null) {
            context.warn("未知音效: " + args.string("sound", ""));
            return;
        }
        float volume = (float) Math.max(0, args.number("volume", 1));
        float pitch = (float) Math.max(0.1, args.number("pitch", 1));
        context.world().playSound(context.location(), sound, volume, pitch);
    }
}
