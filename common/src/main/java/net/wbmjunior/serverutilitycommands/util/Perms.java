package net.wbmjunior.serverutilitycommands.util;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.function.Predicate;

/** Permission checks. For now these use vanilla operator levels; a permissions-mod hook comes later. */
public final class Perms {
    private Perms() {}

    /** Operators (level 2, the level of /gamemode and /tp). */
    public static final Predicate<CommandSourceStack> OP = source ->
            source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS));

    public static boolean isOp(CommandSourceStack source) {
        return OP.test(source);
    }

    public static boolean isOp(ServerPlayer player) {
        return player.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS));
    }
}
