package com.immersiveconvergence.api.worldgen;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public final class ICOres {
    private static final List<ICOreSet> SETS = new ArrayList<>();

    private ICOres() {}

    public static void register(String modId, ICOreSettings settings, ICOreVein... veins) { SETS.add(new ICOreSet(modId, settings, List.of(veins))); }

    public static List<ICOreSet> sets() { return SETS; }

    @Nullable
    public static ICOreSet forMod(String modId) {
        for (ICOreSet set : SETS) {
            if (set.modId().equals(modId)) { return set; }
        }
        return null;
    }

    public record ICOreSet(String modId, ICOreSettings settings, List<ICOreVein> veins) {}
}
