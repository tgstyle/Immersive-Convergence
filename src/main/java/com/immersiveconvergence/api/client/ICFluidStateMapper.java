package com.immersiveconvergence.api.client;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;

@SideOnly(Side.CLIENT) public final class ICFluidStateMapper extends StateMapperBase implements ItemMeshDefinition {
    private final ModelResourceLocation location;

    public ICFluidStateMapper(String modid, Fluid fluid) { this.location = new ModelResourceLocation(modid + ":fluid_block", fluid.getName()); }

    public static void register(String modid, Block block, Fluid fluid) {
        ICFluidStateMapper mapper = new ICFluidStateMapper(modid, fluid);
        Item item = Item.getItemFromBlock(block);
        if (item != Items.AIR) {
            ModelLoader.registerItemVariants(item);
            ModelLoader.setCustomMeshDefinition(item, mapper);
        }
        ModelLoader.setCustomStateMapper(block, mapper);
    }

    @Override @Nonnull protected ModelResourceLocation getModelResourceLocation(@Nonnull IBlockState state) { return location; }

    @Override @Nonnull public ModelResourceLocation getModelLocation(@Nonnull ItemStack stack) { return location; }
}
