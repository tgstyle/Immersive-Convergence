package com.immersiveconvergence.common.blocks.metal.barrel.logic;

import com.immersiveconvergence.api.block.Enums.IOSideConfig;
import com.immersiveconvergence.common.blocks.metal.barrel.BarrelOpenBlock;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.registration.ICBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import java.util.Objects;
import javax.annotation.Nonnull;

public class BarrelOpenBlockEntity extends BarrelCommonBlockEntity {
    public static final String NO_GAS_KEY = "chat.immersiveconvergence.info.noGasAllowed";

    public BarrelOpenBlockEntity(BlockPos pos, BlockState state) { super(Objects.requireNonNull(ICBlockEntities.BARREL_OPEN).get(), pos, state, ICCommonConfig.barrelOpenTankSize); }

    @Override protected int transferSpeed() { return ICCommonConfig.barrelOpenTransferSpeed; }

    @Override public void tickServer() {
        super.tickServer();
        Level world = getLevelNonnull();
        if (tank.getFluidAmount() >= tank.getCapacity() || world.random.nextInt(20) != 0) { return; }
        FluidStack fs = tank.getFluid();
        if (!fs.isEmpty() && fs.getFluid() != Fluids.WATER) { return; }
        float temp = world.getBiome(worldPosition).value().getBaseTemperature();
        if (world.isRainingAt(worldPosition.above()) && world.canSeeSky(worldPosition.above()) && temp > 0.05F && temp < 2.0F) { tank.fill(new FluidStack(Fluids.WATER, world.isThundering() ? 200 : 100), IFluidHandler.FluidAction.EXECUTE); }
        else if (temp >= 2.0F) { tank.drain(Math.min(100, tank.getFluidAmount()), IFluidHandler.FluidAction.EXECUTE); }
    }

    @Override protected boolean isFluidValid(@Nonnull FluidStack fluid) { return !fluid.isEmpty() && fluid.getFluid().getFluidType().getDensity(fluid) >= 0; }

    @Override public boolean interact(@Nonnull Direction side, @Nonnull Player player, @Nonnull InteractionHand hand, @Nonnull ItemStack heldItem, float hitX, float hitY, float hitZ) {
        FluidStack contained = FluidUtil.getFluidContained(heldItem).orElse(FluidStack.EMPTY);
        if (!contained.isEmpty() && !isFluidValid(contained)) {
            if (!getLevelNonnull().isClientSide) { player.displayClientMessage(Component.translatable(NO_GAS_KEY), false); }
            return true;
        }
        return super.interact(side, player, hand, heldItem, hitX, hitY, hitZ);
    }

    @Override protected boolean canConfigureSide(Direction side) { return side != Direction.UP; }

    @Override protected void updateState() {
        if (level == null || level.isClientSide) { return; }
        BlockState current = getBlockState();
        BlockState newState = current.setValue(BarrelOpenBlock.BOTTOM_CONFIG, sideConfig.getOrDefault(Direction.DOWN, IOSideConfig.OUTPUT));
        if (!current.equals(newState)) { level.setBlock(getBlockPos(), newState, 3); }
    }
}
