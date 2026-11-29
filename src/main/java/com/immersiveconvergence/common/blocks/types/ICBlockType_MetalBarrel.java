package com.immersiveconvergence.common.blocks.types;

import com.immersiveconvergence.api.block.ICBlockBase;
import com.immersiveconvergence.core.config.ICCommonConfig;

import net.minecraft.util.IStringSerializable;
import javax.annotation.Nonnull;
import java.util.Locale;

public enum ICBlockType_MetalBarrel implements IStringSerializable, ICBlockBase.IBlockEnum {
    BARREL,
    BARREL_OPEN,
    BARREL_STEEL,
    BARREL_METAL;

    @Override @Nonnull public String getName() { return this.toString().toLowerCase(Locale.ENGLISH); }

    @Override public int getMeta() { return ordinal(); }

    public boolean enabled() {
        switch (this) {
            case BARREL: { return ICCommonConfig.Blocks.barrels.barrel_creative_enable; }
            case BARREL_OPEN: { return ICCommonConfig.Blocks.barrels.barrel_open_enable; }
            case BARREL_STEEL: { return ICCommonConfig.Blocks.barrels.barrel_steel_enable; }
            default: { return ICCommonConfig.Blocks.barrels.barrel_metal_registration.registers(); }
        }
    }

    public static boolean anyEnabled() {
        for (ICBlockType_MetalBarrel type : values()) { if (type.enabled()) { return true; } }
        return false;
    }

    @Override public boolean listForCreative() { return enabled(); }
}
