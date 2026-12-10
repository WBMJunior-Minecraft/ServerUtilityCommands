package net.wbmjunior.serverutilitycommands.gui.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.wbmjunior.serverutilitycommands.data.Mute;
import net.wbmjunior.serverutilitycommands.data.ServerDataStore;
import net.wbmjunior.serverutilitycommands.gui.Gui;
import net.wbmjunior.serverutilitycommands.gui.Icon;
import net.wbmjunior.serverutilitycommands.moderation.Mutes;
import net.wbmjunior.serverutilitycommands.moderation.PlayerActions;

import java.util.List;
import java.util.UUID;

/** Every muted player, online or not. Clicking one unmutes them. */
public final class MuteListGui extends Gui {
    public static final int BACK = 45;

    public MuteListGui(ServerPlayer viewer) {
        super(viewer, 6);
    }

    @Override
    protected Component title() {
        return Component.literal("Muted players");
    }

    @Override
    protected void draw() {
        List<String> ids = List.copyOf(ServerDataStore.get().mutes().keySet());
        int slot = 0;
        for (String key : ids) {
            if (slot >= 45) break;
            UUID id = UUID.fromString(key);
            Mute mute = Mutes.get(id);
            if (mute == null) continue;
            ServerPlayer online = viewer.level().getServer().getPlayerList().getPlayer(id);
            Component name = Component.literal(mute.name()).withStyle(ChatFormatting.WHITE);
            Icon icon = online != null ? Icon.head(online, name) : Icon.of(Items.SKELETON_SKULL, name);
            icon.line(PlayerActions.muteStatus(id)).line("Muted by " + mute.by());
            if (online == null) icon.line("Offline");
            set(slot++, icon.blank().hint("Click to unmute"),
                    c -> PlayerActions.unmute(viewer.createCommandSourceStack(), id, mute.name(), online));
        }
        if (slot == 0) set(22, Icon.of(Items.LIME_DYE, "Nobody is muted"));
        for (int s = 45; s < 54; s++) set(s, Screens.filler());
        set(BACK, Screens.back(), c -> show(new AdminHome(viewer)));
    }
}
