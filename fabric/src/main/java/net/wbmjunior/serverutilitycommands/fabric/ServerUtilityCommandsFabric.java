package net.wbmjunior.serverutilitycommands.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.ServerUtilityCommands;

/** Fabric entry point. It only forwards loader events to the shared code. */
public final class ServerUtilityCommandsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ServerUtilityCommands.registerCommands(dispatcher));
        ServerLifecycleEvents.SERVER_STARTED.register(ServerUtilityCommands::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPED.register(ServerUtilityCommands::onServerStopped);
        ServerTickEvents.END_SERVER_TICK.register(ServerUtilityCommands::onServerTick);
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer player) ServerUtilityCommands.onPlayerDeath(player);
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ServerUtilityCommands.onPlayerJoin(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                ServerUtilityCommands.onPlayerLeave(handler.player));
    }
}
