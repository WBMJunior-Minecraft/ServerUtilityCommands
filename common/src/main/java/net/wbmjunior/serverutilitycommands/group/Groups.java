package net.wbmjunior.serverutilitycommands.group;

import net.wbmjunior.serverutilitycommands.data.Group;
import net.wbmjunior.serverutilitycommands.data.ServerDataStore;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** The saved player groups, and the names that can't be used for one. */
public final class Groups {
    private static final Pattern NAME = Pattern.compile("[a-z0-9_-]{1,32}");
    /** Built-in names that stand for players picked by a rule instead of a saved list. */
    public static final Set<String> BUILT_IN = Set.of("all", "ops", "nonops", "near", "team", "world", "random");
    /** Shown in /group help and tab completion: name and what it picks. */
    public static final List<String[]> BUILT_IN_HELP = List.of(
            new String[] {"#all", "everyone online"},
            new String[] {"#ops", "operators online"},
            new String[] {"#nonops", "everyone online who isn't an operator"},
            new String[] {"#near:20", "players within 20 blocks of you"},
            new String[] {"#world:the_nether", "players in a world, like overworld, the_nether or the_end"},
            new String[] {"#team:red", "players on a scoreboard team"},
            new String[] {"#random:3", "3 random players, picked from the rest of the list"});

    private Groups() {}

    public static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    /** Why a name can't be a group's name, or null if it can. */
    public static String problemWith(String name) {
        String n = normalize(name);
        if (!NAME.matcher(n).matches()) return "Group names use letters, numbers, _ and -, up to 32 characters";
        if (BUILT_IN.contains(n)) return "#" + n + " is built in, so pick another name";
        return null;
    }

    public static Group get(String name) {
        return ServerDataStore.get().groups().get(normalize(name));
    }

    public static Map<String, Group> all() {
        return ServerDataStore.get().groups();
    }

    public static void save() {
        ServerDataStore.save();
    }
}
