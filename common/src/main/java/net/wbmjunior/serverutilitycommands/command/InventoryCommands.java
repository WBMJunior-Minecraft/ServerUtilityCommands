package net.wbmjunior.serverutilitycommands.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.wbmjunior.serverutilitycommands.inventory.PlayerInventoryView;
import net.wbmjunior.serverutilitycommands.util.Messages;
import net.wbmjunior.serverutilitycommands.util.Perms;

/** /invsee <player> and /endersee <player>, for operators. Both can be edited, and changes apply right away. */
public final class InventoryCommands {
    private InventoryCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("invsee")
                .requires(Perms.OP)
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(InventoryCommands::invsee)));

        dispatcher.register(Commands.literal("endersee")
                .requires(Perms.OP)
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(InventoryCommands::endersee)));
    }

    private static int invsee(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer viewer = ctx.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        if (viewer == target) {
            ctx.getSource().sendFailure(Messages.error("That's your own inventory. Press E to open it"));
            return 0;
        }
        PlayerInventoryView view = new PlayerInventoryView(target, viewer);
        viewer.openMenu(new SimpleMenuProvider((id, viewerInventory, p) -> ChestMenu.sixRows(id, viewerInventory, view),
                Component.literal(target.getName().getString() + "'s inventory")));
        ctx.getSource().sendSuccess(() -> Messages.info(
                "Rows 1 to 3: inventory. Row 4: hotbar. Row 5: helmet, chestplate, leggings, boots, offhand."), false);
        return 1;
    }

    private static int endersee(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer viewer = ctx.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        viewer.openMenu(new SimpleMenuProvider(
                (id, viewerInventory, p) -> ChestMenu.threeRows(id, viewerInventory, target.getEnderChestInventory()),
                Component.literal(target.getName().getString() + "'s ender chest")));
        return 1;
    }
}
