package net.wbmjunior.serverutilitycommands.group;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

/** One summary line for an action on a list of players, instead of a line per player. */
public final class Report {
    private static final int SHOWN = 6;

    private Report() {}

    /** "Alice", "Alice and Bob", "Alice, Bob and Carol", or "Alice, Bob, ... and 7 others". */
    public static String names(List<String> names) {
        if (names.isEmpty()) return "nobody";
        if (names.size() == 1) return names.getFirst();
        if (names.size() <= SHOWN) {
            return String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.getLast();
        }
        int others = names.size() - SHOWN + 1;
        return String.join(", ", names.subList(0, SHOWN - 1)) + " and " + others + " others";
    }

    /** " (2 offline, left out)" when a group had offline members, or "". */
    public static String offline(Targets.Picked picked) {
        return picked.offline() == 0 ? "" : " (%d offline, left out)".formatted(picked.offline());
    }

    /** Sends "{verb} {names}{after}{offline note}" and tells other operators, as the game does. */
    public static void done(CommandSourceStack source, String verb, List<String> names, String after, Targets.Picked picked) {
        String line = verb + " " + names(names) + after + (picked == null ? "" : offline(picked));
        // Not formatted: the line can hold text the operator typed, % signs included.
        source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GREEN), true);
    }
}
