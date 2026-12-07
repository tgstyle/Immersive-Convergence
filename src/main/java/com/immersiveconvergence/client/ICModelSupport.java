package com.immersiveconvergence.client;

import com.immersiveconvergence.api.block.ICBlockFence;
import com.immersiveconvergence.api.block.ICItemBase;
import com.immersiveconvergence.api.client.ICCustomStateMapper;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IMetaBlock;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;

import java.util.Locale;
import java.util.Objects;

public final class ICModelSupport {
    private ICModelSupport() {}

    public static boolean isMetaBlock(Block block) { return block instanceof IMetaBlock; }

    public static void registerFence(ICBlockFence<?> fence) {
        ModelLoader.setCustomStateMapper(fence, ICCustomStateMapper.getStateMapper(fence));
        Item item = Item.getItemFromBlock(fence);
        ResourceLocation name = Objects.requireNonNull(fence.getRegistryName());
        for (int meta = 0; meta < fence.enumValues.length; meta++) { ModelLoader.setCustomModelResourceLocation(item, meta, new ModelResourceLocation(name, "inventory,type=" + fence.enumValues[meta].getName())); }
    }

    public static void registerMetaBlock(Block block, ResourceLocation loc, Item blockItem) {
        IMetaBlock metaBlock = (IMetaBlock)block;
        if (metaBlock.useCustomStateMapper()) { ModelLoader.setCustomStateMapper(block, ICCustomStateMapper.getStateMapper(metaBlock)); }
        ModelLoader.setCustomMeshDefinition(blockItem, stack -> new ModelResourceLocation(loc, "inventory"));
        for (int meta = 0; meta < metaBlock.getMetaEnums().length; meta++) {
            String location = loc.toString();
            String properties = metaBlock.appendPropertiesToState() ? ("inventory," + metaBlock.getMetaProperty().getName() + "=" + metaBlock.getMetaEnums()[meta].toString().toLowerCase(Locale.US)) : "normal";
            if (metaBlock.useCustomStateMapper()) { location += "_" + metaBlock.getCustomStateMapping(meta, true); }
            ModelLoader.setCustomModelResourceLocation(blockItem, meta, new ModelResourceLocation(location, properties));
        }
    }

    public static void registerSubItemModels(ICItemBase item, String modid) {
        String[] subNames = item.getSubNames();
        if (!item.registerSubModels || subNames == null) { return; }
        for (int meta = 0; meta < subNames.length; meta++) {
            ResourceLocation loc = new ResourceLocation(modid, item.itemName + "/" + subNames[meta]);
            ModelBakery.registerItemVariants(item, loc);
            ModelLoader.setCustomModelResourceLocation(item, meta, new ModelResourceLocation(loc, "inventory"));
        }
    }
}
