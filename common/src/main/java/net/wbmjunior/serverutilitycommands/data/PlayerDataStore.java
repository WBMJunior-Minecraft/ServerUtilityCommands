package net.wbmjunior.serverutilitycommands.data;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.wbmjunior.serverutilitycommands.ServerUtilityCommands;
import net.wbmjunior.serverutilitycommands.util.JsonFiles;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Stores one small JSON file per player in world/serverutilitycommands/players/.
 * Files are written right away, which keeps data safe without hooking into world saving on either loader.
 */
public final class PlayerDataStore {
    private static final Map<UUID, PlayerData> CACHE = new HashMap<>();
    private static Path directory;

    private PlayerDataStore() {}

    public static void open(MinecraftServer server) {
        CACHE.clear();
        directory = server.getWorldPath(LevelResource.ROOT).resolve(ServerUtilityCommands.MOD_ID).resolve("players");
    }

    public static void close() {
        CACHE.clear();
        directory = null;
    }

    public static PlayerData get(UUID player) {
        return CACHE.computeIfAbsent(player,
                id -> JsonFiles.read(directory == null ? null : file(id), PlayerData.class, PlayerData::new));
    }

    public static void save(UUID player) {
        PlayerData data = CACHE.get(player);
        if (data != null && directory != null) JsonFiles.write(file(player), data);
    }

    private static Path file(UUID player) {
        return directory.resolve(player + ".json");
    }
}
