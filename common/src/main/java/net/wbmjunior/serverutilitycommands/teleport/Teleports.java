package net.wbmjunior.serverutilitycommands.teleport;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.data.StoredLocation;

import java.util.Set;

public final class Teleports {
    private Teleports() {}

    /** Teleports the player and remembers where they were, for /back. */
    public static boolean teleport(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw, float pitch) {
        StoredLocation from = StoredLocation.of(player);
        boolean moved = player.teleportTo(level, x, y, z, Set.of(), yaw, pitch, false);
        if (moved) {
            PlayerDataStore.get(player.getUUID()).setBack(from);
            PlayerDataStore.save(player.getUUID());
        }
        return moved;
    }

    public static boolean teleport(ServerPlayer player, ServerPlayer destination) {
        return teleport(player, destination.level(), destination.getX(), destination.getY(), destination.getZ(),
                destination.getYRot(), destination.getXRot());
    }
}
