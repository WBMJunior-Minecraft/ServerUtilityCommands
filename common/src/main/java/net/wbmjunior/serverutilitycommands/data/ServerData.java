package net.wbmjunior.serverutilitycommands.data;

import java.util.Map;
import java.util.TreeMap;

/** Server-wide data: the /spawn point, warps and mutes. Saved in world/serverutilitycommands/server.json. */
public final class ServerData {
    private StoredLocation spawn;
    private TreeMap<String, StoredLocation> warps = new TreeMap<>();
    /** Keyed by player UUID. */
    private TreeMap<String, Mute> mutes = new TreeMap<>();

    public StoredLocation spawn() {
        return spawn;
    }

    public void setSpawn(StoredLocation spawn) {
        this.spawn = spawn;
    }

    public Map<String, StoredLocation> warps() {
        if (warps == null) warps = new TreeMap<>();
        return warps;
    }

    public Map<String, Mute> mutes() {
        if (mutes == null) mutes = new TreeMap<>();
        return mutes;
    }
}
