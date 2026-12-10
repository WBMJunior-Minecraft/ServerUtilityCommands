package net.wbmjunior.serverutilitycommands.player;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.moderation.Vanish;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AFK status. Players can set it with /afk, and anyone idle for {@link #AUTO_AFK_MILLIS} is marked AFK
 * by themselves. Moving, chatting or using items clears it. AFK players show [AFK] in the tab list.
 */
public final class Afk {
    public static final long AUTO_AFK_MILLIS = 5 * 60_000L;
    /** Player -> the last action time the game had recorded when they went AFK. */
    private static final Map<UUID, Long> AFK = new HashMap<>();

    private Afk() {}

    public static boolean isAfk(ServerPlayer player) {
        return AFK.containsKey(player.getUUID());
    }

    public static void setAfk(ServerPlayer player, boolean afk) {
        if (afk == isAfk(player)) return;
        if (afk) {
            AFK.put(player.getUUID(), player.getLastActionTime());
        } else {
            AFK.remove(player.getUUID());
        }
        announce(player, afk);
        DisplayNames.refresh(player);
    }

    public static void forget(ServerPlayer player) {
        AFK.remove(player.getUUID());
    }

    public static void clear() {
        AFK.clear();
    }

    /** Runs once a second. */
    public static void tick(MinecraftServer server) {
        // The game records action times on this clock.
        long now = System.nanoTime() / 1_000_000L;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Long since = AFK.get(player.getUUID());
            if (since != null) {
                if (player.getLastActionTime() != since) setAfk(player, false);
            } else if (now - player.getLastActionTime() >= AUTO_AFK_MILLIS) {
                setAfk(player, true);
            }
        }
    }

    private static void announce(ServerPlayer player, boolean afk) {
        if (Vanish.isVanished(player)) return;
        Component message = Component.empty().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
                .append(player.getDisplayName())
                .append(afk ? " is now AFK" : " is no longer AFK");
        player.level().getServer().getPlayerList().broadcastSystemMessage(message, false);
    }
}
