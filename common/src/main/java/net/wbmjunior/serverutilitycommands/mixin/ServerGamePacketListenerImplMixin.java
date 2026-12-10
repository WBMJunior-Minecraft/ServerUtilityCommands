package net.wbmjunior.serverutilitycommands.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.wbmjunior.serverutilitycommands.moderation.Vanish;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A vanished player already "left" when they vanished, so their real leave message is skipped. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    @WrapWithCondition(method = "removePlayerFromWorld", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private boolean serverutilitycommands$hideLeaveMessage(PlayerList playerList, Component message, boolean overlay) {
        return !Vanish.isVanished(player);
    }

    @Inject(method = "removePlayerFromWorld", at = @At("TAIL"))
    private void serverutilitycommands$endVanish(CallbackInfo ci) {
        Vanish.forget(player);
    }
}
