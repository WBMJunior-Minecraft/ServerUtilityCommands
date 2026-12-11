package net.wbmjunior.serverutilitycommands.util;

import java.util.Locale;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads and writes durations like 30s, 10m, 2h, 1d, 1w or 1h30m. */
public final class Durations {
    private static final Pattern PART = Pattern.compile("(\\d+)([smhdw])");

    private Durations() {}

    /** True for words that mean "no end", like perm or forever. */
    public static boolean isPermanent(String text) {
        String t = text.toLowerCase(Locale.ROOT);
        return t.equals("perm") || t.equals("permanent") || t.equals("forever");
    }

    /** The duration in milliseconds, or empty if the text isn't a duration. */
    public static OptionalLong parseMillis(String text) {
        String t = text.toLowerCase(Locale.ROOT);
        if (t.isEmpty()) return OptionalLong.empty();
        Matcher m = PART.matcher(t);
        long total = 0;
        int end = 0;
        while (m.find()) {
            if (m.start() != end) return OptionalLong.empty();
            end = m.end();
            long amount;
            try {
                amount = Long.parseLong(m.group(1));
            } catch (NumberFormatException e) {
                return OptionalLong.empty();
            }
            long unit = switch (m.group(2)) {
                case "s" -> 1_000L;
                case "m" -> 60_000L;
                case "h" -> 3_600_000L;
                case "d" -> 86_400_000L;
                default -> 604_800_000L;
            };
            if (amount > Long.MAX_VALUE / unit / 2) return OptionalLong.empty();
            total += amount * unit;
        }
        return end == t.length() && total > 0 ? OptionalLong.of(total) : OptionalLong.empty();
    }

    /** A short readable form, like "1h 30m" or "45s". */
    public static String format(long millis) {
        long seconds = Math.max(1, (millis + 999) / 1000);
        long d = seconds / 86_400, h = seconds % 86_400 / 3_600, m = seconds % 3_600 / 60, s = seconds % 60;
        StringBuilder out = new StringBuilder();
        if (d > 0) out.append(d).append("d ");
        if (h > 0) out.append(h).append("h ");
        if (m > 0 && d == 0) out.append(m).append("m ");
        if (s > 0 && d == 0 && h == 0) out.append(s).append("s ");
        return out.toString().trim();
    }

    /** How long ago a time was, like "3h 5m ago", or "just now". */
    public static String ago(long thenMillis) {
        long diff = System.currentTimeMillis() - thenMillis;
        return diff < 5_000 ? "just now" : format(diff) + " ago";
    }
}
