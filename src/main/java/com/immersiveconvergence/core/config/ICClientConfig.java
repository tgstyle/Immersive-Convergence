package com.immersiveconvergence.core.config;

import com.immersiveconvergence.core.lib.ICLib;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@EventBusSubscriber(modid = ICLib.MODID) public class ICClientConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue DISABLE_FANCY_TESR;
    public static final ModConfigSpec.BooleanValue USE_OWN_BOOK_WITH_IE;
    public static boolean disableFancyTESR = false;
    public static boolean useOwnBookWithIE = false;

    static {
        BUILDER.comment("Rendering settings shared by every mod built on Immersive Convergence").push("rendering");
        DISABLE_FANCY_TESR = BUILDER
                .comment("Disables most lighting code for models rendered dynamically (TESR). May improve FPS. Affects various multiblocks.")
                .define("disable_fancy_tesr", false);
        BUILDER.pop();
        BUILDER.push("manual");
        USE_OWN_BOOK_WITH_IE = BUILDER
                .worldRestart()
                .comment("Use the Immersive Convergence manual even when Immersive Engineering is loaded. Immersive Engineering's own manual keeps every entry either way")
                .define("use_own_book_with_ie", false);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    @SubscribeEvent public static void onConfig(final ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) { return; }
        disableFancyTESR = DISABLE_FANCY_TESR.get();
        useOwnBookWithIE = USE_OWN_BOOK_WITH_IE.get();
    }
}
