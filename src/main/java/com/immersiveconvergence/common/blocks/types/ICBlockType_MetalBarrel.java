package com.immersiveconvergence.common.blocks.types;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.block.ICBlockBase;
import com.immersiveconvergence.core.config.ICCommonConfig;

public enum ICBlockType_MetalBarrel implements ICBlockBase.IBlockEnum {
    BARREL,
    BARREL_OPEN,
    BARREL_STEEL,
    BARREL_METAL;

    public boolean enabled() {
        switch (this) {
            case BARREL: { return ICMods.paired() || ICCommonConfig.Blocks.barrels.barrel_creative_enable; }
            case BARREL_OPEN: { return ICMods.paired() || ICCommonConfig.Blocks.barrels.barrel_open_enable; }
            case BARREL_STEEL: { return ICMods.paired() || ICCommonConfig.Blocks.barrels.barrel_steel_enable; }
            default: { return ICCommonConfig.Blocks.barrels.barrel_metal_registration.registers(); }
        }
    }

    public static boolean anyEnabled() {
        for (ICBlockType_MetalBarrel type : values()) { if (type.enabled()) { return true; } }
        return false;
    }

    @Override public boolean listForCreative() { return enabled(); }
}
