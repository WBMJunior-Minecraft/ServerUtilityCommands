package net.wbmjunior.serverutilitycommands.data;

/** One warning given to a player. at is a time in milliseconds since 1970. */
public record Warning(long at, String reason, String by) {}
