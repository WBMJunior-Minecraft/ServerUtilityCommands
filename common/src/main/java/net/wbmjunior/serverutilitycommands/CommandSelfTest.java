package net.wbmjunior.serverutilitycommands;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.data.ServerDataStore;
import net.wbmjunior.serverutilitycommands.data.StoredLocation;
import net.wbmjunior.serverutilitycommands.moderation.Vanish;
import net.wbmjunior.serverutilitycommands.teleport.Teleports;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/**
 * Build-server only (see {@link SelfTest}): logs in three offline dummy players, runs the mod's
 * commands as them and checks what happened. Alice is an operator, Bob and Carol are not.
 */
final class CommandSelfTest {
    private final MinecraftServer server;
    private final List<String> failures;
    private final ServerLevel level;
    private EmbeddedChannel aliceChannel;

    CommandSelfTest(MinecraftServer server, List<String> failures) {
        this.server = server;
        this.failures = failures;
        this.level = server.overworld();
    }

    void run() {
        ServerPlayer alice = join("Alice", true);
        ServerPlayer bob = join("Bob", false);
        ServerPlayer carol = join("Carol", false);

        // Homes and /back
        command(alice, "sethome base");
        check("sethome saves the home", PlayerDataStore.get(alice.getUUID()).homes().containsKey("base"));
        StoredLocation base = PlayerDataStore.get(alice.getUUID()).homes().get("base");
        moveBy(alice, 120, 0);
        StoredLocation away = StoredLocation.of(alice);
        command(alice, "home base");
        check("home teleports to the home", near(alice, base));
        command(alice, "back");
        check("back returns to where you were", near(alice, away));
        command(alice, "delhome base");
        check("delhome removes the home", !PlayerDataStore.get(alice.getUUID()).homes().containsKey("base"));

        // Warps and permissions
        command(bob, "setwarp bobwarp");
        check("a non-operator can't set warps", !ServerDataStore.get().warps().containsKey("bobwarp"));
        command(alice, "setwarp shop");
        check("setwarp saves the warp", ServerDataStore.get().warps().containsKey("shop"));
        moveBy(bob, -90, 40);
        command(bob, "warp shop");
        check("warp teleports to the warp", near(bob, ServerDataStore.get().warps().get("shop")));
        command(alice, "delwarp shop");
        check("delwarp removes the warp", !ServerDataStore.get().warps().containsKey("shop"));

        // Spawn
        moveBy(alice, 0, 70);
        command(alice, "setspawn");
        StoredLocation spawn = ServerDataStore.get().spawn();
        check("setspawn saves the spawn", spawn != null);
        moveBy(bob, 55, -55);
        command(bob, "spawn");
        check("spawn teleports to the set spawn", spawn != null && near(bob, spawn));

        // Teleport requests
        moveBy(bob, 200, 0);
        command(bob, "tpa Alice");
        command(alice, "tpaccept");
        check("tpa then tpaccept brings Bob to Alice", near(bob, StoredLocation.of(alice)));
        moveBy(carol, -150, 0);
        command(alice, "tpahere Carol");
        command(carol, "tpaccept");
        check("tpahere then tpaccept brings Carol to Alice", near(carol, StoredLocation.of(alice)));

        // Vanish
        command(bob, "vanish");
        check("a non-operator can't vanish", !Vanish.isVanished(bob));
        command(alice, "vanish");
        check("vanish hides Alice", Vanish.isVanished(alice));
        check("Bob can't see vanished Alice", !alice.broadcastToPlayer(bob));
        command(alice, "vanish");
        check("vanish again shows Alice", !Vanish.isVanished(alice));
        check("Bob sees Alice again", alice.broadcastToPlayer(bob));

        // Social spy
        command(alice, "socialspy");
        check("socialspy turns on", PlayerDataStore.get(alice.getUUID()).socialSpy());
        aliceChannel.outboundMessages().clear();
        command(bob, "msg Carol meet at spawn");
        check("Alice's social spy sees Bob's message to Carol", aliceSaw("meet at spawn"));
        command(alice, "socialspy");
        check("socialspy turns off", !PlayerDataStore.get(alice.getUUID()).socialSpy());

        // Inventory viewing
        bob.getInventory().setItem(0, new ItemStack(Items.DIAMOND, 3));
        command(alice, "invsee Bob");
        check("invsee opens a chest view", alice.containerMenu instanceof ChestMenu);
        check("invsee shows Bob's hotbar in the bottom row",
                alice.containerMenu.slots.get(27).getItem().is(Items.DIAMOND));
        alice.closeContainer();
        command(alice, "endersee Bob");
        check("endersee opens a chest view", alice.containerMenu instanceof ChestMenu);
        alice.closeContainer();
        command(bob, "invsee Alice");
        check("a non-operator can't use invsee", !(bob.containerMenu instanceof ChestMenu));
    }

    private ServerPlayer join(String name, boolean op) {
        UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        GameProfile profile = new GameProfile(id, name);
        if (op) server.getPlayerList().op(new NameAndId(profile));
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(server, level, profile, ClientInformation.createDefault());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        EmbeddedChannel channel = new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        if (name.equals("Alice")) aliceChannel = channel;
        return player;
    }

    private void command(ServerPlayer player, String command) {
        server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), command);
    }

    private void moveBy(ServerPlayer player, double dx, double dz) {
        Teleports.teleport(player, level, player.getX() + dx, player.getY(), player.getZ() + dz, 0, 0);
    }

    private static boolean near(ServerPlayer player, StoredLocation location) {
        return location != null
                && player.level().dimension().identifier().toString().equals(location.dimension())
                && player.distanceToSqr(location.x(), location.y(), location.z()) < 2.25;
    }

    private boolean aliceSaw(String text) {
        for (Object message : aliceChannel.outboundMessages()) {
            if (message instanceof ClientboundSystemChatPacket chat && chat.content().getString().contains(text)) {
                return true;
            }
        }
        return false;
    }

    private void check(String what, boolean ok) {
        ServerUtilityCommands.LOG.info("SUC SELFTEST {} {}", ok ? "ok  " : "FAIL", what);
        if (!ok) failures.add(what);
    }
}
