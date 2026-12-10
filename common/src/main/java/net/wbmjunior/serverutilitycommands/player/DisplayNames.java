package net.wbmjunior.serverutilitycommands.player;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.moderation.Vanish;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;

/** Nicknames and the [AFK] tag, in chat and in the tab list. */
public final class DisplayNames {
    public static final int MAX_NICK_LENGTH = 24;

    /**
     * Set by loaders that cache display names. NeoForge keeps the chat name until told to work it out
     * again, so its entry point clears that cache here.
     */
    public static Consumer<ServerPlayer> beforeRefresh = player -> {};

    private DisplayNames() {}

    /** The nickname as styled text, or null when the player has none. */
    public static MutableComponent nick(Player player) {
        if (!(player instanceof ServerPlayer)) return null;
        String nick = PlayerDataStore.get(player.getUUID()).nick();
        return nick == null || nick.isBlank() ? null : Colors.parse(nick);
    }

    /** What the tab list shows, or null to let the game show the plain name. */
    public static Component tabName(ServerPlayer player) {
        boolean afk = Afk.isAfk(player);
        if (!afk && nick(player) == null) return null;
        MutableComponent name = Component.empty();
        if (afk) name.append(Component.literal("[AFK] ").withStyle(ChatFormatting.GRAY));
        return name.append(player.getDisplayName());
    }

    /** Sends the player's new tab list name to everyone who can see them. */
    public static void refresh(ServerPlayer player) {
        beforeRefresh.accept(player);
        ClientboundPlayerInfoUpdatePacket packet = new ClientboundPlayerInfoUpdatePacket(
                EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME), List.of(player));
        for (ServerPlayer viewer : player.level().getServer().getPlayerList().getPlayers()) {
            if (!Vanish.isHiddenFrom(player, viewer)) viewer.connection.send(packet);
        }
    }
}
