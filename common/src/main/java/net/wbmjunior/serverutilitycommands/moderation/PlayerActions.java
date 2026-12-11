package net.wbmjunior.serverutilitycommands.moderation;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.data.Mute;
import net.wbmjunior.serverutilitycommands.data.PlayerData;
import net.wbmjunior.serverutilitycommands.data.PlayerDataStore;
import net.wbmjunior.serverutilitycommands.data.Warning;
import net.wbmjunior.serverutilitycommands.player.Afk;
import net.wbmjunior.serverutilitycommands.util.Durations;
import net.wbmjunior.serverutilitycommands.util.Messages;

import java.util.UUID;

/**
 * Player management steps shared by the commands and the /admin menus, so both behave the same way
 * and tell the same people.
 */
public final class PlayerActions {
    private PlayerActions() {}

    /** Who did something, for records and messages. */
    public static String actor(CommandSourceStack source) {
        return source.getTextName();
    }

    /**
     * @param millis how long, or 0 for no end
     * @param target the player if they're online, so they can be told
     */
    public static Mute mute(CommandSourceStack source, UUID id, String name, long millis, String reason, ServerPlayer target) {
        long now = System.currentTimeMillis();
        Mute mute = new Mute(name, now, millis <= 0 ? 0 : now + millis, reason == null ? "" : reason, actor(source));
        Mutes.mute(id, mute);
        if (target != null) target.sendSystemMessage(Messages.error(Mutes.describeForPlayer(mute)));
        String why = mute.reason().isBlank() ? "" : " (" + mute.reason() + ")";
        source.sendSuccess(() -> Messages.success("Muted %s %s%s", name, Mutes.describeLength(mute), why), true);
        return mute;
    }

    public static boolean unmute(CommandSourceStack source, UUID id, String name, ServerPlayer target) {
        if (!Mutes.unmute(id)) {
            source.sendFailure(Messages.error("%s isn't muted", name));
            return false;
        }
        if (target != null) target.sendSystemMessage(Messages.success("You can chat again"));
        source.sendSuccess(() -> Messages.success("Unmuted %s", name), true);
        return true;
    }

    public static void warn(CommandSourceStack source, UUID id, String name, String reason, ServerPlayer target) {
        PlayerData data = PlayerDataStore.get(id);
        data.warnings().add(new Warning(System.currentTimeMillis(), reason, actor(source)));
        PlayerDataStore.save(id);
        int count = data.warnings().size();
        if (target != null) target.sendSystemMessage(Messages.error("You were warned: %s", reason));
        source.sendSuccess(() -> Messages.success("Warned %s (%d warning%s in total)", name, count, count == 1 ? "" : "s"), true);
    }

    public static void setFrozen(CommandSourceStack source, ServerPlayer target, boolean frozen) {
        Freeze.setFrozen(target, frozen);
        target.sendSystemMessage(frozen
                ? Messages.error("An operator froze you. You can't move until they unfreeze you")
                : Messages.success("You can move again"));
        source.sendSuccess(() -> Messages.success(frozen ? "Froze %s" : "Unfroze %s", target.getName().getString()), true);
    }

    public static void heal(ServerPlayer target) {
        target.setHealth(target.getMaxHealth());
        target.clearFire();
        target.setAirSupply(target.getMaxAirSupply());
    }

    public static void feed(ServerPlayer target) {
        target.getFoodData().setFoodLevel(20);
        target.getFoodData().setSaturation(20f);
    }

    /** @return whether the player can now fly */
    public static boolean toggleFly(ServerPlayer target) {
        boolean fly = !target.getAbilities().mayfly;
        target.getAbilities().mayfly = fly;
        if (!fly) target.getAbilities().flying = false;
        target.onUpdateAbilities();
        return fly;
    }

    /** @return whether the player is now invulnerable */
    public static boolean toggleGod(ServerPlayer target) {
        boolean god = !target.getAbilities().invulnerable;
        target.getAbilities().invulnerable = god;
        target.onUpdateAbilities();
        return god;
    }

    /** One line for menus and /whois, like "Muted for 9m (spam)". */
    public static String muteStatus(UUID id) {
        Mute mute = Mutes.get(id);
        if (mute == null) return "Not muted";
        String length = mute.permanent() ? "Muted with no end" : "Muted for " + Durations.format(mute.until() - System.currentTimeMillis());
        return mute.reason().isBlank() ? length : length + " (" + mute.reason() + ")";
    }

    public static String flags(ServerPlayer player) {
        StringBuilder out = new StringBuilder();
        if (Mutes.isMuted(player.getUUID())) out.append("Muted, ");
        if (Freeze.isFrozen(player)) out.append("Frozen, ");
        if (Vanish.isVanished(player)) out.append("Vanished, ");
        if (Afk.isAfk(player)) out.append("AFK, ");
        if (player.getAbilities().invulnerable && !player.isCreative() && !player.isSpectator()) out.append("God mode, ");
        return out.isEmpty() ? "" : out.substring(0, out.length() - 2);
    }
}
