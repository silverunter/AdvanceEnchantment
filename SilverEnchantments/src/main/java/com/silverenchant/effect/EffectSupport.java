package com.silverenchant.effect;

import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;

/**
 * 把配置里的字符串解析成 Bukkit 注册表对象。
 */
public final class EffectSupport {

    private EffectSupport() {
    }

    public static PotionEffectType potion(String raw) {
        NamespacedKey key = key(raw);
        return key == null ? null : Registry.MOB_EFFECT.get(key);
    }

    public static Sound sound(String raw) {
        NamespacedKey key = key(raw);
        return key == null ? null : Registry.SOUNDS.get(key);
    }

    public static Particle particle(String raw) {
        NamespacedKey key = key(raw);
        return key == null ? null : Registry.PARTICLE_TYPE.get(key);
    }

    private static NamespacedKey key(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String value = raw.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        if (value.contains(":")) {
            NamespacedKey key = NamespacedKey.fromString(value);
            return key == null ? null : key;
        }
        return NamespacedKey.minecraft(value);
    }
}
