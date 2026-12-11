package net.wbmjunior.serverutilitycommands.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.moderation.PlayerActions;
import net.wbmjunior.serverutilitycommands.player.Afk;
import net.wbmjunior.serverutilitycommands.player.Colors;
import net.wbmjunior.serverutilitycommands.player.DisplayNames;
import net.wbmjunior.serverutilitycommands.teleport.Teleports;
import net.wbmjunior.serverutilitycommands.util.Args;
import net.wbmjunior.serverutilitycommands.util.Durations;
import net.wbmjunior.serverutilitycommands.util.Messages;
import net.wbmjunior.serverutilitycommands.util.Perms;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Everyday player commands. /afk and /rtp are for everyone; /heal, /feed, /fly, /god, /nick and
 * /broadcast are for operators.
 */
public final class PlayerCommands {
    private static final Map<UUID, Long> LAST_RTP = new HashMap<>();

    private PlayerCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("heal").requires(Perms.require(Perms.HEAL))
                .executes(ctx -> heal(ctx, List.of(ctx.getSource().getPlayerOrException())))
                .then(Commands.argument("players", EntityArgument.players())
                        .executes(ctx -> heal(ctx, EntityArgument.getPlayers(ctx, "players")))));
        dispatcher.register(Commands.literal("feed").requires(Perms.require(Perms.FEED))
                .executes(ctx -> feed(ctx, List.of(ctx.getSource().getPlayerOrException())))
                .then(Commands.argument("players", EntityArgument.players())
                        .executes(ctx -> feed(ctx, EntityArgument.getPlayers(ctx, "players")))));
        dispatcher.register(Commands.literal("fly").requires(Perms.require(Perms.FLY))
                .executes(ctx -> fly(ctx, ctx.getSource().getPlayerOrException()))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> fly(ctx, EntityArgument.getPlayer(ctx, "player")))));
        dispatcher.register(Commands.literal("god").requires(Perms.require(Perms.GOD))
                .executes(ctx -> god(ctx, ctx.getSource().getPlayerOrException()))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> god(ctx, EntityArgument.getPlayer(ctx, "player")))));

        dispatcher.register(Commands.literal("afk").requires(Perms.require(Perms.AFK)).executes(PlayerCommands::afk));

        dispatcher.register(Commands.literal("nick").requires(Perms.require(Perms.NICK))
                .then(Commands.literal("off").executes(ctx -> clearNick(ctx, ctx.getSource().getPlayerOrException())))
                .then(Commands.argument("nickname", Args.greedy())
                        .executes(ctx -> nick(ctx, ctx.getSource().getPlayerOrException(), Args.getWord(ctx, "nickname")))));
        dispatcher.register(Commands.literal("setnick").requires(Perms.require(Perms.NICK_OTHERS))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("off").executes(ctx -> clearNick(ctx, EntityArgument.getPlayer(ctx, "player"))))
                        .then(Commands.argument("nickname", Args.greedy())
                                .executes(ctx -> nick(ctx, EntityArgument.getPlayer(ctx, "player"), Args.getWord(ctx, "nickname"))))));

        dispatcher.register(Commands.literal("rtp").requires(Perms.require(Perms.RTP)).executes(PlayerCommands::rtp));
        dispatcher.register(Commands.literal("wild").requires(Perms.require(Perms.RTP)).executes(PlayerCommands::rtp));

        dispatcher.register(Commands.literal("broadcast").requires(Perms.require(Perms.BROADCAST))
                .then(Commands.argument("message", MessageArgument.message())
                        .executes(PlayerCommands::broadcast)));
    }

    private static String name(ServerPlayer player) {
        return player.getName().getString();
    }

    private static boolean self(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        return ctx.getSource().getEntity() == player;
    }

    private static int heal(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            PlayerActions.heal(player);
            if (!self(ctx, player)) player.sendSystemMessage(Messages.success("You were healed"));
        }
        ctx.getSource().sendSuccess(() -> players.size() == 1
                ? Messages.success("Healed %s", name(players.iterator().next()))
                : Messages.success("Healed %d players", players.size()), true);
        return players.size();
    }

    private static int feed(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            PlayerActions.feed(player);
            if (!self(ctx, player)) player.sendSystemMessage(Messages.success("You were fed"));
        }
        ctx.getSource().sendSuccess(() -> players.size() == 1
                ? Messages.success("Fed %s", name(players.iterator().next()))
                : Messages.success("Fed %d players", players.size()), true);
        return players.size();
    }

    private static int fly(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        boolean fly = PlayerActions.toggleFly(player);
        if (!self(ctx, player)) player.sendSystemMessage(fly
                ? Messages.success("You can fly now. Double-tap jump to take off")
                : Messages.info("You can't fly anymore"));
        ctx.getSource().sendSuccess(() -> fly
                ? Messages.success("Flight on for %s", name(player))
                : Messages.success("Flight off for %s", name(player)), true);
        return 1;
    }

    private static int god(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        boolean god = PlayerActions.toggleGod(player);
        if (!self(ctx, player)) player.sendSystemMessage(god
                ? Messages.success("You can't be hurt now")
                : Messages.info("You can be hurt again"));
        ctx.getSource().sendSuccess(() -> god
                ? Messages.success("God mode on for %s. Changing game mode turns it off", name(player))
                : Messages.success("God mode off for %s", name(player)), true);
        return 1;
    }

    private static int afk(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        Afk.setAfk(player, !Afk.isAfk(player));
        return 1;
    }

    private static int nick(CommandContext<CommandSourceStack> ctx, ServerPlayer player, String nickname) {
        String text = nickname.trim();
        String plain = Colors.strip(text).trim();
        if (plain.isEmpty()) {
            ctx.getSource().sendFailure(Messages.error("A nickname needs at least one letter or number"));
            return 0;
        }
        int maxLength = net.wbmjunior.serverutilitycommands.config.Config.get().nicknames.maxLength;
        if (plain.length() > maxLength) {
            ctx.getSource().sendFailure(Messages.error("Nicknames can be up to %d characters long, not counting color codes",
                    maxLength));
            return 0;
        }
        PlayerDataStore.get(player.getUUID()).setNick(text);
        PlayerDataStore.save(player.getUUID());
        DisplayNames.refresh(player);
        Component shown = Colors.parse(text);
        ctx.getSource().sendSuccess(() -> Messages.success("%s's nickname is now ", name(player)).append(shown), true);
        return 1;
    }

    private static int clearNick(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        PlayerDataStore.get(player.getUUID()).setNick(null);
        PlayerDataStore.save(player.getUUID());
        DisplayNames.refresh(player);
        ctx.getSource().sendSuccess(() -> Messages.success("Removed %s's nickname", name(player)), true);
        return 1;
    }

    private static int broadcast(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        Component message = MessageArgument.getMessage(ctx, "message");
        Component line = Component.empty()
                .append(Component.literal(net.wbmjunior.serverutilitycommands.config.Config.get().messages.broadcastPrefix).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                .append(Component.empty().withStyle(ChatFormatting.YELLOW).append(message));
        ctx.getSource().getServer().getPlayerList().broadcastSystemMessage(line, false);
        return 1;
    }

    private static int rtp(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ServerLevel level = player.level();
        if (level.dimension() == Level.NETHER) {
            ctx.getSource().sendFailure(Messages.error("Random teleport doesn't work in the Nether"));
            return 0;
        }
        boolean noCooldown = Perms.has(player, Perms.RTP_NO_COOLDOWN);
        long cooldown = net.wbmjunior.serverutilitycommands.config.Config.get().rtpCooldownMillis();
        long now = System.currentTimeMillis();
        Long last = LAST_RTP.get(player.getUUID());
        if (!noCooldown && last != null && now - last < cooldown) {
            ctx.getSource().sendFailure(Messages.error("You can random teleport again in %s",
                    Durations.format(cooldown - (now - last))));
            return 0;
        }
        BlockPos spot = findSpot(level, level.getRandom());
        if (spot == null) {
            ctx.getSource().sendFailure(Messages.error("Couldn't find a safe spot. Try again"));
            return 0;
        }
        if (!Teleports.teleport(player, level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYRot(), player.getXRot())) {
            ctx.getSource().sendFailure(Messages.error("Couldn't teleport you"));
            return 0;
        }
        if (!noCooldown) LAST_RTP.put(player.getUUID(), now);
        ctx.getSource().sendSuccess(() -> Messages.success("Teleported you to %d, %d, %d. Use /back to return",
                spot.getX(), spot.getY(), spot.getZ()), false);
        return 1;
    }

    /** A dry, solid spot inside the world border, or null after a few tries. Loads the chunks it checks. */
    public static BlockPos findSpot(ServerLevel level, RandomSource random) {
        WorldBorder border = level.getWorldBorder();
        int radius = (int) Math.max(16, Math.min(net.wbmjunior.serverutilitycommands.config.Config.get().randomTeleport.maxRadius, border.getSize() / 2 - 16));
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = (int) Math.floor(border.getCenterX()) + random.nextInt(radius * 2 + 1) - radius;
            int z = (int) Math.floor(border.getCenterZ()) + random.nextInt(radius * 2 + 1) - radius;
            if (!border.isWithinBounds(new BlockPos(x, 0, z))) continue;
            level.getChunk(x >> 4, z >> 4);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y <= level.getMinY()) continue;
            BlockPos feet = new BlockPos(x, y, z);
            BlockState ground = level.getBlockState(feet.below());
            if (!ground.getFluidState().isEmpty() || ground.isAir()) continue;
            if (!level.getBlockState(feet).getFluidState().isEmpty()) continue;
            if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()) continue;
            return feet;
        }
        return null;
    }

    public static void clear() {
        LAST_RTP.clear();
    }
}
