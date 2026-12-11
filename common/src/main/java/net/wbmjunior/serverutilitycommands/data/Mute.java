package net.wbmjunior.serverutilitycommands.data;

/**
 * One mute. until is a time in milliseconds since 1970, or 0 for a mute with no end.
 * Stored in server.json, so mutes last through restarts.
 */
public record Mute(String name, long since, long until, String reason, String by) {
    public boolean permanent() {
        return until <= 0;
    }

    public boolean expired(long now) {
        return !permanent() && now >= until;
    }
}
