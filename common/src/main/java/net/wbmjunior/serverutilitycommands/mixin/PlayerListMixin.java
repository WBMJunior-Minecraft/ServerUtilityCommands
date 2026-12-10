package net.wbmjunior.serverutilitycommands.mixin;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.wbmjunior.serverutilitycommands.moderation.Mutes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stops muted players' chat messages, and their /me and /say, from reaching anyone. */
@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Inject(method = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V",
            at = @At("HEAD"), cancellable = true)
    private void serverutilitycommands$muteChat(PlayerChatMessage message, ServerPlayer sender, ChatType.Bound type, CallbackInfo ci) {
        if (sender != null && Mutes.blockIfMuted(sender)) ci.cancel();
    }

    @Inject(method = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/network/chat/ChatType$Bound;)V",
            at = @At("HEAD"), cancellable = true)
    private void serverutilitycommands$muteCommandChat(PlayerChatMessage message, CommandSourceStack source, ChatType.Bound type, CallbackInfo ci) {
        ServerPlayer sender = source.getPlayer();
        if (sender != null && Mutes.blockIfMuted(sender)) ci.cancel();
    }
}
