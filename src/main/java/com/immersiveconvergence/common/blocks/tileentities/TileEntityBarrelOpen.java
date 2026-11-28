package com.immersiveconvergence.common.blocks.tileentities;

import com.immersiveconvergence.api.ICLib;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IPlayerInteraction;
import com.immersiveconvergence.api.util.ICFluidTank;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.core.config.ICCommonConfig;

import javax.annotation.Nonnull;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

public class TileEntityBarrelOpen extends TileEntityBarrelSteel implements IPlayerInteraction {
    private static final Random RANDOM = new Random();

    private static int tankSize() { return ICCommonConfig.Blocks.barrels.barrel_open_tankSize; }

    @Override protected int transferSpeed() { return ICCommonConfig.Blocks.barrels.barrel_open_transferSpeed; }

    public TileEntityBarrelOpen() {}

    @Override public void createTank() { tank = new ICFluidTank(tankSize(), this); }

    @Override public void update() {
        super.update();
        if (world.isRemote) { return; }
        if (tank.getFluidAmount() < tank.getCapacity() && RANDOM.nextInt(20) == 0) {
            if (tank.getFluid() == null || tank.getFluid().getFluid() == FluidRegistry.WATER) {
                float temp = world.getBiome(pos).getDefaultTemperature();
                if (world.isRainingAt(pos.up()) && world.canSeeSky(pos.up()) && temp > 0.05F && temp < 2.0F) {
                    int amount = world.isThundering() ? 200 : 100;
                    tank.fill(new FluidStack(FluidRegistry.WATER, amount), true);
                }
                else if (temp >= 2.0F) { tank.drain(Math.min(100, tank.getFluidAmount()), true); }
            }
        }
    }

    @Override public boolean toggleSide(int side, @Nonnull EntityPlayer p) { return side == 0 && super.toggleSide(side, p); }

    @Override public boolean isFluidInvalid(FluidStack fluid) { return super.isFluidInvalid(fluid) || fluid.getFluid().isGaseous(fluid); }

    @Override public boolean interact(@Nonnull EnumFacing side, @Nonnull EntityPlayer player, @Nonnull EnumHand hand, @Nonnull ItemStack heldItem, float hitX, float hitY, float hitZ) {
        FluidStack fluid = FluidUtil.getFluidContained(heldItem);
        if (fluid != null && isFluidInvalid(fluid)) {
            ICUtils.sendServerNoSpamMessages(player, new TextComponentTranslation(ICLib.CHAT_INFO + "noGasAllowed"));
            return true;
        }
        return FluidUtil.interactWithFluidHandler(player, hand, tank);
    }
}
