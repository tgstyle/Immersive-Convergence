package com.immersiveconvergence.api.multiblock.blocks.util;

import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;

import net.minecraft.core.BlockPos;
import java.util.List;

public record MultiblockFace(RelativeBlockFace face, BlockPos posInMultiblock) {
    public static MultiblockFace ofPoi(List<PoIJSONSchema> pois, String name) { return new MultiblockFace(MultiblockPOIHelper.getFacing(pois, name), MultiblockPOIHelper.getPosList(pois, name).get(0)); }

    public boolean at(CapabilityPosition position) { return face == position.side() && posInMultiblock.equals(position.posInMultiblock()); }
}
