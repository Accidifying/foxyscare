package foxyscare;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;

public class FoxyScareMod implements ClientModInitializer {

    public static final String MOD_ID = "foxyscare";
    private static final Identifier HUD_ID = Identifier.of(MOD_ID, "jumpscare");
    private static final Identifier FOXY_TEX = Identifier.of(MOD_ID, "foxy");

    private static final int TICKS_PER_ROLL = 20;   // 20 ticks = 1 second
    private static final int SCARE_TICKS = 12;      // ~0.6 seconds on screen

    private int rollTicks = 0;
    private int scareTicks = 0;
    private boolean textureLoaded = false;
    private int imgW = 1;
    private int imgH = 1;

    @Override
    public void onInitializeClient() {
        FoxyConfig.load();
        loadFoxyTexture();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (scareTicks > 0) scareTicks--;
            if (!FoxyConfig.enabled || client.player == null) return;

            if (++rollTicks >= TICKS_PER_ROLL) {
                rollTicks = 0;
                if (ThreadLocalRandom.current().nextLong(FoxyConfig.oneInChance) == 0) {
                    scareTicks = SCARE_TICKS;
                }
            }
        });

        // API name may differ slightly in your Fabric API version
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, HUD_ID, (ctx, tickDelta) -> {
            if (scareTicks <= 0) return;

            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();

            ctx.fill(0, 0, w, h, 0xFF000000);
            if (textureLoaded) {
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FOXY_TEX, 0, 0, 0f, 0f, w, h, imgW, imgH);
            }
        });
    }

    /** Loads config/foxyscare/foxy.png if you've put one there. */
    private void loadFoxyTexture() {
        Path imagePath = FabricLoader.getInstance().getConfigDir()
                .resolve(MOD_ID).resolve("foxy.png");
        if (!Files.exists(imagePath)) {
            System.out.println("[FoxyScare] No image at " + imagePath + ", showing black screen only.");
            return;
        }
        try (InputStream in = Files.newInputStream(imagePath)) {
            NativeImage image = NativeImage.read(in);
            NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> MOD_ID + ":foxy", image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(FOXY_TEX, tex);
            imgW = image.getWidth();
            imgH = image.getHeight();
            textureLoaded = true;
        } catch (Exception e) {
            System.err.println("[FoxyScare] Failed to load foxy.png: " + e);
        }
    }
}
