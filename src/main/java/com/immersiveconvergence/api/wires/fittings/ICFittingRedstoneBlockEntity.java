package com.immersiveconvergence.api.wires.fittings;

import com.immersiveconvergence.api.wires.ICConnectionPoint;
import com.immersiveconvergence.api.wires.ICWires;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import javax.annotation.Nonnull;

@SuppressWarnings("unused") public abstract class ICFittingRedstoneBlockEntity extends ICConnectableBlockEntity {
    public ICFittingRedstoneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }

    @Override public boolean canConnect() { return true; }

    @Override protected void onNeighborBlockChange(BlockPos otherPos) {
        BlockState state = getBlockState();
        if (level != null && level.getBlockState(worldPosition.relative(state.getValue(BlockStateProperties.FACING).getOpposite())).isAir()) {
            Block.dropResources(state, level, worldPosition);
            level.removeBlock(worldPosition, false);
            return;
        }
        super.onNeighborBlockChange(otherPos);
    }

    public abstract void redstoneInput(byte[] signals, @Nonnull ICConnectionPoint cp);

    public abstract void redstoneChanged();

    protected int redstoneNetworkValue(int channel) { return ieWired() ? ICWires.redstoneValue(level, worldPosition, channel) : 0; }

    protected void updateRedstoneNetwork() { if (ieWired()) { ICWires.updateRedstoneValues(level, worldPosition); } }
}
