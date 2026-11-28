package com.immersiveconvergence.common.blocks.tileentities;

import com.immersiveconvergence.api.util.ICFluidTank;
import com.immersiveconvergence.core.config.ICCommonConfig;

public class TileEntityBarrelMetal extends TileEntityBarrelSteel {
    private static int tankSize() { return ICCommonConfig.Blocks.barrels.barrel_metal_tankSize; }

    @Override public void createTank() { tank = new ICFluidTank(tankSize(), this); }

    @Override protected int transferSpeed() { return ICCommonConfig.Blocks.barrels.barrel_metal_transferSpeed; }
}
