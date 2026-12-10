package net.wbmjunior.serverutilitycommands.moderation;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.mixin.ChunkMapAccessor;
import net.wbmjunior.serverutilitycommands.mixin.TrackedEntityInvoker;
import net.wbmjunior.serverutilitycommands.util.Perms;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Vanished players are hidden from players who aren't operators: their body, their tab list entry,
 * and their leave message. Operators still see them. Vanish ends when the player logs out.
 */
public final class Vanish {
    private static final Set<UUID> VANISHED = new HashSet<>();

    private Vanish() {}

    public static boolean isVanished(ServerPlayer player) {
        return VANISHED.contains(player.getUUID());
    }

    /** True when viewer shouldn't see target. */
    public static boolean isHiddenFrom(ServerPlayer target, ServerPlayer viewer) {
        return target != viewer && isVanished(target) && !Perms.isOp(viewer);
    }

    public static void setVanished(ServerPlayer player, boolean vanish) {
        if (vanish == isVanished(player)) return;
        List<ServerPlayer> others = player.level().getServer().getPlayerList().getPlayers().stream()
                .filter(viewer -> viewer != player && !Perms.isOp(viewer))
                .toList();
        Component fakeMessage = Component.translatable(vanish ? "multiplayer.player.left" : "multiplayer.player.joined",
                player.getDisplayName()).withStyle(ChatFormatting.YELLOW);

        if (vanish) {
            VANISHED.add(player.getUUID());
            refreshTracking(player); // removes the body first
            for (ServerPlayer viewer : others) {
                viewer.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(player.getUUID())));
                viewer.sendSystemMessage(fakeMessage);
            }
        } else {
            VANISHED.remove(player.getUUID());
            for (ServerPlayer viewer : others) {
                // The tab list entry has to arrive before the body, or clients can't show the player.
                viewer.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(player)));
                viewer.sendSystemMessage(fakeMessage);
            }
            refreshTracking(player);
        }
    }

    /** Hides vanished players from the tab list of someone who just joined. */
    public static void onJoin(ServerPlayer joined) {
        if (VANISHED.isEmpty() || Perms.isOp(joined)) return;
        List<UUID> hidden = joined.level().getServer().getPlayerList().getPlayers().stream()
                .filter(Vanish::isVanished)
                .map(ServerPlayer::getUUID)
                .toList();
        if (!hidden.isEmpty()) joined.connection.send(new ClientboundPlayerInfoRemovePacket(hidden));
    }

    public static void forget(ServerPlayer player) {
        VANISHED.remove(player.getUUID());
    }

    public static void clear() {
        VANISHED.clear();
    }

    /** Makes the server re-check, for everyone nearby, whether they should see this player. */
    private static void refreshTracking(ServerPlayer player) {
        Object tracked = ((ChunkMapAccessor) player.level().getChunkSource().chunkMap)
                .serverutilitycommands$getEntityMap().get(player.getId());
        if (!(tracked instanceof TrackedEntityInvoker invoker)) return;
        for (ServerPlayer viewer : player.level().players()) {
            if (viewer != player) invoker.serverutilitycommands$updatePlayer(viewer);
        }
    }
}
