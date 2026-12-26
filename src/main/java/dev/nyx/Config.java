package dev.nyx;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.MathHelper;

public final class Config {
    public boolean enabled = true, rainbow = false;
    public int mode = 0;
    public float hue = 0.8f, saturation = 0.7f, value = 1f;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nyxdlc.json");

    public int rgb() {
        float h = rainbow ? (System.currentTimeMillis() % 4000L) / 4000f : hue;
        return MathHelper.hsvToRgb(Math.min(h, 0.999f), saturation, value) & 0xFFFFFF;
    }

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Nyx] config load failed: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (IOException e) {
            System.err.println("[Nyx] config save failed: " + e);
        }
    }
}
