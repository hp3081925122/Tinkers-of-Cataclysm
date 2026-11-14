package org.hp.tinkers_of_cataclysm.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public final class LaserGatlingRuntimeTextures {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation SOURCE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("cataclysm", "textures/item/laser_gatling.png");
    private static final ResourceLocation SOURCE_GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("cataclysm", "textures/item/laser_gatling_layer.png");

    private static final ResourceLocation TINTABLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/laser_gatling/tintable");
    private static final ResourceLocation RED_ACCENT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/laser_gatling/red_accent");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/laser_gatling/glow");

    private static volatile boolean ready;

    private LaserGatlingRuntimeTextures() {
    }

    public static ResourceLocation getTintableTexture() {
        return ready ? TINTABLE_TEXTURE : SOURCE_TEXTURE;
    }

    public static ResourceLocation getRedAccentTexture() {
        return ready ? RED_ACCENT_TEXTURE : SOURCE_GLOW_TEXTURE;
    }

    public static ResourceLocation getGlowTexture() {
        return ready ? GLOW_TEXTURE : SOURCE_GLOW_TEXTURE;
    }

    public static void initialize() {
        reload(Minecraft.getInstance().getResourceManager());
    }

    public static void reload(ResourceManager resourceManager) {
        ready = false;
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Optional<Resource> sourceResource = resourceManager.getResource(SOURCE_TEXTURE);
        Optional<Resource> glowResource = resourceManager.getResource(SOURCE_GLOW_TEXTURE);
        if (sourceResource.isEmpty() || glowResource.isEmpty()) {
            LOGGER.error("Cataclysm laser gatling textures are unavailable");
            return;
        }

        try (NativeImage sourceImage = readImage(sourceResource.get());
             NativeImage glowImage = readImage(glowResource.get())) {
            int width = sourceImage.getWidth();
            int height = sourceImage.getHeight();
            if (glowImage.getWidth() != width || glowImage.getHeight() != height) {
                LOGGER.error("Mismatched Cataclysm laser gatling texture dimensions: {}x{} vs {}x{}",
                        width, height, glowImage.getWidth(), glowImage.getHeight());
                return;
            }

            NativeImage tintableLayer = new NativeImage(width, height, false);
            NativeImage redAccentLayer = new NativeImage(width, height, false);
            NativeImage glowCopy = new NativeImage(width, height, false);
            boolean transferred = false;
            try {
                tintableLayer.fillRect(0, 0, width, height, 0);
                redAccentLayer.fillRect(0, 0, width, height, 0);
                glowCopy.fillRect(0, 0, width, height, 0);

                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int sourcePixel = sourceImage.getPixelRGBA(x, y);
                        int glowPixel = glowImage.getPixelRGBA(x, y);
                        glowCopy.setPixelRGBA(x, y, glowPixel);

                        if ((glowPixel >>> 24) != 0) {
                            redAccentLayer.setPixelRGBA(x, y, sourcePixel);
                        } else if ((sourcePixel >>> 24) != 0) {
                            int alpha = (sourcePixel >>> 24) & 0xFF;
                            int c0 = sourcePixel & 0xFF;
                            int c1 = (sourcePixel >>> 8) & 0xFF;
                            int c2 = (sourcePixel >>> 16) & 0xFF;
                            int lum = Math.max(c0, Math.max(c1, c2));
                            int neutralPixel = (alpha << 24) | (lum << 16) | (lum << 8) | lum;
                            tintableLayer.setPixelRGBA(x, y, neutralPixel);
                        }
                    }
                }

                textureManager.register(TINTABLE_TEXTURE, new DynamicTexture(tintableLayer));
                textureManager.register(RED_ACCENT_TEXTURE, new DynamicTexture(redAccentLayer));
                textureManager.register(GLOW_TEXTURE, new DynamicTexture(glowCopy));
                transferred = true;
                ready = true;
            } finally {
                if (!transferred) {
                    tintableLayer.close();
                    redAccentLayer.close();
                    glowCopy.close();
                }
            }
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Failed to create runtime laser gatling textures", exception);
        }
    }

    private static NativeImage readImage(Resource resource) throws IOException {
        try (InputStream input = resource.open()) {
            return NativeImage.read(input);
        }
    }
}
