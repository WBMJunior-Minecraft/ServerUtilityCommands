package net.wbmjunior.serverutilitycommands.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.wbmjunior.serverutilitycommands.gui.screen.AdminHome;
import net.wbmjunior.serverutilitycommands.gui.screen.PlayerPanel;
import net.wbmjunior.serverutilitycommands.util.Perms;

/** /admin opens the admin dashboard; /admin <player> goes straight to that player's panel. */
public final class AdminCommand {
    private AdminCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("admin").requires(Perms.require(Perms.ADMIN))
                .executes(ctx -> {
                    new AdminHome(ctx.getSource().getPlayerOrException()).open();
                    return 1;
                })
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> {
                            new PlayerPanel(ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "player").getUUID()).open();
                            return 1;
                        })));
    }
}
