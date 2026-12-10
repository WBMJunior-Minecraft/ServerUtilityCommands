package net.wbmjunior.serverutilitycommands.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * A menu drawn as a chest full of buttons. It runs only on the server, so players don't need the mod:
 * every vanilla client can show a chest. Subclasses fill the slots in {@link #draw()}.
 */
public abstract class Gui {
    /** What a click on a button does. */
    @FunctionalInterface
    public interface Action {
        void run(Click click);
    }

    /** How the button was clicked. */
    public record Click(ServerPlayer viewer, boolean right, boolean shift) {}

    protected final ServerPlayer viewer;
    private final int rows;
    private final SimpleContainer container;
    private final Map<Integer, Action> actions = new HashMap<>();

    protected Gui(ServerPlayer viewer, int rows) {
        this.viewer = viewer;
        this.rows = rows;
        this.container = new SimpleContainer(rows * 9);
    }

    protected abstract Component title();

    /** Puts every button in place. Called when the menu opens, after clicks and once a second. */
    protected abstract void draw();

    public void open() {
        redraw();
        viewer.openMenu(new SimpleMenuProvider((id, inventory, player) -> new GuiMenu(this, id, inventory), title()));
    }

    /** Opens another menu in this one's place. */
    protected void show(Gui next) {
        next.open();
    }

    protected void close() {
        viewer.closeContainer();
    }

    public void redraw() {
        actions.clear();
        container.clearContent();
        draw();
    }

    protected void set(int slot, ItemStack icon, Action action) {
        container.setItem(slot, icon);
        if (action != null) actions.put(slot, action);
    }

    protected void set(int slot, Icon icon, Action action) {
        set(slot, icon.build(), action);
    }

    protected void set(int slot, Icon icon) {
        set(slot, icon.build(), null);
    }

    int rows() {
        return rows;
    }

    SimpleContainer container() {
        return container;
    }

    /** @return true if the slot had a button */
    boolean click(int slot, boolean right, boolean shift) {
        Action action = actions.get(slot);
        if (action == null) return false;
        action.run(new Click(viewer, right, shift));
        // The action may have opened another menu or closed this one.
        if (viewer.containerMenu instanceof GuiMenu menu && menu.gui() == this) redraw();
        return true;
    }
}
