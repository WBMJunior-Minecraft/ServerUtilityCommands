package net.wbmjunior.serverutilitycommands.moderation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;

/**
 * Per-player PvP, set with /pvp. A player with PvP off can't hurt other players and can't be hurt by
 * them, arrows included. Saved with the player, so it lasts through log-outs.
 */
public final class Pvp {
    private Pvp() {}

    public static boolean isOff(Player player) {
        return player instanceof ServerPlayer && PlayerDataStore.get(player.getUUID()).pvpOff();
    }

    public static void set(ServerPlayer player, boolean on) {
        PlayerDataStore.get(player.getUUID()).setPvpOff(!on);
        PlayerDataStore.save(player.getUUID());
    }

    /** False when either player has PvP off. */
    public static boolean allowed(Player victim, Player attacker) {
        return !isOff(victim) && !isOff(attacker);
    }
}
