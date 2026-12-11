package net.wbmjunior.serverutilitycommands.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Re-checks whether one player should see a tracked entity. */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public interface TrackedEntityInvoker {
    @Invoker("updatePlayer")
    void serverutilitycommands$updatePlayer(ServerPlayer player);
}
