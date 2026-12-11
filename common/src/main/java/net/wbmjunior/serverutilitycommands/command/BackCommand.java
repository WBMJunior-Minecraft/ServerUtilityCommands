package net.wbmjunior.serverutilitycommands.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.data.StoredLocation;
import net.wbmjunior.serverutilitycommands.teleport.Teleports;
import net.wbmjunior.serverutilitycommands.util.Messages;
import net.wbmjunior.serverutilitycommands.util.Perms;

/** /back: return to where you were before your last teleport, or where you died. */
public final class BackCommand {
    private BackCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("back").requires(Perms.require(Perms.BACK)).executes(BackCommand::run));
    }

    private static int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        StoredLocation back = PlayerDataStore.get(player.getUUID()).back();
        if (back == null) {
            ctx.getSource().sendFailure(Messages.error("There is nowhere to go back to yet"));
            return 0;
        }
        ServerLevel level = back.level(ctx.getSource().getServer());
        if (level == null) {
            ctx.getSource().sendFailure(Messages.error("That place is in a dimension that no longer exists"));
            return 0;
        }
        // Teleports.teleport stores the current spot, so /back twice swaps between the two places.
        Teleports.teleport(player, level, back.x(), back.y(), back.z(), back.yaw(), back.pitch());
        ctx.getSource().sendSuccess(() -> Messages.success("Returned to %s", back.describe()), false);
        return 1;
    }
}
