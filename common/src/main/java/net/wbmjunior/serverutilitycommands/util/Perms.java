package net.wbmjunior.serverutilitycommands.util;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.function.Predicate;

/** Permission checks. For now these use vanilla operator levels; a permissions-mod hook comes later. */
public final class Perms {
    private Perms() {}

    private static final Permission GAMEMASTER = new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS);

    /**
     * Operators (level 2, the level of /gamemode and /tp). Built with the game's own check, because
     * 26.4 refuses any other kind of predicate in a command's requires().
     */
    public static final Predicate<CommandSourceStack> OP = Commands.hasPermission(new PermissionCheck.Require(GAMEMASTER));

    public static boolean isOp(CommandSourceStack source) {
        return source.permissions().hasPermission(GAMEMASTER);
    }

    public static boolean isOp(ServerPlayer player) {
        return player.permissions().hasPermission(GAMEMASTER);
    }
}
