package net.wbmjunior.serverutilitycommands.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.moderation.Vanish;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanished players aren't sent to players who shouldn't see them. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "broadcastToPlayer", at = @At("HEAD"), cancellable = true)
    private void serverutilitycommands$hideVanished(ServerPlayer viewer, CallbackInfoReturnable<Boolean> cir) {
        if (Vanish.isHiddenFrom((ServerPlayer) (Object) this, viewer)) cir.setReturnValue(false);
    }
}
