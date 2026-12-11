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
import net.wbmjunior.serverutilitycommands.ServerUtilityCommands;
import net.wbmjunior.serverutilitycommands.inventory.CuriosAccess;
import net.wbmjunior.serverutilitycommands.inventory.CuriosView;
import net.wbmjunior.serverutilitycommands.inventory.PlayerInventoryView;
import net.wbmjunior.serverutilitycommands.util.Messages;
import net.wbmjunior.serverutilitycommands.util.Perms;

/**
 * /invsee <player>, /endersee <player> and, on NeoForge with Curios installed, /curiosee <player>, for
 * operators. All can be edited, and changes apply right away.
 */
public final class InventoryCommands {
    private InventoryCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("invsee").requires(Perms.require(Perms.INVSEE))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(InventoryCommands::invsee)));

        dispatcher.register(Commands.literal("endersee").requires(Perms.require(Perms.ENDERSEE))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(InventoryCommands::endersee)));

        if (CuriosAccess.available()) {
            dispatcher.register(Commands.literal("curiosee").requires(Perms.require(Perms.CURIOSEE))
                    .then(Commands.argument("player", EntityArgument.player())
                            .executes(InventoryCommands::curiosee)));
        }
    }

    private static int curiosee(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer viewer = ctx.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        java.util.List<CuriosAccess.SlotRef> slots;
        try {
            slots = CuriosAccess.slots(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            ServerUtilityCommands.LOG.error("Couldn't read Curios slots", e);
            ctx.getSource().sendFailure(Messages.error("Couldn't read %s's Curios slots. This Curios version may not be supported yet",
                    target.getName().getString()));
            return 0;
        }
        if (slots.isEmpty()) {
            ctx.getSource().sendFailure(Messages.error("%s has no Curios slots", target.getName().getString()));
            return 0;
        }
        CuriosView view = new CuriosView(target, viewer, slots);
        viewer.openMenu(new SimpleMenuProvider((id, viewerInventory, p) -> ChestMenu.sixRows(id, viewerInventory, view),
                Component.literal(target.getName().getString() + "'s Curios slots")));
        StringBuilder layout = new StringBuilder();
        String last = null;
        int count = 0;
        for (CuriosAccess.SlotRef slot : slots.subList(0, Math.min(slots.size(), CuriosView.SIZE))) {
            if (!slot.type().equals(last)) {
                if (last != null) layout.append(last).append(" ").append(count).append(", ");
                last = slot.type();
                count = 0;
            }
            count++;
        }
        layout.append(last).append(" ").append(count);
        ctx.getSource().sendSuccess(() -> Messages.info("Slots in order: %s", layout), false);
        return 1;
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
