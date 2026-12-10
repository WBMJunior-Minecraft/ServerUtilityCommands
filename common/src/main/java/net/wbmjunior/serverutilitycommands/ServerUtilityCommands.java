package net.wbmjunior.serverutilitycommands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.command.BackCommand;
import net.wbmjunior.serverutilitycommands.command.HomeCommands;
import net.wbmjunior.serverutilitycommands.command.InventoryCommands;
import net.wbmjunior.serverutilitycommands.command.ModerationCommands;
import net.wbmjunior.serverutilitycommands.command.SpawnCommands;
import net.wbmjunior.serverutilitycommands.command.TpaCommands;
import net.wbmjunior.serverutilitycommands.command.WarpCommands;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.data.ServerDataStore;
import net.wbmjunior.serverutilitycommands.moderation.Vanish;
import net.wbmjunior.serverutilitycommands.data.StoredLocation;
import net.wbmjunior.serverutilitycommands.teleport.TpaRequests;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loader-independent entry points. The Fabric and NeoForge modules only forward
 * their events here, so every command lives in common code.
 */
public final class ServerUtilityCommands {
    public static final String MOD_ID = "serverutilitycommands";
    public static final Logger LOG = LoggerFactory.getLogger("Server Utility Commands");

    private ServerUtilityCommands() {}

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        HomeCommands.register(dispatcher);
        TpaCommands.register(dispatcher);
        BackCommand.register(dispatcher);
        SpawnCommands.register(dispatcher);
        WarpCommands.register(dispatcher);
        InventoryCommands.register(dispatcher);
        ModerationCommands.register(dispatcher);
    }

    public static void onServerStarted(MinecraftServer server) {
        PlayerDataStore.open(server);
        ServerDataStore.open(server);
        if (SelfTest.enabled()) SelfTest.run(server);
    }

    public static void onServerStopped(MinecraftServer server) {
        TpaRequests.clear();
        Vanish.clear();
        PlayerDataStore.close();
        ServerDataStore.close();
    }

    /** Hides vanished players from someone who just joined. */
    public static void onPlayerJoin(ServerPlayer player) {
        Vanish.onJoin(player);
    }

    public static void onServerTick(MinecraftServer server) {
        TpaRequests.tick(server);
    }

    /** Lets /back return a player to where they died. */
    public static void onPlayerDeath(ServerPlayer player) {
        PlayerDataStore.get(player.getUUID()).setBack(StoredLocation.of(player));
        PlayerDataStore.save(player.getUUID());
    }
}
