package net.wbmjunior.serverutilitycommands.data;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.wbmjunior.serverutilitycommands.ServerUtilityCommands;
import net.wbmjunior.serverutilitycommands.util.JsonFiles;

import java.nio.file.Path;

public final class ServerDataStore {
    private static ServerData data = new ServerData();
    private static Path file;

    private ServerDataStore() {}

    public static void open(MinecraftServer server) {
        file = server.getWorldPath(LevelResource.ROOT).resolve(ServerUtilityCommands.MOD_ID).resolve("server.json");
        data = JsonFiles.read(file, ServerData.class, ServerData::new);
    }

    public static void close() {
        data = new ServerData();
        file = null;
    }

    public static ServerData get() {
        return data;
    }

    public static void save() {
        JsonFiles.write(file, data);
    }
}
