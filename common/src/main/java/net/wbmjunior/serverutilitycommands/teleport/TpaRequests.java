package net.wbmjunior.serverutilitycommands.teleport;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.wbmjunior.serverutilitycommands.util.Messages;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Pending /tpa and /tpahere requests. Each player can have one outgoing request. */
public final class TpaRequests {
    /** 60 seconds, in ticks. TODO: move to the config file once it exists. */
    public static final int TIMEOUT_TICKS = 20 * 60;

    /**
     * @param here true for /tpahere: the target comes to the requester.
     */
    public record Request(UUID requester, UUID target, boolean here, long expiresAtTick) {}

    // Keyed by requester, kept in insertion order so the newest request is last.
    private static final Map<UUID, Request> BY_REQUESTER = new LinkedHashMap<>();

    private TpaRequests() {}

    public static void add(MinecraftServer server, ServerPlayer requester, ServerPlayer target, boolean here) {
        BY_REQUESTER.remove(requester.getUUID());
        BY_REQUESTER.put(requester.getUUID(), new Request(requester.getUUID(), target.getUUID(), here,
                server.getTickCount() + TIMEOUT_TICKS));
    }

    public static Request outgoing(UUID requester) {
        return BY_REQUESTER.get(requester);
    }

    /** Requests sent to this player, oldest first. */
    public static List<Request> incoming(UUID target) {
        List<Request> result = new ArrayList<>();
        for (Request request : BY_REQUESTER.values()) {
            if (request.target().equals(target)) result.add(request);
        }
        return result;
    }

    /** The request this player sent to target, or the newest one sent to target if from is null. */
    public static Request find(UUID target, UUID from) {
        if (from != null) {
            Request request = BY_REQUESTER.get(from);
            return request != null && request.target().equals(target) ? request : null;
        }
        List<Request> incoming = incoming(target);
        return incoming.isEmpty() ? null : incoming.get(incoming.size() - 1);
    }

    public static void remove(Request request) {
        BY_REQUESTER.remove(request.requester(), request);
    }

    public static void clear() {
        BY_REQUESTER.clear();
    }

    public static void tick(MinecraftServer server) {
        if (BY_REQUESTER.isEmpty()) return;
        long now = server.getTickCount();
        // An explicit iterator, so removing while looping can't throw (the old version crashed the server here).
        Iterator<Request> it = BY_REQUESTER.values().iterator();
        while (it.hasNext()) {
            Request request = it.next();
            ServerPlayer requester = server.getPlayerList().getPlayer(request.requester());
            ServerPlayer target = server.getPlayerList().getPlayer(request.target());
            boolean someoneLeft = requester == null || target == null;
            if (request.expiresAtTick() > now && !someoneLeft) continue;

            it.remove();
            if (requester != null) {
                requester.sendSystemMessage(someoneLeft
                        ? Messages.error("Your teleport request was canceled because the other player left")
                        : Messages.error("Your teleport request to %s expired", target.getName().getString()));
            }
            if (target != null && !someoneLeft) {
                target.sendSystemMessage(Messages.info("The teleport request from %s expired", requester.getName().getString()));
            }
        }
    }
}
