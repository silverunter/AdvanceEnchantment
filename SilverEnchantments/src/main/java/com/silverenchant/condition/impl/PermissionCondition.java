package com.silverenchant.condition.impl;

import com.silverenchant.condition.EnchantCondition;
import com.silverenchant.effect.Args;
import com.silverenchant.effect.EffectContext;

public final class PermissionCondition implements EnchantCondition {

    @Override
    public String id() {
        return "permission";
    }

    @Override
    public boolean test(EffectContext context, Args args) {
        String permission = args.string("permission", "");
        return permission.isBlank() || context.player().hasPermission(permission);
    }
}
