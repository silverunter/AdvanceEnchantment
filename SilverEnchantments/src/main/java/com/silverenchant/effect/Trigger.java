package com.silverenchant.effect;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public enum Trigger {

    /** 玩家近战攻击命中。 */
    MELEE_ATTACK("melee_attack"),
    /** 玩家射出的弹射物命中。 */
    PROJECTILE_HIT("projectile_hit"),
    /** 玩家受到伤害（扫描护甲与副手）。 */
    TAKE_DAMAGE("take_damage"),
    /** 玩家击杀生物。 */
    KILL_ENTITY("kill_entity"),
    /** 玩家破坏方块。 */
    BLOCK_BREAK("block_break"),
    /** 玩家手持物品消耗耐久。 */
    ITEM_DAMAGE("item_damage");

    private final String id;

    Trigger(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Trigger parse(String raw) {
        if (raw == null) {
            return null;
        }
        String key = raw.trim().toLowerCase(Locale.ROOT);
        for (Trigger trigger : values()) {
            if (trigger.id.equals(key) || trigger.name().toLowerCase(Locale.ROOT).equals(key)) {
                return trigger;
            }
        }
        return null;
    }

    public static Set<Trigger> parseAll(List<String> raw) {
        Set<Trigger> triggers = EnumSet.noneOf(Trigger.class);
        if (raw == null) {
            return triggers;
        }
        for (String entry : raw) {
            Trigger trigger = parse(entry);
            if (trigger != null) {
                triggers.add(trigger);
            }
        }
        return triggers;
    }
}
