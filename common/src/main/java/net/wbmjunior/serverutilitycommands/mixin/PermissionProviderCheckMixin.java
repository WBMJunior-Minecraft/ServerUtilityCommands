package net.wbmjunior.serverutilitycommands.mixin;

import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.wbmjunior.serverutilitycommands.util.Perms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Commands check permissions through this record, which normally passes only the source's op level on.
 * For this mod's permission nodes it passes the whole source instead, so a permissions mod can answer
 * for the player who typed the command.
 */
@Mixin(PermissionProviderCheck.class)
public abstract class PermissionProviderCheckMixin {
    @Shadow
    public abstract PermissionCheck test();

    @Inject(method = "test(Lnet/minecraft/server/permissions/PermissionSetSupplier;)Z", at = @At("HEAD"), cancellable = true)
    private void serverutilitycommands$checkNode(PermissionSetSupplier supplier, CallbackInfoReturnable<Boolean> cir) {
        if (test() instanceof Perms.NodeCheck node) cir.setReturnValue(node.test(supplier));
    }
}
