package net.wbmjunior.serverutilitycommands.gui.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.wbmjunior.serverutilitycommands.gui.Gui;
import net.wbmjunior.serverutilitycommands.gui.Icon;

/**
 * Actions for a whole list of players at once, for an event or a class. Every button runs the same
 * command an operator could type, so permissions and messages are the same either way.
 */
public final class GroupPanel extends Gui {
    public static final int INFO = 4,
            BRING = 10, SPAWN = 11, FREEZE = 12, UNFREEZE = 13, HEAL = 14, FEED = 15, MUTE = 16,
            SURVIVAL = 19, CREATIVE = 20, ADVENTURE = 21, SPECTATOR = 22, PVP_OFF = 24, PVP_ON = 25,
            COUNTDOWN = 28, ANNOUNCE = 29, NOTIFY = 30, EACH = 31, FLY = 33, UNMUTE = 34,
            BACK = 45, MEMBERS = 49;

    private final String targets;

    /** @param targets a player list as typed in a command, like #red or #all */
    public GroupPanel(ServerPlayer viewer, String targets) {
        super(viewer, 6);
        this.targets = targets;
    }

    @Override
    protected Component title() {
        return Component.literal("Group " + targets);
    }

    private void button(int slot, Icon icon, String command) {
        set(slot, icon, c -> {
            Screens.run(viewer, command);
            redraw();
        });
    }

    @Override
    protected void draw() {
        String t = targets;
        set(INFO, Icon.of(Items.NAME_TAG, Component.literal(t).withStyle(ChatFormatting.GOLD))
                .line("Every button acts on the whole group.")
                .line("Players who are offline are left out."));
        button(BRING, Icon.of(Items.ENDER_PEARL, "Bring them here").line("Teleports the group to you"), "bring " + t);
        button(SPAWN, Icon.of(Items.COMPASS, "Send them to spawn"), "send " + t + " spawn");
        button(FREEZE, Icon.of(Items.ICE, "Freeze").line("They can't move until unfrozen"), "freeze " + t);
        button(UNFREEZE, Icon.of(Items.WATER_BUCKET, "Unfreeze"), "unfreeze " + t);
        button(HEAL, Icon.of(Items.GOLDEN_APPLE, "Heal"), "heal " + t);
        button(FEED, Icon.of(Items.BREAD, "Feed"), "feed " + t);
        set(MUTE, Icon.of(Items.BOOK, "Mute").line("Left click: 10 minutes").line("Right click: 1 hour"),
                c -> {
                    Screens.run(viewer, "mute " + t + (c.right() ? " 1h" : " 10m"));
                    redraw();
                });
        button(UNMUTE, Icon.of(Items.WRITABLE_BOOK, "Unmute"), "unmute " + t);

        button(SURVIVAL, Icon.of(Items.IRON_SWORD, "Survival"), "gm survival " + t);
        button(CREATIVE, Icon.of(Items.GRASS_BLOCK, "Creative"), "gm creative " + t);
        button(ADVENTURE, Icon.of(Items.MAP, "Adventure").line("They can't break or place blocks"), "gm adventure " + t);
        button(SPECTATOR, Icon.of(Items.ENDER_EYE, "Spectator"), "gm spectator " + t);
        button(PVP_OFF, Icon.of(Items.SHIELD, "PvP off").line("They can't hurt other players,").line("and others can't hurt them"),
                "pvp off " + t);
        button(PVP_ON, Icon.of(Items.DIAMOND_SWORD, "PvP on"), "pvp on " + t);

        set(COUNTDOWN, Icon.of(Items.CLOCK, "Countdown").line("Big numbers on their screens, then Go!")
                .line("Left click: 10 seconds").line("Right click: 3 seconds").line("Shift-click: stop it"),
                c -> {
                    Screens.run(viewer, c.shift() ? "countdown stop" : "countdown " + (c.right() ? 3 : 10) + " " + t);
                    redraw();
                });
        set(ANNOUNCE, Icon.of(Items.BELL, "Announce").line("A title on their screens").line("Title | subtitle splits it").blank()
                .hint("Click to write it in chat"), c -> Screens.suggest(viewer, "write the announcement", "/announce " + t + " "));
        set(NOTIFY, Icon.of(Items.PAPER, "Message them").line("A chat line only they see").blank()
                .hint("Click to write it in chat"), c -> Screens.suggest(viewer, "write the message", "/notify " + t + " "));
        set(EACH, Icon.of(Items.COMMAND_BLOCK, "Run a command for each").line("{player} becomes each name").blank()
                .hint("Click to write it in chat"), c -> Screens.suggest(viewer, "write the command", "/each " + t + " "));
        set(FLY, Icon.of(Items.FEATHER, "Flight").line("Left click: on").line("Right click: off"),
                c -> {
                    Screens.run(viewer, "fly " + t + (c.right() ? " off" : " on"));
                    redraw();
                });

        set(BACK, Screens.back(), c -> show(new GroupListGui(viewer)));
        if (t.startsWith("#") && !t.equals("#all") && !t.equals("#nonops")) {
            set(MEMBERS, Icon.of(Items.PLAYER_HEAD, "Members").line("Lists them in chat, with buttons").blank()
                    .hint("Click to see"), c -> {
                viewer.closeContainer();
                Screens.run(viewer, "group show " + t.substring(1));
            });
        }
    }
}
