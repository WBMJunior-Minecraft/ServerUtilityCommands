package net.wbmjunior.serverutilitycommands.data;

import java.util.Map;
import java.util.TreeMap;

/** Server-wide data: the /spawn point and warps. Saved in world/serverutilitycommands/server.json. */
public final class ServerData {
    private StoredLocation spawn;
    private TreeMap<String, StoredLocation> warps = new TreeMap<>();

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
}
