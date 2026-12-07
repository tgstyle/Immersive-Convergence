package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.worldgen.ICOreGenerator;
import com.immersiveconvergence.common.worldgen.ICOreRetrogen;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.registry.GameRegistry;

public final class ICOreWorldGen {

    private ICOreWorldGen() {}

    public static void register() {
        GameRegistry.registerWorldGenerator(ICOreGenerator.INSTANCE, 0);
        MinecraftForge.EVENT_BUS.register(new ICOreRetrogen());
    }
}
