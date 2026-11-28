package com.immersiveconvergence.common.blocks.metal.barrel.logic;

import com.immersiveconvergence.api.block.BlockInterfaces;
import com.immersiveconvergence.api.block.Enums.IOSideConfig;
import com.immersiveconvergence.api.block.OSDBlockEntity;
import com.immersiveconvergence.api.multiblock.util.CapabilityUtils;
import com.immersiveconvergence.api.util.ICFluidUtils;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.util.MarkableFluidTank;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import java.util.EnumMap;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class BarrelCommonBlockEntity extends OSDBlockEntity implements BlockInterfaces.IPlayerInteraction, BlockInterfaces.IBlockEntityDrop, BlockInterfaces.IComparatorOverride, BlockInterfaces.IConfigurableSides {
    public static final String OVERLAY_KEY = "overlay.immersiveconvergence.osd.barrel.normal.firstline";
    public static final String EMPTY_KEY = "gui.immersiveconvergence.empty";
    public final MarkableFluidTank tank;
    public final EnumMap<Direction, IOSideConfig> sideConfig = new EnumMap<>(ImmutableMap.of(Direction.DOWN, IOSideConfig.OUTPUT, Direction.UP, IOSideConfig.INPUT));
    private static final Direction[] OUTPUT_FACES = {Direction.DOWN, Direction.UP};
    private final IFluidHandler nonsidedHandler = new SidedFluidHandler(this, null);
    private final IFluidHandler upHandler = new SidedFluidHandler(this, Direction.UP);
    private final IFluidHandler downHandler = new SidedFluidHandler(this, Direction.DOWN);
    private int sleep = 0;
    private boolean clientSyncPending;

    protected BarrelCommonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int tankSize) {
        super(type, pos, state);
        this.tank = new MarkableFluidTank(tankSize, v -> { setChanged(); clientSyncPending = true; });
    }

    protected abstract int transferSpeed();

    protected abstract boolean isFluidValid(@Nonnull FluidStack fluid);

    protected abstract boolean canConfigureSide(Direction side);

    protected abstract void updateState();

    @Override public IFluidTank[] getInternalTanks() { return new IFluidTank[]{tank}; }

    @Override public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) { ICUtils.addFutureServerTask(level, () -> { if (!isRemoved()) { getLevelNonnull().updateNeighborsAt(worldPosition, getBlockState().getBlock()); } }); }
    }

    @Override public void tickServer() {
        super.tickServer();
        flushClientSync();
        outputFluid();
    }

    private void flushClientSync() {
        if (!clientSyncPending || (getLevelNonnull().getGameTime() & 1L) != 0L) { return; }
        clientSyncPending = false;
        getLevelNonnull().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private void outputFluid() {
        for (Direction face : OUTPUT_FACES) {
            if (tank.getFluidAmount() <= 0 || sideConfig.get(face) != IOSideConfig.OUTPUT) { continue; }
            IFluidHandler output = CapabilityUtils.neighborFluid(getLevelNonnull(), worldPosition, face);
            if (output == null) { continue; }
            if (sleep > 0) { sleep--; continue; }
            FluidStack offer = ICFluidUtils.copyFluidStackWithAmount(tank.getFluid(), Math.min(transferSpeed(), tank.getFluidAmount()), false);
            int accepted = output.fill(ICFluidUtils.copyFluidStackWithAmount(offer, offer.getAmount(), true), IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) { sleep = 20; continue; }
            int filled = output.fill(ICFluidUtils.copyFluidStackWithAmount(offer, accepted, false), IFluidHandler.FluidAction.EXECUTE);
            acceptedAmount += filled;
            tank.drain(filled, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    @Override public void readCustomNBT(@Nonnull CompoundTag nbt, boolean descPacket) {
        super.readCustomNBT(nbt, descPacket);
        int[] sideCfgArray = nbt.getIntArray("sideConfig");
        sideConfig.put(Direction.DOWN, sideCfgArray.length >= 2 ? IOSideConfig.VALUES[sideCfgArray[0]] : IOSideConfig.NONE);
        sideConfig.put(Direction.UP, sideCfgArray.length >= 2 ? IOSideConfig.VALUES[sideCfgArray[1]] : IOSideConfig.INPUT);
        if (descPacket) { markContainingBlockForUpdate(null); }
        else { updateState(); }
    }

    @Override public void writeCustomNBT(@Nonnull CompoundTag nbt, boolean descPacket) {
        super.writeCustomNBT(nbt, descPacket);
        nbt.putIntArray("sideConfig", new int[]{sideConfig.get(Direction.DOWN).ordinal(), sideConfig.get(Direction.UP).ordinal()});
    }

    @Override protected void readRegistryNBT(@Nonnull CompoundTag nbt, @Nonnull HolderLookup.Provider registries) { readTank(nbt, registries); }

    @Override protected void writeRegistryNBT(@Nonnull CompoundTag nbt, @Nonnull HolderLookup.Provider registries) { writeTank(nbt, false, registries); }

    public void writeTank(CompoundTag nbt, boolean toItem, HolderLookup.Provider registries) {
        boolean write = tank.getFluidAmount() > 0;
        CompoundTag tankTag = tank.writeToNBT(registries, new CompoundTag());
        if (!toItem || write) { nbt.put("tank", tankTag); }
    }

    public void readTank(CompoundTag nbt, HolderLookup.Provider registries) { tank.readFromNBT(registries, nbt.getCompound("tank")); }

    @Nullable public IFluidHandler getFluidHandler(@Nullable Direction side) {
        if (side == null) { return nonsidedHandler; }
        if (side.getAxis() != Direction.Axis.Y) { return null; }
        return side == Direction.UP ? upHandler : downHandler;
    }

    @Override public boolean interact(@Nonnull Direction side, @Nonnull Player player, @Nonnull InteractionHand hand, @Nonnull ItemStack heldItem, float hitX, float hitY, float hitZ) { return FluidUtil.interactWithFluidHandler(player, hand, tank); }

    @Override public Component[] getOverlayText(@Nonnull Player player, @Nonnull HitResult rtr, boolean hammer) {
        if (rtr.getType() == HitResult.Type.MISS) { return null; }
        FluidStack fs = tank.getFluid();
        if (fs.isEmpty()) { return new Component[]{Component.translatable(EMPTY_KEY)}; }
        return new Component[]{Component.translatable(OVERLAY_KEY, fs.getHoverName(), fs.getAmount())};
    }

    @Override public int getComparatorInputOverride() { return (int)(15 * (tank.getFluidAmount() / (float)tank.getCapacity())); }

    @Override public void getBlockEntityDrop(@Nonnull LootContext context, @Nonnull Consumer<ItemStack> drop) {
        ItemStack stack = new ItemStack(getBlockState().getBlock(), 1);
        CompoundTag tag = new CompoundTag();
        writeTank(tag, true, context.getLevel().registryAccess());
        if (!tag.isEmpty()) { stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag)); }
        drop.accept(stack);
    }

    @Override public void onBEPlaced(BlockPlaceContext ctx) {
        CompoundTag tag = ctx.getItemInHand().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains("tank")) { readTank(tag, ctx.getLevel().registryAccess()); }
    }

    @Override @Nonnull public IOSideConfig getSideConfig(@Nonnull Direction side) { return sideConfig.getOrDefault(side, IOSideConfig.NONE); }

    @Override public boolean toggleSide(Direction side, @Nonnull Player p) {
        if (side.getAxis() != Direction.Axis.Y || !canConfigureSide(side)) { return false; }
        sideConfig.put(side, IOSideConfig.next(sideConfig.get(side)));
        setChanged();
        updateState();
        markContainingBlockForUpdate(null);
        return true;
    }

    public static class SidedFluidHandler implements IFluidHandler {
        private final BarrelCommonBlockEntity barrel;
        @Nullable private final Direction facing;

        public SidedFluidHandler(BarrelCommonBlockEntity barrel, @Nullable Direction facing) { this.barrel = barrel; this.facing = facing; }

        @Override public int getTanks() { return barrel.tank.getTanks(); }

        @Override @Nonnull public FluidStack getFluidInTank(int tank) { return barrel.tank.getFluidInTank(tank); }

        @Override public int getTankCapacity(int tank) { return barrel.tank.getTankCapacity(tank); }

        @Override public boolean isFluidValid(int tank, @Nonnull FluidStack stack) { return barrel.isFluidValid(stack); }

        @Override public int fill(FluidStack resource, @Nonnull FluidAction action) { return resource.isEmpty() || (facing != null && barrel.sideConfig.get(facing) != IOSideConfig.INPUT) || !barrel.isFluidValid(resource) ? 0 : barrel.tank.fill(resource, action); }

        @Override @Nonnull public FluidStack drain(FluidStack resource, @Nonnull FluidAction action) { return resource.isEmpty() || (facing != null && barrel.sideConfig.get(facing) != IOSideConfig.OUTPUT) ? FluidStack.EMPTY : barrel.tank.drain(resource, action); }

        @Override @Nonnull public FluidStack drain(int maxDrain, @Nonnull FluidAction action) { return facing != null && barrel.sideConfig.get(facing) != IOSideConfig.OUTPUT ? FluidStack.EMPTY : barrel.tank.drain(maxDrain, action); }
    }
}
