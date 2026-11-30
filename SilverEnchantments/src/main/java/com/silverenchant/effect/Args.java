package com.silverenchant.effect;

import com.silverenchant.expression.Expressions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 效果/条件参数读取器：数值参数既可以直接写数字，也可以写表达式（支持 {@code %level%}）。
 */
public final class Args {

    private final Map<String, Object> values;
    private final EffectContext context;

    public Args(Map<String, Object> values, EffectContext context) {
        this.values = values;
        this.context = context;
    }

    public double number(String key, double fallback) {
        Object value = values.get(key.toLowerCase(Locale.ROOT));
        if (value == null) {
            return fallback;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        String raw = String.valueOf(value).trim();
        if (raw.isEmpty()) {
            return fallback;
        }
        try {
            return Expressions.evaluate(raw, context.variables());
        } catch (RuntimeException exception) {
            context.warn("参数 " + key + " 的表达式无效: " + raw + " (" + exception.getMessage() + ")");
            return fallback;
        }
    }

    public double number(String key) {
        return number(key, 0);
    }

    public int integer(String key, int fallback) {
        return (int) Math.floor(number(key, fallback));
    }

    public int integer(String key) {
        return integer(key, 0);
    }

    public String string(String key, String fallback) {
        Object value = values.get(key.toLowerCase(Locale.ROOT));
        return value == null ? fallback : String.valueOf(value);
    }

    public boolean bool(String key, boolean fallback) {
        Object value = values.get(key.toLowerCase(Locale.ROOT));
        if (value == null) {
            return fallback;
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    public boolean bool(String key) {
        return bool(key, false);
    }

    public List<String> list(String key) {
        Object value = values.get(key.toLowerCase(Locale.ROOT));
        if (value == null) {
            return List.of();
        }
        if (value instanceof List<?> list) {
            List<String> result = new ArrayList<>(list.size());
            for (Object element : list) {
                result.add(String.valueOf(element));
            }
            return result;
        }
        String raw = String.valueOf(value);
        if (raw.isBlank()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                result.add(part.trim());
            }
        }
        return result;
    }

    public boolean has(String key) {
        return values.containsKey(key.toLowerCase(Locale.ROOT));
    }
}
