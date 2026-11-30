package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.List;
import java.util.Locale;

public final class BlockTypeCondition implements EnchantCondition {

    @Override
    public String id() {
        return "block-type";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        if (!(context.event() instanceof BlockBreakEvent event)) {
            return false;
        }
        List<String> blocks = args.list("blocks");
        if (blocks.isEmpty()) {
            return true;
        }
        String type = event.getBlock().getType().name();
        for (String block : blocks) {
            if (type.equalsIgnoreCase(block.trim())) {
                return true;
            }
        }
        return false;
    }
}
