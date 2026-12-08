package com.garube.extractiveindustries.compat.guideme;

import com.garube.extractiveindustries.ExtractiveIndustries;
import guideme.Guide;
import guideme.GuidesCommon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

/**
 * Isolated GuideME integration wrapper.
 * GuideME classes inside {@link Impl} are only classloaded when GuideME is present at runtime.
 */
public final class EiGuideCompat {
    public static final String MOD_ID = "guideme";
    public static final ResourceLocation GUIDE_ID = ExtractiveIndustries.id("guide");

    private EiGuideCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static void init() {
        if (isLoaded()) {
            Impl.init();
        }
    }

    public static boolean openGuide(Player player) {
        if (!isLoaded()) {
            return false;
        }
        Impl.openGuide(player);
        return true;
    }

    public static boolean isGuideRegistered() {
        return isLoaded() && Impl.isGuideRegistered();
    }

    private static final class Impl {
        private static Guide guide;

        private static void init() {
            if (guide == null) {
                guide = Guide.builder(GUIDE_ID)
                        .folder("guidebook")
                        .build();
            }
        }

        private static void openGuide(Player player) {
            GuidesCommon.openGuide(player, GUIDE_ID);
        }

        private static boolean isGuideRegistered() {
            Guide registered = guideme.Guides.getById(GUIDE_ID);
            return registered != null && "guidebook".equals(registered.getContentRootFolder());
        }
    }
}
