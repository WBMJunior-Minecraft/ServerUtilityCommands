package net.wbmjunior.serverutilitycommands.gui.screen;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.wbmjunior.serverutilitycommands.data.ServerDataStore;
import net.wbmjunior.serverutilitycommands.data.StoredLocation;
import net.wbmjunior.serverutilitycommands.gui.Gui;
import net.wbmjunior.serverutilitycommands.gui.Icon;
import net.wbmjunior.serverutilitycommands.teleport.Teleports;
import net.wbmjunior.serverutilitycommands.util.Messages;

import java.util.Map;

/** Every warp. Left click teleports there; shift-click deletes it after a confirmation in chat. */
public final class WarpListGui extends Gui {
    public static final int BACK = 45;

    public WarpListGui(ServerPlayer viewer) {
        super(viewer, 6);
    }

    @Override
    protected Component title() {
        return Component.literal("Warps");
    }

    @Override
    protected void draw() {
        int slot = 0;
        for (Map.Entry<String, StoredLocation> warp : ServerDataStore.get().warps().entrySet()) {
            if (slot >= 45) break;
            String name = warp.getKey();
            StoredLocation at = warp.getValue();
            set(slot++, Icon.of(Items.ENDER_PEARL, name).line(at.describe()).blank()
                    .hint("Click to teleport").hint("Shift-click to delete"), c -> {
                if (c.shift()) {
                    Screens.suggest(viewer, "delete warp " + name, "/delwarp " + name);
                } else if (Teleports.teleport(viewer.createCommandSourceStack(), viewer, at, "Warp " + name)) {
                    viewer.closeContainer();
                    viewer.sendSystemMessage(Messages.success("Teleported to warp %s", name));
                }
            });
        }
        if (slot == 0) set(22, Icon.of(Items.MAP, "No warps yet").line("Stand somewhere and use /setwarp <name>"));
        for (int s = 45; s < 54; s++) set(s, Screens.filler());
        set(BACK, Screens.back(), c -> show(new AdminHome(viewer)));
    }
}
