package com.immersiveconvergence.data;

import com.immersiveconvergence.api.client.ConfigurableSidesModel;
import com.immersiveconvergence.core.registration.ICBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public class ICBarrelStates {
    private final BlockStateProvider provider;

    public ICBarrelStates(BlockStateProvider provider) { this.provider = provider; }

    public void register() {
        if (ICBlocks.BARREL_CREATIVE != null) { provider.simpleBlock(ICBlocks.BARREL_CREATIVE.get(), provider.models().cubeAll("block/metal/barrel_creative", provider.modLoc("block/metal/barrel_creative"))); }
        if (ICBlocks.BARREL_STEEL != null) { sideConfigBarrel(ICBlocks.BARREL_STEEL.get(), "barrel_steel"); }
        if (ICBlocks.BARREL_METAL != null) { sideConfigBarrel(ICBlocks.BARREL_METAL.get(), "barrel_metal"); }
        if (ICBlocks.BARREL_OPEN != null) { openBarrel(ICBlocks.BARREL_OPEN.get()); }
    }

    private void sideConfigBarrel(Block block, String name) {
        BlockModelBuilder model = provider.models().getBuilder("block/metal/" + name).customLoader(ICSideConfigBuilder::begin).type(ConfigurableSidesModel.Type.VERTICAL).baseName(provider.modLoc("block/metal/" + name)).end().renderType("minecraft:cutout");
        provider.getVariantBuilder(block).partialState().setModels(new ConfiguredModel(model));
    }

    private void openBarrel(Block block) {
        BlockModelBuilder model = provider.models().getBuilder("block/metal/barrel_open").texture("up", provider.modLoc("block/metal/barrel_open_none")).texture("down", provider.modLoc("block/metal/barrel_open_none")).texture("side", provider.modLoc("block/metal/barrel_open_side")).texture("particle", provider.modLoc("block/metal/barrel_open_side")).renderType("minecraft:cutout");
        model.element().from(0, 0, 0).to(1, 16, 16).face(Direction.WEST).texture("#side").uvs(0, 0, 16, 16).end().face(Direction.NORTH).texture("#side").uvs(0, 0, 1, 16).end().face(Direction.SOUTH).texture("#side").uvs(0, 0, 1, 16).end().face(Direction.EAST).texture("#side").uvs(0, 0, 16, 16).end().face(Direction.UP).texture("#up").uvs(0, 0, 1, 16).end().face(Direction.DOWN).texture("#down").uvs(0, 0, 1, 16).end();
        model.element().from(15, 0, 0).to(16, 16, 16).face(Direction.EAST).texture("#side").uvs(0, 0, 16, 16).end().face(Direction.NORTH).texture("#side").uvs(0, 0, 1, 16).end().face(Direction.SOUTH).texture("#side").uvs(0, 0, 1, 16).end().face(Direction.WEST).texture("#side").uvs(0, 0, 16, 16).end().face(Direction.UP).texture("#up").uvs(0, 16, 1, 0).end().face(Direction.DOWN).texture("#down").uvs(0, 16, 1, 0).end();
        model.element().from(1, 0, 0).to(15, 16, 1).face(Direction.NORTH).texture("#side").uvs(1, 0, 15, 16).end().face(Direction.SOUTH).texture("#side").uvs(0, 0, 14, 16).end().face(Direction.UP).texture("#up").uvs(1, 0, 15, 1).end().face(Direction.DOWN).texture("#down").uvs(1, 0, 15, 1).end();
        model.element().from(1, 0, 15).to(15, 16, 16).face(Direction.SOUTH).texture("#side").uvs(1, 0, 15, 16).end().face(Direction.NORTH).texture("#side").uvs(0, 0, 14, 16).end().face(Direction.UP).texture("#up").uvs(15, 0, 1, 1).end().face(Direction.DOWN).texture("#down").uvs(1, 15, 15, 16).end();
        model.element().from(1, 0, 1).to(15, 1, 15).face(Direction.UP).texture("#up").uvs(1, 1, 15, 15).end().face(Direction.DOWN).texture("#down").uvs(1, 1, 15, 15).end();
        provider.getVariantBuilder(block).partialState().setModels(new ConfiguredModel(model));
    }
}
