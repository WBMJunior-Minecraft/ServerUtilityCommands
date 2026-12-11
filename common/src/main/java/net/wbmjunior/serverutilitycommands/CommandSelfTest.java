package net.wbmjunior.serverutilitycommands;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.wbmjunior.serverutilitycommands.config.Config;
import net.wbmjunior.serverutilitycommands.data.Mute;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.data.ServerDataStore;
import net.wbmjunior.serverutilitycommands.data.StoredLocation;
import net.wbmjunior.serverutilitycommands.gui.Gui;
import net.wbmjunior.serverutilitycommands.gui.GuiMenu;
import net.wbmjunior.serverutilitycommands.gui.screen.AdminHome;
import net.wbmjunior.serverutilitycommands.gui.screen.MuteListGui;
import net.wbmjunior.serverutilitycommands.gui.screen.PlayerListGui;
import net.wbmjunior.serverutilitycommands.gui.screen.PlayerPanel;
import net.wbmjunior.serverutilitycommands.inventory.CuriosAccess;
import net.wbmjunior.serverutilitycommands.moderation.Freeze;
import net.wbmjunior.serverutilitycommands.moderation.Mutes;
import net.wbmjunior.serverutilitycommands.moderation.Vanish;
import net.wbmjunior.serverutilitycommands.player.Afk;
import net.wbmjunior.serverutilitycommands.player.DisplayNames;
import net.wbmjunior.serverutilitycommands.util.Durations;
import net.wbmjunior.serverutilitycommands.util.JsonFiles;
import net.wbmjunior.serverutilitycommands.util.Perms;
import net.wbmjunior.serverutilitycommands.teleport.Teleports;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    private final Map<String, EmbeddedChannel> channels = new HashMap<>();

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
        curios(alice, bob);

        moderation(alice, bob, carol);
        playerCommands(alice, bob, carol);
        adminMenus(alice, bob);
        configAndPermissions(alice, bob, carol);
        lastingVanish(bob);
    }

    private void configAndPermissions(ServerPlayer alice, ServerPlayer bob, ServerPlayer carol) {
        check("the config file is written with every setting", Config.file() != null && Files.exists(Config.file())
                && readConfigFile().contains("permissionLevels") && readConfigFile().contains("\"warp.manage\""));

        Config original = Config.get();
        Config changed = copy(original);
        changed.permissionLevels.put("fly", 0);
        changed.disabledCommands.add("spawn");
        changed.homes.max = 1;
        changed.messages.broadcastPrefix = "[News] ";
        Config.setForTest(changed);

        command(bob, "fly");
        check("a node set to level 0 lets everyone use it", bob.getAbilities().mayfly);
        command(bob, "fly");
        StoredLocation before = StoredLocation.of(alice);
        ServerDataStore.get().setSpawn(StoredLocation.of(carol));
        moveBy(alice, 33, 33);
        StoredLocation moved = StoredLocation.of(alice);
        command(alice, "spawn");
        check("a switched-off command does nothing, even for operators", near(alice, moved));
        Teleports.teleport(alice, level, before.x(), before.y(), before.z(), 0, 0);
        command(bob, "sethome one");
        command(bob, "sethome two");
        check("the home limit comes from the config", PlayerDataStore.get(bob.getUUID()).homes().size() == 1);
        command(bob, "delhome one");
        clearSeen();
        command(alice, "broadcast Maintenance soon");
        check("the broadcast prefix comes from the config", saw("Carol", "[News] Maintenance soon"));

        Config.setForTest(original);
        Perms.Bridge real = Perms.bridge();
        Perms.setBridge((player, node, fallback) -> {
            if (player == bob && node == Perms.HEAL) return true;
            if (player == alice && node == Perms.VANISH) return false;
            return fallback;
        });
        try {
            bob.setHealth(3f);
            command(bob, "heal");
            check("a permissions mod can let a non-operator use a node", bob.getHealth() == bob.getMaxHealth());
            command(alice, "vanish");
            check("a permissions mod can take a node from an operator", !Vanish.isVanished(alice));
            check("other nodes still follow op levels", Perms.has(alice, Perms.FLY) && !Perms.has(bob, Perms.FLY));
        } finally {
            Perms.setBridge(real);
        }

        clearSeen();
        command(bob, "suc reload");
        check("a non-operator can't reload the config", !saw("Bob", "Reloaded"));
        command(alice, "suc reload");
        check("suc reload rereads the config", saw("Alice", "Reloaded"));
    }

    private void lastingVanish(ServerPlayer bob) {
        ServerPlayer dave = join("Dave", true);
        command(dave, "vanish");
        check("vanish is remembered for the next log in", PlayerDataStore.get(dave.getUUID()).vanished());
        server.getPlayerList().remove(dave);
        Vanish.forget(dave);
        clearSeen();
        ServerPlayer back = join("Dave", true);
        check("someone who left vanished comes back vanished", Vanish.isVanished(back));
        check("nobody who can't see vanished players gets a join message", !saw("Bob", "Dave joined"));
        check("operators are told who joined vanished", saw("Alice", "Dave joined vanished"));
        check("Bob gets no tab list entry for Dave", !sentTabEntry("Bob", back.getUUID()));
        check("Bob can't see Dave come back", !back.broadcastToPlayer(bob));
        command(back, "vanish");
        check("showing again is remembered too", !PlayerDataStore.get(back.getUUID()).vanished());
        check("Bob sees Dave after he appears", back.broadcastToPlayer(bob));
        server.getPlayerList().remove(back);
    }

    private static Config copy(Config config) {
        return JsonFiles.GSON.fromJson(JsonFiles.GSON.toJson(config), Config.class);
    }

    private static String readConfigFile() {
        try {
            return Files.readString(Config.file());
        } catch (java.io.IOException e) {
            return "";
        }
    }

    private boolean sentTabEntry(String player, UUID id) {
        for (Object message : channels.get(player).outboundMessages()) {
            if (message instanceof ClientboundPlayerInfoUpdatePacket update
                    && update.entries().stream().anyMatch(entry -> id.equals(entry.profileId()))) {
                return true;
            }
        }
        return false;
    }

    private void moderation(ServerPlayer alice, ServerPlayer bob, ServerPlayer carol) {
        check("durations read 1h30m", Durations.parseMillis("1h30m").orElse(-1) == 5_400_000L);
        check("durations refuse nonsense", Durations.parseMillis("soon").isEmpty());

        command(bob, "mute Carol 1h");
        check("a non-operator can't mute", !Mutes.isMuted(carol.getUUID()));
        long before = System.currentTimeMillis();
        command(alice, "mute Bob 10m spamming the chat");
        Mute mute = Mutes.get(bob.getUUID());
        check("mute with a length and reason mutes Bob", mute != null);
        check("the mute keeps its reason", mute != null && mute.reason().equals("spamming the chat"));
        check("the mute lasts 10 minutes", mute != null && Math.abs(mute.until() - before - 600_000L) < 5_000L);
        clearSeen();
        command(bob, "me waves at everyone");
        check("a muted player's /me doesn't reach others", !saw("Carol", "waves at everyone"));
        check("a muted player is told they're muted", saw("Bob", "You're muted"));
        clearSeen();
        command(bob, "msg Carol secret plans");
        check("a muted player's /msg doesn't arrive", !saw("Carol", "secret plans"));
        command(alice, "unmute Bob");
        check("unmute lets Bob talk again", !Mutes.isMuted(bob.getUUID()));
        clearSeen();
        command(bob, "me says hello");
        check("an unmuted player's /me reaches others", saw("Carol", "says hello"));

        command(alice, "mute Carol");
        Mute open = Mutes.get(carol.getUUID());
        check("mute with no length has no end", open != null && open.permanent());
        clearSeen();
        command(alice, "mutelist");
        check("mutelist lists Carol", aliceSaw("Carol"));
        command(alice, "unmute Carol");
        long now = System.currentTimeMillis();
        Mutes.mute(carol.getUUID(), new Mute("Carol", now - 2_000, now - 1_000, "", "test"));
        check("a mute that ran out ends by itself", !Mutes.isMuted(carol.getUUID()));

        command(alice, "warn Bob building too close to spawn");
        check("warn records a warning", PlayerDataStore.get(bob.getUUID()).warnings().size() == 1);
        clearSeen();
        command(alice, "warnings Bob");
        check("warnings lists the warning", aliceSaw("building too close to spawn"));
        command(alice, "delwarn Bob 1");
        check("delwarn removes the warning", PlayerDataStore.get(bob.getUUID()).warnings().isEmpty());

        command(alice, "freeze Bob");
        check("freeze freezes Bob", Freeze.isFrozen(bob));
        StoredLocation frozenAt = StoredLocation.of(bob);
        moveBy(bob, 15, 15);
        Freeze.tick(server);
        check("a frozen player is put back when they move", near(bob, frozenAt));
        command(alice, "unfreeze Bob");
        check("unfreeze lets Bob move", !Freeze.isFrozen(bob));

        clearSeen();
        command(alice, "whois Bob");
        check("whois shows Bob's details", aliceSaw("Warnings"));
        command(alice, "seen Bob");
        check("seen says Bob is online", aliceSaw("online now"));
    }

    private void playerCommands(ServerPlayer alice, ServerPlayer bob, ServerPlayer carol) {
        bob.setHealth(4f);
        command(alice, "heal Bob");
        check("heal restores health", bob.getHealth() == bob.getMaxHealth());
        bob.getFoodData().setFoodLevel(3);
        command(alice, "feed Bob");
        check("feed fills hunger", bob.getFoodData().getFoodLevel() == 20);
        command(alice, "fly Bob");
        check("fly lets Bob fly", bob.getAbilities().mayfly);
        command(alice, "fly Bob");
        check("fly again takes flight away", !bob.getAbilities().mayfly);
        command(alice, "god Bob");
        check("god makes Bob invulnerable", bob.getAbilities().invulnerable);
        command(alice, "god Bob");
        check("god again ends it", !bob.getAbilities().invulnerable);
        command(bob, "fly");
        check("a non-operator can't use fly", !bob.getAbilities().mayfly);

        command(alice, "setnick Bob &cBobby");
        check("setnick changes Bob's display name", bob.getDisplayName().getString().equals("Bobby"));
        check("the nickname shows in the tab list", DisplayNames.tabName(bob) != null
                && DisplayNames.tabName(bob).getString().contains("Bobby"));
        command(alice, "setnick Bob off");
        check("setnick off restores Bob's name", bob.getDisplayName().getString().equals("Bob"));

        command(carol, "afk");
        check("afk marks Carol AFK", Afk.isAfk(carol));
        check("AFK shows in the tab list", DisplayNames.tabName(carol) != null
                && DisplayNames.tabName(carol).getString().startsWith("[AFK]"));
        command(carol, "afk");
        check("afk again clears it", !Afk.isAfk(carol));

        clearSeen();
        command(alice, "broadcast Restart in 5 minutes");
        check("broadcast reaches everyone", saw("Carol", "[Broadcast] Restart in 5 minutes"));
        clearSeen();
        command(bob, "broadcast hi");
        check("a non-operator can't broadcast", !saw("Carol", "[Broadcast] hi"));

        StoredLocation start = StoredLocation.of(carol);
        command(carol, "rtp");
        check("rtp moves Carol", !near(carol, start));
        check("rtp stays inside the world border", level.getWorldBorder().isWithinBounds(carol.blockPosition()));
        StoredLocation landed = StoredLocation.of(carol);
        command(carol, "rtp");
        check("rtp has a cooldown for non-operators", near(carol, landed));
    }

    private void adminMenus(ServerPlayer alice, ServerPlayer bob) {
        command(bob, "admin");
        check("a non-operator can't open /admin", !(bob.containerMenu instanceof GuiMenu));
        command(alice, "admin");
        check("admin opens the dashboard", gui(alice) instanceof AdminHome);
        press(alice, AdminHome.PLAYERS);
        check("the players button opens the player list", gui(alice) instanceof PlayerListGui);
        // Online players are sorted by name: Alice, Bob, Carol.
        press(alice, 1);
        check("clicking a head opens that player's panel", gui(alice) instanceof PlayerPanel);
        bob.setHealth(2f);
        press(alice, PlayerPanel.HEAL);
        check("the heal button heals Bob", bob.getHealth() == bob.getMaxHealth());
        press(alice, PlayerPanel.MUTE);
        Mute fromMenu = Mutes.get(bob.getUUID());
        check("the mute button mutes Bob for 10 minutes", fromMenu != null && !fromMenu.permanent()
                && fromMenu.until() - System.currentTimeMillis() <= PlayerPanel.SHORT_MUTE);
        press(alice, PlayerPanel.MUTE);
        check("the same button then unmutes Bob", !Mutes.isMuted(bob.getUUID()));
        press(alice, PlayerPanel.FREEZE);
        check("the freeze button freezes Bob", Freeze.isFrozen(bob));
        press(alice, PlayerPanel.FREEZE);
        check("pressing it again unfreezes Bob", !Freeze.isFrozen(bob));
        press(alice, PlayerPanel.FLY);
        check("the flight button toggles flight", bob.getAbilities().mayfly);
        press(alice, PlayerPanel.FLY);
        check("the panel shows the button's new state",
                alice.containerMenu.slots.get(PlayerPanel.FLY).getItem().getHoverName().getString().endsWith("off"));
        alice.containerMenu.clicked(PlayerPanel.BACK, 0, ContainerInput.PICKUP, alice);
        check("a real click on Back returns to the list", gui(alice) instanceof PlayerListGui);
        check("a click can't take a button out of the menu", alice.containerMenu.getCarried().isEmpty());
        press(alice, PlayerListGui.BACK);
        press(alice, AdminHome.MUTES);
        check("the mutes button opens the mute list", gui(alice) instanceof MuteListGui);
        alice.closeContainer();
    }

    private static Gui gui(ServerPlayer player) {
        return player.containerMenu instanceof GuiMenu menu ? menu.gui() : null;
    }

    private static void press(ServerPlayer player, int slot) {
        if (player.containerMenu instanceof GuiMenu menu) menu.press(slot, false, false);
    }

    /** /curiosee, only where Curios is installed (the NeoForge test servers for 26.1 to 26.3). */
    private void curios(ServerPlayer alice, ServerPlayer bob) {
        if (!CuriosAccess.available()) {
            ServerUtilityCommands.LOG.info("SUC SELFTEST skipping /curiosee: Curios isn't installed");
            return;
        }
        List<CuriosAccess.SlotRef> slots = curioSlots(bob);
        if (slots != null && slots.isEmpty()) {
            // Players may start with no Curios slots; Curios's own command gives Bob a ring slot.
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                    "curios add ring Bob 1");
            slots = curioSlots(bob);
        }
        check("Curios slots can be read", slots != null);
        if (slots == null) return;
        ServerUtilityCommands.LOG.info("SUC SELFTEST Bob has {} Curios slots", slots.size());
        clearSeen();
        if (slots.isEmpty()) {
            command(alice, "curiosee Bob");
            check("curiosee says when a player has no Curios slots", saw("Alice", "has no Curios slots"));
            return;
        }
        CuriosAccess.SlotRef first = slots.get(0);
        ItemStack before = first.get();
        first.set(new ItemStack(Items.EMERALD, 2));
        command(alice, "curiosee Bob");
        check("curiosee opens a chest view", alice.containerMenu instanceof ChestMenu);
        check("curiosee shows Bob's first Curios slot first",
                alice.containerMenu instanceof ChestMenu && alice.containerMenu.slots.get(0).getItem().is(Items.EMERALD));
        if (alice.containerMenu instanceof ChestMenu) {
            alice.containerMenu.slots.get(0).set(new ItemStack(Items.GOLD_INGOT));
        }
        check("changes in the view reach Bob's slot", first.get().is(Items.GOLD_INGOT));
        alice.closeContainer();
        first.set(before);
        command(bob, "curiosee Alice");
        check("a non-operator can't use curiosee", !(bob.containerMenu instanceof ChestMenu));
    }

    private static List<CuriosAccess.SlotRef> curioSlots(ServerPlayer player) {
        try {
            return CuriosAccess.slots(player);
        } catch (ReflectiveOperationException | RuntimeException e) {
            ServerUtilityCommands.LOG.error("SUC SELFTEST couldn't read Curios slots", e);
            return null;
        }
    }

    private void clearSeen() {
        for (EmbeddedChannel channel : channels.values()) channel.outboundMessages().clear();
    }

    /** Whether the player was sent a chat or system message containing the text. */
    private boolean saw(String player, String text) {
        for (Object message : channels.get(player).outboundMessages()) {
            if (message instanceof ClientboundSystemChatPacket chat && chat.content().getString().contains(text)) return true;
            if (message instanceof ClientboundPlayerChatPacket chat && chat.body().content().contains(text)) return true;
            if (message instanceof ClientboundDisguisedChatPacket chat && chat.message().getString().contains(text)) return true;
        }
        return false;
    }

    private ServerPlayer join(String name, boolean op) {
        UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        GameProfile profile = new GameProfile(id, name);
        if (op) server.getPlayerList().op(new NameAndId(profile));
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(server, level, profile, ClientInformation.createDefault());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        EmbeddedChannel channel = new EmbeddedChannel(connection);
        ServerUtilityCommands.selfTestConnection.accept(connection);
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        if (name.equals("Alice")) aliceChannel = channel;
        channels.put(name, channel);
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
