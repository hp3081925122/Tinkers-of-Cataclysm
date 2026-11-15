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
    private static final ResourceLocation SOUL_ACCENT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/the_incinerator/soul_accent");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "dynamic/the_incinerator/glow");

    private static volatile boolean ready;

    private TheIncineratorRuntimeTextures() {
    }

    public static ResourceLocation getTintableTexture() {
        return ready ? TINTABLE_TEXTURE : SOURCE_TEXTURE;
    }

    public static ResourceLocation getAccentTexture(boolean soulResonance) {
        if (!ready) {
            return SOURCE_TEXTURE;
        }
        return soulResonance ? SOUL_ACCENT_TEXTURE : ACCENT_TEXTURE;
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
            NativeImage soulAccentLayer = new NativeImage(width, height, false);
            NativeImage glowLayer = new NativeImage(width, height, false);
            boolean transferred = false;
            try {
                tintableLayer.fillRect(0, 0, width, height, 0);
                accentLayer.fillRect(0, 0, width, height, 0);
                soulAccentLayer.fillRect(0, 0, width, height, 0);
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

                        boolean isGripUv = x < 12 && y >= 54 && y < 70;
                        boolean isPommelBaseUv = x >= 49 && x < 69 && y >= 53 && y < 60;

                        if (blue > green) {
                            int metalLum = Mth.clamp(Math.round(76.0F + ((red - 12.0F) / 103.0F) * 164.0F), 76, 240);
                            int neutral = (alpha << 24) | (metalLum << 16) | (metalLum << 8) | metalLum;
                            tintableLayer.setPixelRGBA(x, y, neutral);
                        } else if (isGripUv || isPommelBaseUv) {
                            float rawLum = 0.299F * red + 0.587F * green + 0.114F * blue;
                            int handleLum = Mth.clamp(Math.round(108.0F + ((rawLum - 80.0F) / 150.0F) * 140.0F), 108, 248);
                            int neutral = (alpha << 24) | (handleLum << 16) | (handleLum << 8) | handleLum;
                            tintableLayer.setPixelRGBA(x, y, neutral);
                        } else {
                            accentLayer.setPixelRGBA(x, y, sourcePixel);
                            soulAccentLayer.setPixelRGBA(x, y, toSoulFlamePixel(alpha, green));

                            if (green >= 210) {
                                int glowLum = green >= 230 ? 255 : 210;
                                int glowNeutral = (alpha << 24) | (glowLum << 16) | (glowLum << 8) | glowLum;
                                glowLayer.setPixelRGBA(x, y, glowNeutral);
                            }
                        }
                    }
                }

                textureManager.register(TINTABLE_TEXTURE, new DynamicTexture(tintableLayer));
                textureManager.register(ACCENT_TEXTURE, new DynamicTexture(accentLayer));
                textureManager.register(SOUL_ACCENT_TEXTURE, new DynamicTexture(soulAccentLayer));
                textureManager.register(GLOW_TEXTURE, new DynamicTexture(glowLayer));
                transferred = true;
                ready = true;
            } finally {
                if (!transferred) {
                    tintableLayer.close();
                    accentLayer.close();
                    soulAccentLayer.close();
                    glowLayer.close();
                }
            }
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Failed to create runtime incinerator textures", exception);
        }
    }

    private static int toSoulFlamePixel(int alpha, int green) {
        if (green >= 230) {
            return packRgba(alpha, 214, 250, 255);
        }
        if (green >= 200) {
            return packRgba(alpha, 110, 231, 255);
        }
        if (green >= 100) {
            return packRgba(alpha, 34, 184, 230);
        }
        return packRgba(alpha, 14, 90, 122);
    }

    private static int packRgba(int alpha, int red, int green, int blue) {
        return ((alpha & 0xFF) << 24) | ((blue & 0xFF) << 16) | ((green & 0xFF) << 8) | (red & 0xFF);
    }

    private static NativeImage readImage(Resource resource) throws IOException {
        try (InputStream input = resource.open()) {
            return NativeImage.read(input);
        }
    }
}
