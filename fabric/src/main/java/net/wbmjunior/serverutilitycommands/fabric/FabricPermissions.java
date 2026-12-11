package net.wbmjunior.serverutilitycommands.fabric;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.wbmjunior.serverutilitycommands.ServerUtilityCommands;
import net.wbmjunior.serverutilitycommands.util.Perms;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Asks fabric-permissions-api, which LuckPerms and other permissions mods answer through. It's looked up
 * by name, so the mod runs fine without it. Only Permissions.check(Entity, String, boolean) is used, since
 * that one has kept the same shape across versions.
 */
final class FabricPermissions implements Perms.Bridge {
    private static final String MOD_ID = "fabric-permissions-api-v0";
    private final MethodHandle check;

    private FabricPermissions(MethodHandle check) {
        this.check = check;
    }

    static Perms.Bridge find() {
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) return null;
        try {
            Class<?> permissions = Class.forName("me.lucko.fabric.api.permissions.v0.Permissions");
            MethodHandle check = MethodHandles.publicLookup().findStatic(permissions, "check",
                    MethodType.methodType(boolean.class, Entity.class, String.class, boolean.class));
            ServerUtilityCommands.LOG.info("Using fabric-permissions-api for permission nodes");
            return new FabricPermissions(check);
        } catch (ReflectiveOperationException | LinkageError e) {
            ServerUtilityCommands.LOG.warn("fabric-permissions-api is installed but couldn't be used, so op levels decide", e);
            return null;
        }
    }

    @Override
    public boolean check(ServerPlayer player, Perms.Node node, boolean fallback) {
        try {
            return (boolean) check.invokeExact((Entity) player, node.fullName(), fallback);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }
}
