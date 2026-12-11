package net.wbmjunior.serverutilitycommands;

import net.minecraft.server.MinecraftServer;
import net.wbmjunior.serverutilitycommands.mixin.ChunkMapAccessor;
import net.wbmjunior.serverutilitycommands.mixin.TrackedEntityInvoker;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Used only by the build server: when SUC_SELFTEST is set, the server loads every class the mod
 * hooks into, checks each hook landed, logs the result and shuts down. Normal servers never run it.
 */
final class SelfTest {
    private SelfTest() {}

    static boolean enabled() {
        return System.getenv("SUC_SELFTEST") != null;
    }

    static void run(MinecraftServer server) {
        List<String> failures = new ArrayList<>();
        try {
            if (!(server.overworld().getChunkSource().chunkMap instanceof ChunkMapAccessor)) failures.add("ChunkMapAccessor");
            Class<?> tracked = Class.forName("net.minecraft.server.level.ChunkMap$TrackedEntity");
            if (!TrackedEntityInvoker.class.isAssignableFrom(tracked)) failures.add("TrackedEntityInvoker");
            check(failures, "net.minecraft.server.level.ServerPlayer", "hideVanished");
            check(failures, "net.minecraft.server.level.ServerPlayer", "tabName");
            check(failures, "net.minecraft.world.entity.player.Player", "nick");
            check(failures, "net.minecraft.server.players.PlayerList", "muteChat");
            check(failures, "net.minecraft.server.players.PlayerList", "muteCommandChat");
            check(failures, "net.minecraft.server.network.ServerGamePacketListenerImpl", "hideLeaveMessage");
            check(failures, "net.minecraft.server.network.ServerGamePacketListenerImpl", "endVanish");
            check(failures, "net.minecraft.server.commands.MsgCommand", "spy");
            check(failures, "net.minecraft.server.players.PlayerList", "restoreVanish");
            check(failures, "net.minecraft.server.players.PlayerList", "afterJoin");
            check(failures, "net.minecraft.server.players.PlayerList", "hideJoinMessage");
            check(failures, "net.minecraft.server.players.PlayerList", "hideJoinTabEntry");
            check(failures, "net.minecraft.server.permissions.PermissionProviderCheck", "checkNode");
            if (failures.isEmpty()) new CommandSelfTest(server, failures).run();
        } catch (Throwable t) {
            ServerUtilityCommands.LOG.error("Self-test error", t);
            failures.add(t.toString());
        }
        if (failures.isEmpty()) {
            ServerUtilityCommands.LOG.info("SUC SELFTEST PASSED");
        } else {
            ServerUtilityCommands.LOG.error("SUC SELFTEST FAILED: {}", failures);
        }
        server.halt(false);
    }

    private static void check(List<String> failures, String className, String handler) throws ClassNotFoundException {
        for (Method method : Class.forName(className).getDeclaredMethods()) {
            if (method.getName().contains("serverutilitycommands") && method.getName().contains(handler)
                    || method.getName().endsWith("$" + handler)) {
                return;
            }
        }
        failures.add(className + " " + handler);
    }
}
