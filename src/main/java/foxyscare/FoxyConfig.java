package foxyscare;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class FoxyConfig {
    public static boolean enabled = true;
    public static long oneInChance = 100_000L;

    private static final Path PATH =
            FabricLoader.getInstance().getConfigDir().resolve("foxy-jumpscare.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void load() {
        if (!Files.exists(PATH)) {
            save();
            return;
        }
        try {
            JsonObject obj = GSON.fromJson(Files.readString(PATH), JsonObject.class);
            if (obj.has("enabled")) enabled = obj.get("enabled").getAsBoolean();
            if (obj.has("oneInChance")) oneInChance = Math.max(1, obj.get("oneInChance").getAsLong());
        } catch (Exception e) {
            System.err.println("[FoxyScare] Failed to load config, using defaults: " + e);
        }
    }

    public static void save() {
        JsonObject obj = new JsonObject();
        obj.addProperty("enabled", enabled);
        obj.addProperty("oneInChance", oneInChance);
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(obj));
        } catch (Exception e) {
            System.err.println("[FoxyScare] Failed to save config: " + e);
        }
    }
}
