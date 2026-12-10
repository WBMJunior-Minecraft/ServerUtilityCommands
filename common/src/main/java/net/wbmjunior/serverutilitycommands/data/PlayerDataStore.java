package net.wbmjunior.serverutilitycommands.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.wbmjunior.serverutilitycommands.ServerUtilityCommands;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Stores one small JSON file per player in world/serverutilitycommands/players/.
 * Files are written right away (through a temp file, so a crash can't leave half a file),
 * which keeps data safe without hooking into world saving on either loader.
 */
public final class PlayerDataStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, PlayerData> CACHE = new HashMap<>();
    private static Path directory;

    private PlayerDataStore() {}

    public static void open(MinecraftServer server) {
        CACHE.clear();
        directory = server.getWorldPath(LevelResource.ROOT).resolve(ServerUtilityCommands.MOD_ID).resolve("players");
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            ServerUtilityCommands.LOG.error("Could not create {}", directory, e);
        }
    }

    public static void close() {
        CACHE.clear();
        directory = null;
    }

    public static PlayerData get(UUID player) {
        return CACHE.computeIfAbsent(player, PlayerDataStore::load);
    }

    public static void save(UUID player) {
        PlayerData data = CACHE.get(player);
        if (data == null || directory == null) return;
        Path file = file(player);
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            GSON.toJson(data, writer);
        } catch (IOException e) {
            ServerUtilityCommands.LOG.error("Could not save data for {}", player, e);
            return;
        }
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e2) {
                ServerUtilityCommands.LOG.error("Could not save data for {}", player, e2);
            }
        }
    }

    private static PlayerData load(UUID player) {
        if (directory == null) return new PlayerData();
        Path file = file(player);
        if (!Files.exists(file)) return new PlayerData();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            PlayerData data = GSON.fromJson(reader, PlayerData.class);
            return data == null ? new PlayerData() : data;
        } catch (IOException | JsonParseException e) {
            ServerUtilityCommands.LOG.error("Could not read {}, starting fresh for this player", file, e);
            return new PlayerData();
        }
    }

    private static Path file(UUID player) {
        return directory.resolve(player + ".json");
    }
}
