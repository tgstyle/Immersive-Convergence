package com.immersiveconvergence.api.multiblock;

import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class ICBlockTags {
    public static final String TAG_ID = "immersiveconvergence:tag";
    private static final String KEY = "tag";
    private static final String FOLDER = "multiblock/";

    private ICBlockTags() {}

    public static void resolve(CompoundTag structure) {
        resolvePalette(structure.getList("palette", Tag.TAG_COMPOUND));
        ListTag palettes = structure.getList("palettes", Tag.TAG_LIST);
        for (int i = 0; i < palettes.size(); i++) { resolvePalette(palettes.getList(i)); }
    }

    private static void resolvePalette(ListTag palette) {
        for (int i = 0; i < palette.size(); i++) {
            CompoundTag entry = palette.getCompound(i);
            if (!TAG_ID.equals(entry.getString("Name"))) { continue; }
            CompoundTag properties = entry.getCompound("Properties");
            entry.putString("Name", member(properties.getString(KEY)));
            properties.remove(KEY);
        }
    }

    @SuppressWarnings("deprecation") private static String member(String name) {
        TagKey<Block> tag = TagKey.create(Registries.BLOCK, ICLib.rl(FOLDER + name));
        return BuiltInRegistries.BLOCK.getTag(tag).flatMap(set -> set.stream().findFirst()).flatMap(Holder::unwrapKey).map(key -> key.location().toString()).orElse("minecraft:air");
    }

    public static boolean shareTag(BlockState expected, BlockState found) { return expected.getTags().anyMatch(tag -> tag.location().getNamespace().equals(ICLib.MODID) && tag.location().getPath().startsWith(FOLDER) && found.is(tag)); }
}
