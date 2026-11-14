package org.hp.tinkers_of_cataclysm.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public final class TidalClawsRuntimeTextures {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation SOURCE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("cataclysm", "textures/item/tidal_claws.png");

    private static final ResourceLocation TINTABLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/tidal_claws/tintable");
    private static final ResourceLocation ACCENT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/tidal_claws/accent");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/tidal_claws/glow");

    private static volatile boolean ready;

    private TidalClawsRuntimeTextures() {
    }

    public static ResourceLocation getTintableTexture() {
        return ready ? TINTABLE_TEXTURE : SOURCE_TEXTURE;
    }

    public static ResourceLocation getAccentTexture() {
        return ready ? ACCENT_TEXTURE : SOURCE_TEXTURE;
    }

    public static ResourceLocation getGlowTexture() {
        return ready ? GLOW_TEXTURE : SOURCE_TEXTURE;
    }

    public static boolean isReady() {
        return ready;
    }

    public static void initialize() {
        reload(Minecraft.getInstance().getResourceManager());
    }

    public static void reload(ResourceManager resourceManager) {
        ready = false;
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Optional<Resource> sourceResource = resourceManager.getResource(SOURCE_TEXTURE);
        if (sourceResource.isEmpty()) {
            LOGGER.error("Cataclysm tidal claws texture is unavailable");
            return;
        }

        try (NativeImage sourceImage = readImage(sourceResource.get())) {
            int width = sourceImage.getWidth();
            int height = sourceImage.getHeight();

            NativeImage tintableLayer = new NativeImage(width, height, false);
            NativeImage accentLayer = new NativeImage(width, height, false);
            NativeImage glowLayer = new NativeImage(width, height, false);
            boolean transferred = false;
            try {
                tintableLayer.fillRect(0, 0, width, height, 0);
                accentLayer.fillRect(0, 0, width, height, 0);
                glowLayer.fillRect(0, 0, width, height, 0);

                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int sourcePixel = sourceImage.getPixelRGBA(x, y);
                        int alpha = (sourcePixel >>> 24) & 0xFF;
                        if (alpha == 0) {
                            continue;
                        }
                        int red = sourcePixel & 0xFF;
                        int green = (sourcePixel >>> 8) & 0xFF;
                        int blue = (sourcePixel >>> 16) & 0xFF;

                        if ((blue - green) >= 90) {
                            if (blue >= 240) {
                                glowLayer.setPixelRGBA(x, y, sourcePixel);
                            } else {
                                accentLayer.setPixelRGBA(x, y, sourcePixel);
                            }
                        } else {
                            int maxChannel = Math.max(red, Math.max(green, blue));
                            int lum = Mth.clamp(Math.round(92.0F + (maxChannel / 242.0F) * 163.0F), 92, 255);
                            int neutralPixel = (alpha << 24) | (lum << 16) | (lum << 8) | lum;
                            tintableLayer.setPixelRGBA(x, y, neutralPixel);
                        }
                    }
                }

                textureManager.register(TINTABLE_TEXTURE, new DynamicTexture(tintableLayer));
                textureManager.register(ACCENT_TEXTURE, new DynamicTexture(accentLayer));
                textureManager.register(GLOW_TEXTURE, new DynamicTexture(glowLayer));
                transferred = true;
                ready = true;
            } finally {
                if (!transferred) {
                    tintableLayer.close();
                    accentLayer.close();
                    glowLayer.close();
                }
            }
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Failed to create runtime tidal claws textures", exception);
        }
    }

    private static NativeImage readImage(Resource resource) throws IOException {
        try (InputStream input = resource.open()) {
            return NativeImage.read(input);
        }
    }
}
