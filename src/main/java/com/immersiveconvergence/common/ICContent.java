package com.immersiveconvergence.common;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.ICIntegration;
import com.immersiveconvergence.api.block.ICTileEntitySlab;
import com.immersiveconvergence.api.multiblock.ICBlockTags;
import com.immersiveconvergence.common.blocks.ICBlockCreativeEnergySource;
import com.immersiveconvergence.common.blocks.ICBlockDevice;
import com.immersiveconvergence.common.blocks.ICBlockMetalBarrel;
import com.immersiveconvergence.common.blocks.types.ICBlockType_MetalBarrel;
import com.immersiveconvergence.common.items.FormationToolItem;
import com.immersiveconvergence.common.items.ManualItem;
import com.immersiveconvergence.common.tileentities.TileEntityBarrelCreative;
import com.immersiveconvergence.common.tileentities.TileEntityBarrelMetal;
import com.immersiveconvergence.common.tileentities.TileEntityBarrelOpen;
import com.immersiveconvergence.common.tileentities.TileEntityBarrelSteel;
import com.immersiveconvergence.common.tileentities.TileEntityCreativeEnergySource;
import com.immersiveconvergence.common.tileentities.TileEntityHeatCreative;
import com.immersiveconvergence.common.tileentities.TileEntityRotorCreative;
import com.immersiveconvergence.core.config.ICCommonConfig;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused") @Mod.EventBusSubscriber(modid = ImmersiveConvergence.MODID) public class ICContent {
    public static final List<Block> registeredICBlocks = new ArrayList<>();
    public static final List<Item> registeredICItems = new ArrayList<>();
    public static ICBlockDevice blockDevice;
    public static ICBlockCreativeEnergySource creativeEnergySource;
    public static ICBlockMetalBarrel blockMetalBarrel;
    public static ManualItem itemManual;
    public static FormationToolItem itemFormationTool;

    public static void preInit() {
        if (ICCommonConfig.manual.registration.registers()) { itemManual = new ManualItem(ICBlockContext.CONTEXT); }
        if (ICCommonConfig.tools.formationTool_enable) { itemFormationTool = new FormationToolItem(ICBlockContext.CONTEXT); }
        blockDevice = new ICBlockDevice();
        registerTile(ICTileEntitySlab.class);
        registerTile(TileEntityRotorCreative.class);
        registerTile(TileEntityHeatCreative.class);
        if (ICBlockType_MetalBarrel.anyEnabled()) { blockMetalBarrel = new ICBlockMetalBarrel(); }
        if (ICBlockType_MetalBarrel.BARREL.enabled()) { registerTile(TileEntityBarrelCreative.class); }
        if (ICBlockType_MetalBarrel.BARREL_OPEN.enabled()) { registerTile(TileEntityBarrelOpen.class); }
        if (ICBlockType_MetalBarrel.BARREL_STEEL.enabled()) { registerTile(TileEntityBarrelSteel.class); }
        if (ICBlockType_MetalBarrel.BARREL_METAL.enabled()) { registerTile(TileEntityBarrelMetal.class); }
        ICIntegration.putManualInt("barrel_creative_outputAmount", ICCommonConfig.Blocks.barrels.barrel_creative_outputAmount);
        if (ICCommonConfig.creative.energySource.registers()) {
            creativeEnergySource = new ICBlockCreativeEnergySource();
            registerTile(TileEntityCreativeEnergySource.class);
        }
    }

    public static void registerOres() {
        if (ICBlockType_MetalBarrel.BARREL_METAL.enabled()) { OreDictionary.registerOre(ICBlockTags.BARREL_METAL, new ItemStack(blockMetalBarrel, 1, ICBlockType_MetalBarrel.BARREL_METAL.getMeta())); }
    }

    private static void registerTile(Class<? extends TileEntity> tile) {
        String name = tile.getSimpleName().replaceFirst("TileEntity", "");
        GameRegistry.registerTileEntity(tile, new ResourceLocation(ImmersiveConvergence.MODID, name));
    }

    @SubscribeEvent public static void registerBlocks(RegistryEvent.Register<Block> event) {
        for (Block block : registeredICBlocks) { event.getRegistry().register(block.setRegistryName(createRegistryName(block.getTranslationKey()))); }
    }

    @SubscribeEvent public static void registerItems(RegistryEvent.Register<Item> event) {
        for (Item item : registeredICItems) { event.getRegistry().register(item.setRegistryName(createRegistryName(item.getTranslationKey()))); }
    }

    private static ResourceLocation createRegistryName(String unlocalized) {
        unlocalized = unlocalized.substring(unlocalized.indexOf("immersive"));
        unlocalized = unlocalized.replaceFirst("\\.", ":");
        return new ResourceLocation(unlocalized);
    }
}
