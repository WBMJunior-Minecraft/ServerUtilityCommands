package net.wbmjunior.serverutilitycommands.mixin;

import net.minecraft.world.entity.player.Player;
import net.wbmjunior.serverutilitycommands.moderation.Pvp;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * /pvp: the game asks canHarmPlayer before a player's hit or arrow hurts another player (the server
 * player's own version asks this one after its world check), so a player with PvP off is left out here.
 */
@Mixin(Player.class)
public abstract class PlayerPvpMixin {
    @Inject(method = "canHarmPlayer", at = @At("HEAD"), cancellable = true)
    private void serverutilitycommands$pvp(Player other, CallbackInfoReturnable<Boolean> cir) {
        if (!Pvp.allowed((Player) (Object) this, other)) cir.setReturnValue(false);
    }
}
