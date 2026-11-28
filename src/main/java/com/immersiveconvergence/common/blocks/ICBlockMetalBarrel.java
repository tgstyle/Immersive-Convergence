package com.immersiveconvergence.common.blocks;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.block.ICBlockTileProvider;
import com.immersiveconvergence.api.block.ICItemBlockBase;
import com.immersiveconvergence.api.block.ICProperties;
import com.immersiveconvergence.common.ICBlockContext;
import com.immersiveconvergence.common.blocks.tileentities.TileEntityBarrelCreative;
import com.immersiveconvergence.common.blocks.tileentities.TileEntityBarrelMetal;
import com.immersiveconvergence.common.blocks.tileentities.TileEntityBarrelOpen;
import com.immersiveconvergence.common.blocks.tileentities.TileEntityBarrelSteel;
import com.immersiveconvergence.common.blocks.types.ICBlockType_MetalBarrel;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import javax.annotation.Nonnull;

public class ICBlockMetalBarrel extends ICBlockTileProvider<ICBlockType_MetalBarrel> {
    public ICBlockMetalBarrel() {
        super(ICBlockContext.CONTEXT, "metal_barrel", Material.IRON, PropertyEnum.create("type", ICBlockType_MetalBarrel.class, ICBlockType_MetalBarrel::enabled), ICItemBlockBase.class, ICProperties.SIDECONFIG[0], ICProperties.SIDECONFIG[1]);
        this.setHardness(3.0F);
        this.setResistance(15.0F);
        lightOpacity = 0;
        this.setAllNotNormalBlock();
    }

    @Override protected EnumFacing getDefaultFacing() { return EnumFacing.UP; }

    @Override public boolean useCustomStateMapper() { return true; }

    @Override @Nonnull public String getCustomStateMapping(int meta, boolean itemBlock) { return ICMods.immersiveFabrication() ? "ifab" : "standard"; }

    @Override public boolean allowHammerHarvest(IBlockState state) { return true; }

    @Override public boolean canITBlockBePlaced(World world, BlockPos pos, IBlockState newState, EnumFacing side, float hitX, float hitY, float hitZ, EntityPlayer player, ItemStack stack) { return stack.getMetadata() < enumValues.length && enumValues[stack.getMetadata()].enabled(); }

    @Override public TileEntity createBasicTE(World worldIn, ICBlockType_MetalBarrel type) {
        switch (type) {
            case BARREL: { return new TileEntityBarrelCreative(); }
            case BARREL_OPEN: { return new TileEntityBarrelOpen(); }
            case BARREL_STEEL: { return new TileEntityBarrelSteel(); }
            case BARREL_METAL: { return new TileEntityBarrelMetal(); }
        }
        return null;
    }
}
