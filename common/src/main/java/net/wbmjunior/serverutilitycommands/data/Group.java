package net.wbmjunior.serverutilitycommands.data;

import java.util.Map;
import java.util.TreeMap;

/**
 * A named set of players an operator made with /group, like "red" or "helpers". Members are kept
 * by UUID with their last known name, so a group still works while its members are offline.
 * Stored in server.json.
 */
public final class Group {
    /** UUID to name. */
    private TreeMap<String, String> members = new TreeMap<>();
    private long createdAt;
    private String createdBy;

    public Group() {}

    public Group(long createdAt, String createdBy) {
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }

    public Map<String, String> members() {
        if (members == null) members = new TreeMap<>();
        return members;
    }

    public long createdAt() {
        return createdAt;
    }

    public String createdBy() {
        return createdBy == null ? "" : createdBy;
    }
}
