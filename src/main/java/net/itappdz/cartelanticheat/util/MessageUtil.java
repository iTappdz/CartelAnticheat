package net.itappdz.cartelanticheat.util;

import org.bukkit.ChatColor;

public class MessageUtil {

    public static String color(String input) {
        if (input == null) return "";
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    public static String[] colorLines(String multiline) {
        String[] lines = multiline.split("\n");
        for (int i = 0; i < lines.length; i++) {
            lines[i] = color(lines[i]);
        }
        return lines;
    }

    public static String replacePlaceholders(String input, String... pairs) {
        String result = input;
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            result = result.replace(pairs[i], pairs[i + 1]);
        }
        return result;
    }

    public static String stripColor(String input) {
        return ChatColor.stripColor(color(input));
    }
}
