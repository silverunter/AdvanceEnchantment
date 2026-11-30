package com.silverenchant.enchant;

import com.silverenchant.effect.Trigger;

import java.util.List;
import java.util.Map;

/**
 * 一条效果配置，例如：
 * <pre>
 * - id: damage_multiplier
 *   triggers: [melee_attack]
 *   multiplier: "1 + 0.25 * %level%"
 *   conditions:
 *     - id: chance
 *       chance: "0.2"
 * </pre>
 */
public record EffectConfig(
        String id,
        List<Trigger> triggers,
        List<ConditionConfig> conditions,
        Map<String, Object> args
) {

    public boolean runsOn(Trigger trigger) {
        return triggers.isEmpty() || triggers.contains(trigger);
    }
}
