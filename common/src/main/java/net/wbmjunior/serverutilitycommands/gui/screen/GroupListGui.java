package net.wbmjunior.serverutilitycommands.gui.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.wbmjunior.serverutilitycommands.data.Group;
import net.wbmjunior.serverutilitycommands.group.Groups;
import net.wbmjunior.serverutilitycommands.gui.Gui;
import net.wbmjunior.serverutilitycommands.gui.Icon;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Everyone, the non-operators and each saved group. Clicking one opens its group panel. */
public final class GroupListGui extends Gui {
    public static final int ALL = 0, NONOPS = 1, FIRST_GROUP = 9, BACK = 45, NEW_GROUP = 49, SPLIT = 50;
    private static final List<Item> WOOL = List.of(Items.RED_WOOL, Items.BLUE_WOOL, Items.LIME_WOOL, Items.YELLOW_WOOL,
            Items.ORANGE_WOOL, Items.PURPLE_WOOL, Items.CYAN_WOOL, Items.PINK_WOOL, Items.WHITE_WOOL, Items.LIGHT_BLUE_WOOL,
            Items.MAGENTA_WOOL, Items.GREEN_WOOL, Items.BROWN_WOOL, Items.GRAY_WOOL, Items.LIGHT_GRAY_WOOL, Items.BLACK_WOOL);

    private static final List<String> COLOURS = List.of("red", "blue", "lime", "yellow", "orange", "purple", "cyan", "pink",
            "white", "light_blue", "magenta", "green", "brown", "gray", "light_gray", "black");

    public GroupListGui(ServerPlayer viewer) {
        super(viewer, 6);
    }

    @Override
    protected Component title() {
        return Component.literal("Player groups");
    }

    /** A wool colour that matches a group's name when it names one, like red or blue. */
    static Item wool(String name, int index) {
        // Longest names first, so light_blue isn't matched as blue.
        for (int i = COLOURS.size() - 1; i >= 0; i--) {
            if (name.startsWith(COLOURS.get(i)) && !(COLOURS.get(i).equals("blue") && name.startsWith("light"))) return WOOL.get(i);
        }
        return WOOL.get(index % WOOL.size());
    }

    @Override
    protected void draw() {
        int online = viewer.level().getServer().getPlayerCount();
        set(ALL, Icon.of(Items.NETHER_STAR, Component.literal("#all").withStyle(ChatFormatting.GOLD))
                .line("Everyone online (" + online + ")").blank().hint("Click for group actions"),
                c -> show(new GroupPanel(viewer, "#all")));
        set(NONOPS, Icon.of(Items.PLAYER_HEAD, Component.literal("#nonops").withStyle(ChatFormatting.GOLD))
                .line("Everyone online who isn't an operator").blank().hint("Click for group actions"),
                c -> show(new GroupPanel(viewer, "#nonops")));

        int slot = FIRST_GROUP;
        int index = 0;
        for (Map.Entry<String, Group> e : Groups.all().entrySet()) {
            if (slot >= BACK) break;
            String name = e.getKey();
            Map<String, String> members = e.getValue().members();
            int here = 0;
            for (String id : members.keySet()) {
                if (viewer.level().getServer().getPlayerList().getPlayer(UUID.fromString(id)) != null) here++;
            }
            Icon icon = Icon.of(wool(name, index++), Component.literal("#" + name).withStyle(ChatFormatting.AQUA))
                    .line("%d member%s, %d online".formatted(members.size(), members.size() == 1 ? "" : "s", here));
            int listed = 0;
            for (String member : members.values()) {
                if (listed++ == 8) {
                    icon.line("and " + (members.size() - 8) + " more");
                    break;
                }
                icon.line(" " + member, ChatFormatting.WHITE);
            }
            set(slot++, icon.count(Math.max(1, Math.min(64, members.size()))).blank().hint("Click for group actions"),
                    c -> show(new GroupPanel(viewer, "#" + name)));
        }
        if (Groups.all().isEmpty()) {
            set(22, Icon.of(Items.PAPER, "No saved groups yet")
                    .line("/group add <name> <players> makes one")
                    .line("Or split everyone into teams below"));
        }

        set(BACK, Screens.back(), c -> show(new AdminHome(viewer)));
        set(NEW_GROUP, Icon.of(Items.WRITABLE_BOOK, "New group").line("Type its name and players in chat").blank()
                .hint("Click to start"), c -> Screens.suggest(viewer, "make a group", "/group add "));
        set(SPLIT, Icon.of(Items.SHEARS, "Split into teams")
                .line("Shuffles everyone who isn't an operator").line("into #team1 and #team2").blank()
                .hint("Left click: 2 teams. Right click: 4 teams"),
                c -> {
                    Screens.run(viewer, "group split #nonops " + (c.right() ? 4 : 2));
                    redraw();
                });
    }
}
