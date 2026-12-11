package net.wbmjunior.serverutilitycommands.moderation;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.util.Perms;

import java.util.Collection;
import java.util.stream.Collectors;

/** Shows operators who turned on /socialspy a copy of private messages sent with vanilla /msg, /tell and /w. */
public final class SocialSpy {
    private SocialSpy() {}

    public static void onPrivateMessage(CommandSourceStack source, Collection<ServerPlayer> targets, Component content) {
        String to = targets.stream().map(p -> p.getName().getString()).collect(Collectors.joining(", "));
        Component line = Component.literal("[Spy] " + source.getTextName() + " -> " + to + ": ")
                .withStyle(ChatFormatting.DARK_GRAY)
                .append(content.copy().withStyle(ChatFormatting.GRAY));
        ServerPlayer sender = source.getPlayer();
        for (ServerPlayer spy : source.getServer().getPlayerList().getPlayers()) {
            if (spy == sender || targets.contains(spy)) continue;
            if (PlayerDataStore.get(spy.getUUID()).socialSpy() && Perms.has(spy, Perms.SOCIAL_SPY)) {
                spy.sendSystemMessage(line);
            }
        }
    }
}
