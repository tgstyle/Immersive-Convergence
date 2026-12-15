package com.immersiveconvergence.core.config;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.particles.ParticleSettings;

import net.minecraftforge.common.config.Config;

@SuppressWarnings("unused") @Config(modid = ImmersiveConvergence.MODID, name = "immersiveconvergence_client") public class ICClientConfig {
    public static Rendering rendering = new Rendering();
    public static Particles particles = new Particles();
    public static Jei jei = new Jei();
    public static Manual manual = new Manual();

    public static class Rendering {
        @Config.Comment("Disables most lighting code for models rendered dynamically (TESR). May improve FPS. Affects various multiblocks [Default=false]") public boolean disableFancyTESR = false;
    }

    public static class Particles {
        @Config.Comment("Should smoke particles collide with blocks instead of drifting through them [Default=false]") public boolean collide = false;
        @Config.Comment("How strongly the tinted smoke from boilers, turbines, coke ovens and solar melters rises [Default=0.7]") public double colored_smoke_height = ParticleSettings.COLORED_SMOKE_HEIGHT_DEFAULT;
        @Config.Comment("Height scale for the cooling tower's smoke. 1.0 is the shipped height [Default=1.0]") public double custom_smoke_height = 1.0;
    }

    public static class Jei {
        @Config.Comment("Show the multiblocks of Immersive Engineering, Immersive Petroleum, Immersive Technology and Immersive Fabrication in JEI's ingredient list, drawn as their assembled models. Their recipe pages and the machine icons on those pages stay either way [Default=true]") public boolean showMultiblockItems = true;
    }

    public static class Manual {
        @Config.Comment("Use the Immersive Convergence manual even when Immersive Engineering is loaded. Immersive Engineering's own manual keeps every entry either way [Default=false]") @Config.RequiresMcRestart public boolean useOwnBookWithIE = false;
    }
}
