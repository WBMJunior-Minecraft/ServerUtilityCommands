package net.wbmjunior.serverutilitycommands.gui.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.wbmjunior.serverutilitycommands.gui.Gui;
import net.wbmjunior.serverutilitycommands.gui.Icon;
import net.wbmjunior.serverutilitycommands.moderation.PlayerActions;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Everyone online, as heads. Clicking one opens their player panel. */
public final class PlayerListGui extends Gui {
    public static final int PER_PAGE = 45, BACK = 45, PREVIOUS = 48, NEXT = 50;
    private final int page;

    public PlayerListGui(ServerPlayer viewer, int page) {
        super(viewer, 6);
        this.page = page;
    }

    @Override
    protected Component title() {
        return Component.literal("Players online");
    }

    @Override
    protected void draw() {
        List<ServerPlayer> players = new ArrayList<>(viewer.level().getServer().getPlayerList().getPlayers());
        players.sort(Comparator.comparing(p -> p.getName().getString().toLowerCase(java.util.Locale.ROOT)));
        int pages = Math.max(1, (players.size() + PER_PAGE - 1) / PER_PAGE);
        int shown = Math.min(page, pages - 1);
        for (int i = 0; i < PER_PAGE; i++) {
            int index = shown * PER_PAGE + i;
            if (index >= players.size()) break;
            ServerPlayer player = players.get(index);
            Icon head = Icon.head(player, Component.literal(player.getName().getString()).withStyle(ChatFormatting.WHITE))
                    .line("Health %.0f, ping %d ms".formatted(player.getHealth(), player.connection.latency()));
            String flags = PlayerActions.flags(player);
            if (!flags.isEmpty()) head.line(flags, ChatFormatting.RED);
            set(i, head.blank().hint("Click to manage"), c -> show(new PlayerPanel(viewer, player.getUUID())));
        }
        for (int slot = 45; slot < 54; slot++) set(slot, Screens.filler());
        set(BACK, Screens.back(), c -> show(new AdminHome(viewer)));
        if (shown > 0) set(PREVIOUS, Icon.of(Items.PAPER, "Previous page"), c -> show(new PlayerListGui(viewer, shown - 1)));
        if (shown < pages - 1) set(NEXT, Icon.of(Items.PAPER, "Next page"), c -> show(new PlayerListGui(viewer, shown + 1)));
        set(49, Icon.of(Items.NAME_TAG, "Page %d of %d".formatted(shown + 1, pages)).line(players.size() + " online"));
    }
}
