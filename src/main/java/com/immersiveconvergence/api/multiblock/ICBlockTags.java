package com.immersiveconvergence.api.multiblock;

import com.immersiveconvergence.api.ICMods;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;
import java.util.HashMap;
import java.util.Map;

public final class ICBlockTags {
    public static final String TAG_ID = "immersiveconvergence:tag";
    public static final String BARREL_METAL = "icBarrelMetal";
    private static final String IE = ICMods.IMMERSIVE_ENGINEERING + ":";
    private static final String IFAB = ICMods.IMMERSIVE_FABRICATION + ":";
    private static final String[][] ROWS = {
        {"icSheetmetalSteel", IE + "sheetmetal", "steel", IFAB + "cladding", "steel"},
        {"icSheetmetalIron", IE + "sheetmetal", "iron", IFAB + "cladding", "iron"},
        {"icSheetmetalNickel", IE + "sheetmetal", "nickel", IFAB + "cladding", "nickel"},
        {"icSheetmetalSilver", IE + "sheetmetal", "silver", IFAB + "cladding", "silver"},
        {"icSlabSheetmetalSteel", IE + "sheetmetal_slab", "steel", IFAB + "cladding_slab", "steel"},
        {"icStorageSteel", IE + "storage", "steel", IFAB + "storage", "steel"},
        {"icStorageNickel", IE + "storage", "nickel", IFAB + "storage", "nickel"},
        {"icLightEngineering", IE + "metal_decoration0", "light_engineering", IFAB + "metal_decoration", "light_fabrication"},
        {"icRedstoneEngineering", IE + "metal_decoration0", "rs_engineering", IFAB + "metal_decoration", "redstone_fabrication"},
        {"icRadiator", IE + "metal_decoration0", "radiator", IFAB + "metal_decoration", "radiator"},
        {"icGenerator", IE + "metal_decoration0", "generator", IFAB + "metal_decoration", "generator"},
        {"icCoilHv", IE + "metal_decoration0", "coil_hv", IFAB + "metal_decoration", "coil_acsr"},
        {"icHeavyEngineering", IE + "metal_decoration0", "heavy_engineering", IFAB + "metal_decoration", "heavy_fabrication"},
        {"icScaffoldingSteel", IE + "metal_decoration1", "steel_scaffolding_0", IFAB + "scaffolding", "steel_standard"},
        {"icFenceSteel", IE + "metal_decoration1", "steel_fence", IFAB + "metal_fence", "steel"},
        {"icFluidPipe", IE + "metal_device1", "fluid_pipe", IFAB + "structure", "fluid_pipe"},
        {"icFurnaceHeater", IE + "metal_device1", "furnace_heater", IFAB + "structure", "heating_element"},
        {"icFluidPlacer", IE + "metal_device0", "fluid_placer", IFAB + "structure", "fluid_placer"},
        {"icConcrete", IE + "stone_decoration", "concrete", IFAB + "concrete", "concrete"},
        {"icHempcrete", IE + "stone_decoration", "hempcrete", IFAB + "concrete", "flaxcrete"},
        {"icCokeBrick", IE + "stone_decoration", "cokebrick", IFAB + "stone_decoration", "coke_brick"},
        {"icSlabCokeBrick", IE + "stone_decoration_slab", "cokebrick", IFAB + "brick_slab", "coke_brick"},
        {"icBlastBrick", IE + "stone_decoration", "blastbrick", IFAB + "stone_decoration", "blast_brick"},
        {"icBlastBrickReinforced", IE + "stone_decoration", "blastbrick_reinforced", IFAB + "stone_decoration", "blast_brick_reinforced"},
        {"icFenceTreatedWood", IE + "wooden_decoration", "fence", IFAB + "treated_wood_fence", "treated_wood"},
        {BARREL_METAL, IE + "metal_device0", "barrel"}
    };
    private static final Map<String, String[]> BY_TAG = new HashMap<>();

    static { for (String[] row : ROWS) { BY_TAG.put(row[0], row); } }

    private ICBlockTags() {}

    private static boolean absent(int side) { return side == 1 ? !ICMods.immersiveEngineering() : !Loader.isModLoaded(ICMods.IMMERSIVE_FABRICATION); }

    private static IBlockState state(NBTTagCompound source, String name, String type) {
        NBTTagCompound properties = source.getCompoundTag("Properties").copy();
        properties.setString("type", type);
        NBTTagCompound entry = new NBTTagCompound();
        entry.setString("Name", name);
        entry.setTag("Properties", properties);
        return NBTUtil.readBlockState(entry);
    }

    public static IBlockState resolve(NBTTagCompound entry) {
        if (!TAG_ID.equals(entry.getString("Name"))) { return NBTUtil.readBlockState(entry); }
        String[] row = BY_TAG.get(entry.getCompoundTag("Properties").getString("type"));
        if (row == null) { return Blocks.AIR.getDefaultState(); }
        for (int side = 1; side < row.length; side += 2) {
            if (absent(side)) { continue; }
            IBlockState member = state(side == 1 ? entry : new NBTTagCompound(), row[side], row[side + 1]);
            if (member.getBlock() != Blocks.AIR) { return member; }
        }
        return Blocks.AIR.getDefaultState();
    }

    public static void register() {
        for (String[] row : ROWS) {
            BlockMatcher.addGenericOreNames(row[0]);
            for (int side = 1; side < row.length; side += 2) {
                if (absent(side)) { continue; }
                IBlockState state = state(new NBTTagCompound(), row[side], row[side + 1]);
                Block block = state.getBlock();
                if (Item.getItemFromBlock(block) != Items.AIR) { OreDictionary.registerOre(row[0], new ItemStack(block, 1, block.getMetaFromState(state))); }
            }
        }
    }
}
