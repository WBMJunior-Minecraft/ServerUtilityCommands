package net.wbmjunior.serverutilitycommands.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.network.chat.MutableComponent;
import net.wbmjunior.serverutilitycommands.ServerUtilityCommands;
import net.wbmjunior.serverutilitycommands.player.DisplayNames;

/** NeoForge entry point. It only forwards loader events to the shared code. */
@Mod(ServerUtilityCommands.MOD_ID)
public final class ServerUtilityCommandsNeoForge {
    public ServerUtilityCommandsNeoForge(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                ServerUtilityCommands.registerCommands(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) ->
                ServerUtilityCommands.onServerStarted(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) ->
                ServerUtilityCommands.onServerStopped(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) ->
                ServerUtilityCommands.onServerTick(event.getServer()));
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) ServerUtilityCommands.onPlayerDeath(player);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) ServerUtilityCommands.onPlayerJoin(player);
        });
        // NeoForge works out chat names through this event and caches them, so nicknames go through it too.
        NeoForge.EVENT_BUS.addListener((PlayerEvent.NameFormat event) -> {
            MutableComponent nick = DisplayNames.nick(event.getEntity());
            if (nick != null) event.setDisplayname(nick);
        });
        DisplayNames.beforeRefresh = ServerPlayer::refreshDisplayName;
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) ServerUtilityCommands.onPlayerLeave(player);
        });
    }
}
