package com.immersiveconvergence.api;

import com.immersiveconvergence.core.config.ICCommonConfig;

import net.minecraftforge.fml.common.Loader;

public final class ICMods {
    public static final String IMMERSIVE_ENGINEERING = "immersiveengineering";
    public static final String IMMERSIVE_PETROLEUM = "immersivepetroleum";
    public static final String IMMERSIVE_FABRICATION = "immersivefabrication";
    public static final String IMMERSIVE_TECHNOLOGY = "immersivetech";

    private ICMods() {}

    private static boolean immersiveEngineering;
    private static boolean immersivePetroleum;
    private static boolean immersiveFabrication;
    private static boolean paired;
    private static boolean ieContent;
    private static boolean initialized;

    public static void init(boolean disableImmersiveEngineering) {
        immersiveEngineering = !disableImmersiveEngineering && Loader.isModLoaded(IMMERSIVE_ENGINEERING);
        immersivePetroleum = immersiveEngineering && Loader.isModLoaded(IMMERSIVE_PETROLEUM);
        immersiveFabrication = Loader.isModLoaded(IMMERSIVE_FABRICATION);
        paired = immersiveFabrication || Loader.isModLoaded(IMMERSIVE_TECHNOLOGY);
        ieContent = immersiveEngineering || immersiveFabrication;
        initialized = true;
    }

    private static void ensureInitialized() { if (!initialized) { init(ICCommonConfig.experimental.disableImmersiveEngineering); } }

    public static boolean immersiveEngineering() { ensureInitialized(); return immersiveEngineering; }

    public static boolean ieContent() { ensureInitialized(); return ieContent; }

    public static boolean immersivePetroleum() { ensureInitialized(); return immersivePetroleum; }

    public static boolean immersiveFabrication() { ensureInitialized(); return immersiveFabrication; }

    public static boolean paired() { ensureInitialized(); return paired; }

    public static String pairedNames() {
        ensureInitialized();
        if (immersiveFabrication && Loader.isModLoaded(IMMERSIVE_TECHNOLOGY)) { return "Immersive Technology and Immersive Fabrication"; }
        return immersiveFabrication ? "Immersive Fabrication" : "Immersive Technology";
    }
}
