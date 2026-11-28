package com.immersiveconvergence.common.blocks.metal.barrel.logic;

import com.immersiveconvergence.api.block.BlockInterfaces;
import com.immersiveconvergence.api.block.OSDBlockEntity;
import com.immersiveconvergence.api.fluid.IICFluidPipe;
import com.immersiveconvergence.api.multiblock.util.DirectionUtils;
import com.immersiveconvergence.api.multiblock.util.SafeChunkUtils;
import com.immersiveconvergence.api.util.ICFluidUtils;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.registration.ICBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BarrelCreativeBlockEntity extends OSDBlockEntity implements BlockInterfaces.IBlockEntityDrop, BlockInterfaces.IPlayerInteraction {
    private FluidStack selectedFluid = FluidStack.EMPTY;
    private final LazyOptional<IFluidHandler> fluidHandler = LazyOptional.of(() -> new IFluidHandler() {
        @Override public int getTanks() { return 1; }

        @Override @Nonnull public FluidStack getFluidInTank(int tank) { return selectedFluid.isEmpty() ? FluidStack.EMPTY : new FluidStack(selectedFluid, Integer.MAX_VALUE); }

        @Override public int getTankCapacity(int tank) { return Integer.MAX_VALUE; }

        @Override public boolean isFluidValid(int tank, @Nonnull FluidStack stack) { return false; }

        @Override public int fill(FluidStack resource, FluidAction action) { return 0; }

        @Override @Nonnull public FluidStack drain(FluidStack resource, FluidAction action) {
            if (selectedFluid.isEmpty() || !selectedFluid.isFluidEqual(resource)) { return FluidStack.EMPTY; }
            if (action.execute()) { acceptedAmount += resource.getAmount(); }
            return ICFluidUtils.copyFluidStackWithAmount(selectedFluid, resource.getAmount(), true);
        }

        @Override @Nonnull public FluidStack drain(int maxDrain, FluidAction action) {
            if (selectedFluid.isEmpty()) { return FluidStack.EMPTY; }
            if (action.execute()) { acceptedAmount += maxDrain; }
            return ICFluidUtils.copyFluidStackWithAmount(selectedFluid, maxDrain, true);
        }
    });

    public BarrelCreativeBlockEntity(BlockPos pos, BlockState state) { super(Objects.requireNonNull(ICBlockEntities.BARREL_CREATIVE).get(), pos, state); }

    @Override public void tickServer() {
        super.tickServer();
        if (selectedFluid.isEmpty()) { return; }
        Level world = getLevelNonnull();
        for (Direction face : DirectionUtils.VALUES) {
            BlockPos target = worldPosition.relative(face);
            BlockEntity tile = SafeChunkUtils.getExistingBlockEntity(world, target);
            IFluidHandler output = (tile != null ? tile.getCapability(ForgeCapabilities.FLUID_HANDLER, face.getOpposite()) : FluidUtil.getFluidHandler(world, target, face.getOpposite())).resolve().orElse(null);
            if (output == null) { continue; }
            FluidStack toOffer = ICFluidUtils.copyFluidStackWithAmount(selectedFluid, ICCommonConfig.barrelCreativeOutputAmount, true);
            if (IICFluidPipe.is(tile)) { IICFluidPipe.markPressurized(toOffer); }
            int accepted = output.fill(toOffer, FluidAction.SIMULATE);
            if (accepted <= 0) { continue; }
            acceptedAmount += output.fill(ICFluidUtils.copyFluidStackWithAmount(toOffer, accepted), FluidAction.EXECUTE);
        }
    }

    @Override public void readCustomNBT(@Nonnull CompoundTag nbt, boolean descPacket) {
        super.readCustomNBT(nbt, descPacket);
        FluidStack loaded = nbt.contains("SelectedFluid") ? FluidStack.loadFluidStackFromNBT(nbt.getCompound("SelectedFluid")) : FluidStack.EMPTY;
        selectedFluid = loaded == null ? FluidStack.EMPTY : loaded;
    }

    @Override public void writeCustomNBT(@Nonnull CompoundTag nbt, boolean descPacket) {
        super.writeCustomNBT(nbt, descPacket);
        if (!selectedFluid.isEmpty()) { nbt.put("SelectedFluid", selectedFluid.writeToNBT(new CompoundTag())); }
    }

    @Override @Nonnull public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) { return fluidHandler.cast(); }
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        fluidHandler.invalidate();
    }

    @Override public boolean interact(@Nonnull Direction side, @Nonnull Player player, @Nonnull InteractionHand hand, @Nonnull ItemStack heldItem, float hitX, float hitY, float hitZ) {
        FluidStack contained = FluidUtil.getFluidContained(heldItem).orElse(FluidStack.EMPTY);
        if (!contained.isEmpty()) {
            setOutputFluid(contained);
            Level world = getLevelNonnull();
            if (!world.isClientSide) {
                SoundEvent sound = contained.getFluid().getFluidType().getSound(player, world, worldPosition, SoundActions.BUCKET_EMPTY);
                world.playSound(null, worldPosition, sound == null ? SoundEvents.BUCKET_EMPTY : sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return true;
        }
        if (player.isShiftKeyDown()) {
            setOutputFluid(FluidStack.EMPTY);
            return true;
        }
        return FluidUtil.interactWithFluidHandler(player, hand, fluidHandler.orElseThrow(IllegalStateException::new));
    }

    @Override public Component[] getOverlayText(@Nonnull Player player, @Nonnull HitResult rtr, boolean hammer) {
        if (rtr.getType() == HitResult.Type.MISS) { return null; }
        requestOverlaySync();
        if (selectedFluid.isEmpty()) { return new Component[]{Component.translatable(BarrelCommonBlockEntity.EMPTY_KEY)}; }
        return new Component[]{Component.translatable(BarrelCommonBlockEntity.OVERLAY_KEY, selectedFluid.getDisplayName(), formattedAmount())};
    }

    @Override public void getBlockEntityDrop(@Nonnull LootContext context, @Nonnull Consumer<ItemStack> drop) {
        ItemStack stack = new ItemStack(getBlockState().getBlock(), 1);
        if (!selectedFluid.isEmpty()) { stack.getOrCreateTag().put("SelectedFluid", selectedFluid.writeToNBT(new CompoundTag())); }
        drop.accept(stack);
    }

    @Override public void onBEPlaced(BlockPlaceContext ctx) {
        CompoundTag tag = ctx.getItemInHand().getTag();
        if (tag != null && tag.contains("SelectedFluid")) { setOutputFluid(FluidStack.loadFluidStackFromNBT(tag.getCompound("SelectedFluid"))); }
    }

    public void setOutputFluid(@Nullable FluidStack fluidStack) {
        FluidStack next = fluidStack == null || fluidStack.isEmpty() ? FluidStack.EMPTY : ICFluidUtils.copyFluidStackWithAmount(fluidStack, 1, true);
        if (next.isFluidStackIdentical(selectedFluid)) { return; }
        selectedFluid = next;
        if (level == null) { return; }
        setChanged();
        markContainingBlockForUpdate(null);
    }
}
