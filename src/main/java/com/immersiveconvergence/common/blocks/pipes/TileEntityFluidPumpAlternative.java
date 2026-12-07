package com.immersiveconvergence.common.blocks.pipes;

import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.fluid.ICFluidAreaScan;
import com.immersiveconvergence.api.fluid.ICFluidBlocks;
import com.immersiveconvergence.api.fluid.ICFluidSplit;
import com.immersiveconvergence.api.fluid.ICPipes;
import com.immersiveconvergence.api.fluid.IICFluidPipe;

import com.immersiveconvergence.api.ICLib;
import com.immersiveconvergence.api.fluid.IICPipe;
import javax.annotation.Nonnull;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.fluid.IFluidPipe;
import blusunrize.immersiveengineering.common.Config.IEConfig;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.*;
import blusunrize.immersiveengineering.common.util.EnergyHelper.IIEInternalFluxHandler;
import blusunrize.immersiveengineering.common.util.Utils;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class TileEntityFluidPumpAlternative extends blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPump implements ITickable, IBlockBounds, IHasDummyBlocks, IConfigurableSides, IFluidPipe, IIEInternalFluxHandler, IBlockOverlayText, IPlayerInteraction {

    boolean checkingArea = false;
    boolean fillFirstMode = true;
    final ICFluidAreaScan scan = new ICFluidAreaScan();
    int rsPower = 0;

    @Override public void readCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        fillFirstMode = nbt.getBoolean("fillfirstmode");
        checkingArea = nbt.getBoolean("checkingArea");
        List<BlockPos> openRead = new ArrayList<>();
        List<BlockPos> closedRead = new ArrayList<>();
        List<BlockPos> checkedRead = new ArrayList<>();
        int closedSize = nbt.getInteger("closedListSize");
        for (int i = 0; i < closedSize; i++) { closedRead.add(new BlockPos(nbt.getInteger("closedX" + i), nbt.getInteger("closedY" + i), nbt.getInteger("closedZ" + i))); }
        int openSize = nbt.getInteger("openListSize");
        for (int i = 0; i < openSize; i++) { openRead.add(new BlockPos(nbt.getInteger("openX" + i), nbt.getInteger("openY" + i), nbt.getInteger("openZ" + i))); }
        int checkedSize = nbt.getInteger("checkedListSize");
        for (int i = 0; i < checkedSize; i++) { checkedRead.add(new BlockPos(nbt.getInteger("checkedX" + i), nbt.getInteger("checkedY" + i), nbt.getInteger("checkedZ" + i))); }
        scan.restore(openRead, closedRead, checkedRead, nbt.hasKey("searchFluid") ? FluidRegistry.getFluid(nbt.getString("searchFluid")) : null);
        super.readCustomNBT(nbt, descPacket);
    }

    @Override public void writeCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        nbt.setBoolean("fillfirstmode", fillFirstMode);
        nbt.setBoolean("checkingArea", checkingArea);
        Fluid searched = scan.fluid();
        if (searched != null) { nbt.setString("searchFluid", searched.getName()); }
        List<BlockPos> closedWrite = scan.closed();
        nbt.setInteger("closedListSize", closedWrite.size());
        for (int i = 0; i < closedWrite.size(); i++) {
            nbt.setInteger("closedX" + i, closedWrite.get(i).getX());
            nbt.setInteger("closedY" + i, closedWrite.get(i).getY());
            nbt.setInteger("closedZ" + i, closedWrite.get(i).getZ());
        }
        nbt.setInteger("openListSize", scan.open().size());
        int openIndex = 0;
        for (BlockPos p : scan.open()) {
            nbt.setInteger("openX" + openIndex, p.getX());
            nbt.setInteger("openY" + openIndex, p.getY());
            nbt.setInteger("openZ" + openIndex, p.getZ());
            openIndex++;
        }
        nbt.setInteger("checkedListSize", scan.done().size());
        int checkedIndex = 0;
        for (BlockPos p : scan.done()) {
            nbt.setInteger("checkedX" + checkedIndex, p.getX());
            nbt.setInteger("checkedY" + checkedIndex, p.getY());
            nbt.setInteger("checkedZ" + checkedIndex, p.getZ());
            checkedIndex++;
        }
        super.writeCustomNBT(nbt, descPacket);
    }

    @SuppressWarnings("ConstantConditions") @Override public void update() {
        ApiUtils.checkForNeedlessTicking(this);
        if (dummy || world.isRemote) { return; }
        if (world.getTotalWorldTime() % 20 == 0) { rsPower = getRSPower(getPos()); }
        if (tank.getFluidAmount() > 0) {
            assert tank.getFluid() != null;
            int i = outputFluid(tank.getFluid(), false);
            tank.drain(i, true);
        }
        if (rsPower > 0 || getRSPower(getPos().add(0, 1, 0)) > 0) {
            boolean hasInput = false;
            for (EnumFacing f : EnumFacing.values()) { if (sideConfig[f.ordinal()] != 1) { hasInput = true; break; } }
            if (!hasInput) { return; }
            for (EnumFacing f : EnumFacing.values()) {
                if (sideConfig[f.ordinal()] != 0) { continue; }
                BlockPos output = getPos().offset(f);
                TileEntity tile = Utils.getExistingTileEntity(world, output);
                if (tile != null && tile.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) {
                    IFluidHandler handler = tile.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
                    if (handler == null) { continue; }
                    drainFromTank(handler);
                }
                else if (world.getTotalWorldTime() % 20 == ((getPos().getX() ^ getPos().getZ()) & 19) && world.getBlockState(getPos().offset(f)).getBlock() == Blocks.WATER && IEConfig.Machines.pump_infiniteWater && tank.fill(new FluidStack(FluidRegistry.WATER, 1000), false) == 1000 && this.energyStorage.extractEnergy(IEConfig.Machines.pump_consumption, true) >= IEConfig.Machines.pump_consumption) {
                    int connectedSources = 0;
                    for (EnumFacing f2 : EnumFacing.HORIZONTALS) {
                        IBlockState waterState = world.getBlockState(getPos().offset(f).offset(f2));
                        if (waterState.getBlock() == Blocks.WATER && Blocks.WATER.getMetaFromState(waterState) == 0) { connectedSources++; }
                    }
                    if (connectedSources > 1) {
                        this.energyStorage.extractEnergy(IEConfig.Machines.pump_consumption, false);
                        this.tank.fill(new FluidStack(FluidRegistry.WATER, 1000), true);
                    }
                }
            }
            if (world.getTotalWorldTime() % 40 == (((getPos().getX() ^ getPos().getZ())) % 40 + 40) % 40) {
                BlockPos target = scan.target();
                if (target == null) { prepareAreaCheck(); }
                else {
                    FluidStack fs = ICFluidBlocks.drain(world, target, false);
                    if (fs == null) { scan.dropTarget(); }
                    else {
                        FluidStack fsCopy = fs.copy();
                        IICFluidPipe.stripPressure(fsCopy);
                        if (tank.fill(fsCopy, false) == fs.amount && this.energyStorage.extractEnergy(IEConfig.Machines.pump_consumption, true) >= IEConfig.Machines.pump_consumption) {
                            this.energyStorage.extractEnergy(IEConfig.Machines.pump_consumption, false);
                            fs = ICFluidBlocks.drain(world, target, true);
                            if (IEConfig.Machines.pump_placeCobble && placeCobble) { world.setBlockState(target, Blocks.COBBLESTONE.getDefaultState()); }
                            IICFluidPipe.stripPressure(fs);
                            this.tank.fill(fs, true);
                            scan.dropTarget();
                        }
                    }
                }
            }
        }
        if (checkingArea) { checkAreaTick(); }
    }

    public int getRSPower(BlockPos position) {
        int toReturn = 0;
        for (EnumFacing directions : EnumFacing.values()) { toReturn = Math.max(world.getRedstonePower(position.offset(directions, -1), directions), toReturn); }
        return toReturn;
    }

    public boolean canPressurize() {
        boolean hasTank = false;
        for (EnumFacing f : EnumFacing.values()) {
            if (sideConfig[f.ordinal()] != 1) { continue; }
            TileEntity tile = Utils.getExistingTileEntity(world, getPos().offset(f));
            if (tile == null || !tile.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) { continue; }
            hasTank = true;
        }
        if (hasTank) { return true; }
        return energyStorage.extractEnergy(IEConfig.Machines.pump_consumption_accelerate, true) >= IEConfig.Machines.pump_consumption_accelerate;
    }

    public void drainFromTank(IFluidHandler handler) {
        boolean usePressurized = canPressurize();
        int maxDrain = ICPipes.getTransferableAmount(usePressurized);
        FluidStack drain;
        int drainedAmount;
        if (!fillFirstMode) {
            drain = handler.drain(maxDrain, false);
            if (drain == null || drain.amount <= 0) { return; }
            int out = this.outputFluid(drain, false);
            handler.drain(out, true);
            drainedAmount = out;
        }
        else {
            drain = handler.drain(Math.min(tank.getCapacity() - tank.getFluidAmount(), maxDrain), false);
            if (drain == null || drain.amount <= 0 || !tank.canFillFluidType(drain)) { return; }
            FluidStack drainCopy = drain.copy();
            IICFluidPipe.stripPressure(drainCopy);
            drainedAmount = tank.fill(drainCopy, true);
            handler.drain(drainedAmount, true);
        }
        if (usePressurized) { energyStorage.extractEnergy(IEConfig.Machines.pump_consumption_accelerate, false); }
        energyStorage.extractEnergy((int)(drainedAmount / 1000f * IEConfig.Machines.pump_consumption), false);
    }

    public void prepareAreaCheck() {
        scan.clear();
        for (EnumFacing f : EnumFacing.values()) {
            if (sideConfig[f.ordinal()] == 0) {
                scan.seed(getPos().offset(f));
                checkingArea = true;
            }
        }
    }

    public void checkAreaTick() { checkingArea = scan.step(world, f -> f != FluidRegistry.WATER || !IEConfig.Machines.pump_infiniteWater); }

    public int outputFluid(@Nonnull FluidStack fs, boolean simulate) {
        if (fs.amount <= 0) { return 0; }
        int accelPower = IEConfig.Machines.pump_consumption_accelerate;
        IFluidHandler[] handlers = new IFluidHandler[6];
        TileEntity[] tiles = new TileEntity[6];
        int[] room = new int[6];
        for (EnumFacing f : EnumFacing.values()) {
            if (sideConfig[f.ordinal()] != 1) { continue; }
            TileEntity tile = Utils.getExistingTileEntity(world, getPos().offset(f));
            IFluidHandler handler = tile == null || !tile.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite()) ? null : tile.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
            if (handler == null) { continue; }
            int i = f.ordinal();
            handlers[i] = handler;
            tiles[i] = tile;
            room[i] = handler.fill(ICFluidSplit.shipment(fs, fs.amount, tile instanceof IICPipe && energyStorage.extractEnergy(accelPower, true) >= accelPower), false);
        }
        return ICFluidSplit.byRoom(fs.amount, room, 6, (i, share) -> {
            boolean push = tiles[i] instanceof IICPipe && energyStorage.extractEnergy(accelPower, true) >= accelPower;
            if (push) { energyStorage.extractEnergy(accelPower, false); }
            return handlers[i].fill(ICFluidSplit.shipment(fs, share, push), !simulate);
        });
    }

    public void flipFillMode(EntityPlayer player) {
        fillFirstMode = !fillFirstMode;
        ICUtils.sendServerNoSpamMessages(player, new TextComponentTranslation(ICLib.CHAT_INFO + (fillFirstMode ? "fluidPump.fillFirst" : "fluidPump.pushOnly")));
    }

    public TileEntityFluidPumpAlternative master() {
        if (!dummy) { return this; }
        TileEntity te = Utils.getExistingTileEntity(world, pos.down());
        return te instanceof TileEntityFluidPumpAlternative ? (TileEntityFluidPumpAlternative)te : null;
    }

    @Override public boolean interact(@Nonnull EnumFacing side, @Nonnull EntityPlayer player, @Nonnull EnumHand hand, @Nonnull ItemStack heldItem, float hitX, float hitY, float hitZ) {
        if (!Utils.isWirecutter(heldItem)) { return false; }
        TileEntityFluidPumpAlternative master = master();
        if (master == null) { return false; }
        master.flipFillMode(player);
        return true;
    }
}
