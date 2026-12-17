package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.ImmersiveConvergence;

import com.google.common.collect.ImmutableMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.datafix.FixTypes;
import net.minecraft.util.datafix.IFixableData;
import net.minecraftforge.common.util.ModFixs;
import net.minecraftforge.fml.common.FMLCommonHandler;
import javax.annotation.Nonnull;
import java.util.Map;

public final class ICTileRemaps implements IFixableData {
    private static final int VERSION = 1;
    private static final Map<ResourceLocation, String> RENAMES = ImmutableMap.of(
            new ResourceLocation("immersivetech", "BarrelCreative"), new ResourceLocation(ImmersiveConvergence.MODID, "BarrelCreative").toString(),
            new ResourceLocation("immersivetech", "BarrelOpen"), new ResourceLocation(ImmersiveConvergence.MODID, "BarrelOpen").toString(),
            new ResourceLocation("immersivetech", "BarrelSteel"), new ResourceLocation(ImmersiveConvergence.MODID, "BarrelSteel").toString());

    private ICTileRemaps() {}

    public static void register() {
        ModFixs fixes = FMLCommonHandler.instance().getDataFixer().init(ImmersiveConvergence.MODID, VERSION);
        fixes.registerFix(FixTypes.BLOCK_ENTITY, new ICTileRemaps());
    }

    @Override public int getFixVersion() { return VERSION; }

    @Override @Nonnull public NBTTagCompound fixTagCompound(@Nonnull NBTTagCompound compound) {
        String renamed = RENAMES.get(new ResourceLocation(compound.getString("id")));
        if (renamed != null) { compound.setString("id", renamed); }
        return compound;
    }
}
