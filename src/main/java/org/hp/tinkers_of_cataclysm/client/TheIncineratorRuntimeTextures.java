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

public final class TheIncineratorRuntimeTextures {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation SOURCE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("cataclysm", "textures/item/the_incinerator.png");

    private static final ResourceLocation TINTABLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/the_incinerator/tintable");
    private static final ResourceLocation ACCENT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/the_incinerator/accent");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/the_incinerator/glow");

    private static volatile boolean ready;

    private TheIncineratorRuntimeTextures() {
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
            LOGGER.error("Cataclysm the incinerator texture is unavailable");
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

                        boolean isPommelCageUv = x >= 45 && x < 65 && y >= 35 && y < 45;
                        boolean isPommelCoreUv = x >= 44 && x < 64 && y >= 24 && y < 34;

                        if (blue > green) {
                            if (isPommelCageUv) {
                                int cageLum = Mth.clamp(Math.round(112.0F + (red / 62.0F) * 96.0F), 112, 208);
                                int neutral = (alpha << 24) | (cageLum << 16) | (cageLum << 8) | cageLum;
                                tintableLayer.setPixelRGBA(x, y, neutral);
                            } else {
                                accentLayer.setPixelRGBA(x, y, sourcePixel);
                            }
                        } else {
                            float rawLum = 0.299F * red + 0.587F * green + 0.114F * blue;
                            int lum = Mth.clamp(Math.round(104.0F + ((rawLum - 80.0F) / 150.0F) * 151.0F), 104, 255);
                            int neutral = (alpha << 24) | (lum << 16) | (lum << 8) | lum;
                            tintableLayer.setPixelRGBA(x, y, neutral);

                            if (green >= 230 || (isPommelCoreUv && green >= 210)) {
                                int glowLum = green >= 230 ? 255 : 210;
                                int glowNeutral = (alpha << 24) | (glowLum << 16) | (glowLum << 8) | glowLum;
                                glowLayer.setPixelRGBA(x, y, glowNeutral);
                            }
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
            LOGGER.error("Failed to create runtime incinerator textures", exception);
        }
    }

    private static NativeImage readImage(Resource resource) throws IOException {
        try (InputStream input = resource.open()) {
            return NativeImage.read(input);
        }
    }
}
