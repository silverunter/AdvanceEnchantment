package com.silverenchant.enchant;

/**
 * 稀有度：影响附魔名称颜色、默认抽取权重与展示顺序。
 */
public record Rarity(String id, String displayName, String color, double weight, int order) {

    public static Rarity fallback() {
        return new Rarity("common", "普通", "<gray>", 100, 0);
    }
}
