package net.wbmjunior.serverutilitycommands.player;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/** Turns text with &-codes, like "&6Gold&r", into styled text. "&&" is a literal &. */
public final class Colors {
    private Colors() {}

    public static MutableComponent parse(String text) {
        MutableComponent out = Component.empty();
        Style style = Style.EMPTY;
        StringBuilder run = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '&' && i + 1 < text.length()) {
                char code = text.charAt(i + 1);
                if (code == '&') {
                    run.append('&');
                    i++;
                    continue;
                }
                ChatFormatting format = ChatFormatting.getByCode(Character.toLowerCase(code));
                if (format != null) {
                    if (!run.isEmpty()) {
                        out.append(Component.literal(run.toString()).withStyle(style));
                        run.setLength(0);
                    }
                    style = format == ChatFormatting.RESET ? Style.EMPTY
                            : format.isColor() ? Style.EMPTY.withColor(format) : style.applyFormat(format);
                    i++;
                    continue;
                }
            }
            run.append(c);
        }
        if (!run.isEmpty()) out.append(Component.literal(run.toString()).withStyle(style));
        return out;
    }

    /** The text without its &-codes, to count how long a nickname looks. */
    public static String strip(String text) {
        return parse(text).getString();
    }
}
