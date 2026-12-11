package net.wbmjunior.serverutilitycommands.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.config.Config;
import net.wbmjunior.serverutilitycommands.util.Messages;
import net.wbmjunior.serverutilitycommands.util.Perms;

/** /suc reload (also /serverutilitycommands reload): rereads the config file without a restart. */
public final class SucCommand {
    private SucCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        for (String name : new String[] {"suc", "serverutilitycommands"}) {
            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(name).requires(Perms.require(Perms.RELOAD));
            dispatcher.register(root.then(Commands.literal("reload").executes(SucCommand::reload)));
        }
    }

    private static int reload(CommandContext<CommandSourceStack> ctx) {
        String problem = Config.reload();
        // Permission levels and switched-off commands may have changed, so each player's command list can too.
        for (ServerPlayer player : ctx.getSource().getServer().getPlayerList().getPlayers()) {
            ctx.getSource().getServer().getCommands().sendCommands(player);
        }
        if (problem != null) {
            ctx.getSource().sendFailure(Messages.error("Reloaded %s, but: %s", Config.FILE_NAME, problem));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Messages.success("Reloaded %s", Config.FILE_NAME), true);
        return 1;
    }
}
