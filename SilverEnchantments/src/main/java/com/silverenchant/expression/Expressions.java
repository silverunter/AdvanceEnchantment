package com.silverenchant.expression;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Expressions {

    private static final Map<String, Expression> CACHE = new ConcurrentHashMap<>();

    private Expressions() {
    }

    public static double evaluate(String source, Map<String, Double> variables) {
        if (source == null || source.isBlank()) {
            throw new ExpressionException("表达式不能为空");
        }
        String key = source.trim();
        Expression expression = CACHE.computeIfAbsent(key, Expression::compile);
        return expression.evaluate(variables);
    }

    public static double evaluate(String source, Map<String, Double> variables, double fallback) {
        try {
            return evaluate(source, variables);
        } catch (RuntimeException exception) {
            return fallback;
        }
    }

    /**
     * 数值格式化：整数不带小数点，其余最多保留三位小数。
     */
    public static String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "0";
        }
        if (Math.abs(value - Math.rint(value)) < 1.0E-6) {
            return String.valueOf((long) Math.rint(value));
        }
        String text = String.format(Locale.ROOT, "%.3f", value);
        text = text.replaceAll("0+$", "");
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }
}
