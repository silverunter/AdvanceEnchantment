package com.silverenchant.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.ArrayList;
import java.util.List;

/**
 * 文本解析工具。
 * <p>同时支持 MiniMessage 标签（{@code <red>}）和传统颜色符号（{@code &c} / {@code &#RRGGBB} / {@code &x&r&r...}），
 * 方便老服务器直接沿用原有配置。</p>
 */
public final class Text {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private Text() {
    }

    public static Component parse(String raw) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        return MINI_MESSAGE.deserialize(legacyToMiniMessage(raw));
    }

    public static List<Component> parse(List<String> lines) {
        List<Component> result = new ArrayList<>(lines == null ? 0 : lines.size());
        if (lines == null) {
            return result;
        }
        for (String line : lines) {
            result.add(parse(line));
        }
        return result;
    }

    public static String plain(Component component) {
        return component == null ? "" : PLAIN.serialize(component).trim();
    }

    public static String plain(String raw) {
        return plain(parse(raw));
    }

    /**
     * 将 {@code &} 颜色代码翻译成 MiniMessage 标签。已经是 MiniMessage 的内容原样保留。
     */
    public static String legacyToMiniMessage(String input) {
        if (input == null || input.indexOf('&') < 0) {
            return input;
        }

        StringBuilder out = new StringBuilder(input.length() + 24);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c != '&' || i + 1 >= input.length()) {
                out.append(c);
                continue;
            }

            char next = Character.toLowerCase(input.charAt(i + 1));

            if (next == '#') {
                if (i + 7 < input.length()) {
                    String hex = input.substring(i + 2, i + 8);
                    if (isHex(hex)) {
                        out.append("<#").append(hex).append('>');
                        i += 7;
                        continue;
                    }
                }
            }

            if (next == 'x') {
                String hex = readSpigotHex(input, i);
                if (hex != null) {
                    out.append("<#").append(hex).append('>');
                    i += 13;
                    continue;
                }
            }

            String tag = switch (next) {
                case '0' -> "black";
                case '1' -> "dark_blue";
                case '2' -> "dark_green";
                case '3' -> "dark_aqua";
                case '4' -> "dark_red";
                case '5' -> "dark_purple";
                case '6' -> "gold";
                case '7' -> "gray";
                case '8' -> "dark_gray";
                case '9' -> "blue";
                case 'a' -> "green";
                case 'b' -> "aqua";
                case 'c' -> "red";
                case 'd' -> "light_purple";
                case 'e' -> "yellow";
                case 'f' -> "white";
                case 'k' -> "obfuscated";
                case 'l' -> "bold";
                case 'm' -> "strikethrough";
                case 'n' -> "underlined";
                case 'o' -> "italic";
                case 'r' -> "reset";
                default -> null;
            };

            if (tag == null) {
                out.append(c);
                continue;
            }
            out.append('<').append(tag).append('>');
            i++;
        }
        return out.toString();
    }

    private static String readSpigotHex(String input, int start) {
        if (start + 13 >= input.length()) {
            return null;
        }
        StringBuilder hex = new StringBuilder(6);
        for (int k = 0; k < 6; k++) {
            int pos = start + 2 + k * 2;
            if (input.charAt(pos) != '&') {
                return null;
            }
            char digit = input.charAt(pos + 1);
            if (Character.digit(digit, 16) < 0) {
                return null;
            }
            hex.append(digit);
        }
        return hex.toString();
    }

    private static boolean isHex(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.digit(value.charAt(i), 16) < 0) {
                return false;
            }
        }
        return true;
    }
}
