package net.wbmjunior.serverutilitycommands.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.wbmjunior.serverutilitycommands.player.DisplayNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Shows a player's nickname wherever the game shows their display name: chat, join messages, deaths. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @WrapOperation(method = "getDisplayName", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getName()Lnet/minecraft/network/chat/Component;"))
    private Component serverutilitycommands$nick(Player player, Operation<Component> original) {
        MutableComponent nick = DisplayNames.nick(player);
        return nick != null ? nick : original.call(player);
    }
}
