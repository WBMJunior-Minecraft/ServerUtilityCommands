package net.wbmjunior.serverutilitycommands.inventory;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The bridge to Curios, the accessory slots mod. The NeoForge module sets a provider when Curios is
 * installed; everywhere else /curiosee isn't registered.
 */
public final class CuriosAccess {
    private CuriosAccess() {}

    /** One Curios slot, like the second ring slot. Reads and writes go straight to the player. */
    public interface SlotRef {
        String type();

        ItemStack get();

        void set(ItemStack stack);
    }

    public interface Provider {
        /** Every Curios slot this player has, grouped by type. Throws if Curios's API isn't what we expect. */
        List<SlotRef> slots(ServerPlayer player) throws ReflectiveOperationException;
    }

    private static Provider provider;

    public static void setProvider(Provider provider) {
        CuriosAccess.provider = provider;
    }

    public static boolean available() {
        return provider != null;
    }

    public static List<SlotRef> slots(ServerPlayer player) throws ReflectiveOperationException {
        if (provider == null) return List.of();
        return provider.slots(player);
    }
}
