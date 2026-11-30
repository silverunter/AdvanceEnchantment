package com.silverenchant.effect.impl;

import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;
import com.silverenchant.effect.EnchantEffect;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public final class DropMultiplierEffect implements EnchantEffect {

    @Override
    public String id() {
        return "drop_multiplier";
    }

    @Override
    public void execute(EffectContext context, Args args) {
        if (!(context.event() instanceof EntityDeathEvent event)) {
            return;
        }
        double multiplier = Math.max(1, Math.min(8, args.number("multiplier", 1)));
        if (multiplier <= 1) {
            return;
        }
        for (ItemStack drop : event.getDrops()) {
            if (drop == null || drop.getType().isAir()) {
                continue;
            }
            int amount = drop.getAmount();
            drop.setAmount((int) Math.min(drop.getMaxStackSize(), Math.round(amount * multiplier)));
        }
    }
}
