package net.wbmjunior.serverutilitycommands.mixin;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.commands.MsgCommand;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.moderation.Mutes;
import net.wbmjunior.serverutilitycommands.moderation.SocialSpy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

/** Blocks /msg, /tell and /w from muted players, and copies the rest to operators with /socialspy on. */
@Mixin(MsgCommand.class)
public abstract class MsgCommandMixin {
    @Inject(method = "sendMessage", at = @At("HEAD"), cancellable = true)
    private static void serverutilitycommands$spy(CommandSourceStack source, Collection<ServerPlayer> targets,
                                                  PlayerChatMessage message, CallbackInfo ci) {
        ServerPlayer sender = source.getPlayer();
        if (sender != null && Mutes.blockIfMuted(sender)) {
            ci.cancel();
            return;
        }
        SocialSpy.onPrivateMessage(source, targets, message.decoratedContent());
    }
}
