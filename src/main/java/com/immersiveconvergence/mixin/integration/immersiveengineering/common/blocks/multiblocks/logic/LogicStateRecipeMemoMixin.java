package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.multiblocks.logic;

import com.immersiveconvergence.core.integration.immersiveengineering.IERecipeMissMemo;
import com.immersiveconvergence.core.integration.immersiveengineering.IRecipeMissMemoHolder;

import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.FermenterLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.MetalPressLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.RefineryLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.SqueezerLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.arcfurnace.ArcFurnaceLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.bottling_machine.BottlingMachineLogic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({ArcFurnaceLogic.State.class, SqueezerLogic.State.class, FermenterLogic.State.class, RefineryLogic.State.class, MetalPressLogic.State.class, BottlingMachineLogic.State.class}) public abstract class LogicStateRecipeMemoMixin implements IRecipeMissMemoHolder {
    @Unique private final IERecipeMissMemo ic$recipeMemo = new IERecipeMissMemo();

    @Override public IERecipeMissMemo ic$recipeMemo() { return ic$recipeMemo; }
}
