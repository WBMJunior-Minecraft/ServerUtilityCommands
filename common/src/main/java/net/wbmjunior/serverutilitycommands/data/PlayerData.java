package net.wbmjunior.serverutilitycommands.data;

import java.util.LinkedHashMap;
import java.util.Map;

/** Everything the mod remembers about one player. */
public final class PlayerData {
    private LinkedHashMap<String, StoredLocation> homes = new LinkedHashMap<>();
    private StoredLocation back;
    private boolean socialSpy;

    public Map<String, StoredLocation> homes() {
        if (homes == null) homes = new LinkedHashMap<>();
        return homes;
    }

    public StoredLocation back() {
        return back;
    }

    public void setBack(StoredLocation back) {
        this.back = back;
    }

    public boolean socialSpy() {
        return socialSpy;
    }

    public void setSocialSpy(boolean socialSpy) {
        this.socialSpy = socialSpy;
    }
}
