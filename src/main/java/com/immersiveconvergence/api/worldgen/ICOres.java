package com.immersiveconvergence.api.worldgen;

import com.immersiveconvergence.common.worldgen.ICOreGenerator;
import com.immersiveconvergence.common.worldgen.ICOreSet;

public final class ICOres {

    private ICOres() {}

    public static void register(String modId, ICOreSettings settings, ICOreVein... veins) { ICOreGenerator.INSTANCE.add(new ICOreSet(modId, settings, veins)); }
}
