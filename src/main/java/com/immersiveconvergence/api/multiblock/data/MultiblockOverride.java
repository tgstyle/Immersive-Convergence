package com.immersiveconvergence.api.multiblock.data;

import com.immersiveconvergence.api.multiblock.MultiblockData;
import com.immersiveconvergence.api.multiblock.MultiblockDataLoader;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.blocks.component.IMultiblockComponent.CapabilityGetter;
import com.immersiveconvergence.api.multiblock.blocks.component.IMultiblockComponent.CapabilityRegistrar;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.RelativeBlockFace;
import com.immersiveconvergence.api.multiblock.process.QueueProcessor;
import com.immersiveconvergence.core.util.ICLib;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class MultiblockOverride {
    private static final Map<ResourceLocation, Optional<MultiblockOverride>> CACHE = new ConcurrentHashMap<>();
    private final MultiblockData data;
    private final List<Port> ports;
    @Nullable private ShapeData shape;

    static { MultiblockDataLoader.onReload(CACHE::clear); }

    private record Port(BlockCapability<?, Direction> capability, BlockPos pos, @Nullable List<RelativeBlockFace> faces, BlockPos origin, @Nullable RelativeBlockFace originFace, boolean originFaceSet) {}

    private MultiblockOverride(MultiblockData data, List<Port> ports) {
        this.data = data;
        this.ports = ports;
    }

    @Nullable public static MultiblockOverride get(ResourceLocation id) { return CACHE.computeIfAbsent(id, key -> Optional.ofNullable(load(key))).orElse(null); }

    @Nullable private static MultiblockOverride load(ResourceLocation id) {
        if (QueueProcessor.MANAGED.contains(id)) { return null; }
        String modid = id.getNamespace();
        String name = id.getPath();
        if (MultiblockDataLoader.absent(ICLib.class, modid, name)) { return null; }
        MultiblockData data = MultiblockDataLoader.loadMultiblockData(ICLib.class, modid, name);
        if (data == null) { return null; }
        List<Port> ports = new ArrayList<>();
        if (data.pointsOfInterest != null) {
            for (PoIJSONSchema poi : data.pointsOfInterest) {
                BlockCapability<?, Direction> capability = capabilityFor(poi.name);
                if (capability == null) { continue; }
                BlockPos pos = new BlockPos(poi.pos[0], poi.pos[1], poi.pos[2]);
                BlockPos origin = poi.origin == null ? pos : new BlockPos(poi.origin[0], poi.origin[1], poi.origin[2]);
                boolean originFaceSet = poi.originFacing != null;
                RelativeBlockFace originFace = originFaceSet && !poi.originFacing.isEmpty() && !poi.originFacing.equalsIgnoreCase("any") ? RelativeBlockFace.valueOf(poi.originFacing.toUpperCase(Locale.ROOT)) : null;
                List<RelativeBlockFace> faces = poi.relativeFaces.isEmpty() ? null : new ArrayList<>(poi.relativeFaces);
                ports.add(new Port(capability, pos, faces, origin, originFace, originFaceSet));
            }
        }
        ICLib.IC_LOGGER.info("Applying multiblock override for {}: {} shape, {} ports", id, data.shapeAABB == null ? "own" : "json", ports.size());
        return new MultiblockOverride(data, List.copyOf(ports));
    }

    @Nullable private static BlockCapability<?, Direction> capabilityFor(String name) {
        if (name.startsWith("fluid_")) { return Capabilities.FluidHandler.BLOCK; }
        if (name.startsWith("item_")) { return Capabilities.ItemHandler.BLOCK; }
        if (name.startsWith("energy_")) { return Capabilities.EnergyStorage.BLOCK; }
        return null;
    }

    @Nullable public synchronized ShapeData shape(ResourceLocation id, Vec3i size) {
        if (data.shapeAABB == null) { return null; }
        if (shape == null) { shape = ShapeData.fromData(data, id.getPath(), size.getX(), size.getY(), size.getZ()); }
        return shape;
    }

    public boolean ignores(BlockCapability<?, ?> capability) {
        for (Port port : ports) { if (port.capability == capability) { return false; } }
        return true;
    }

    @Nullable public CapabilityPosition map(BlockCapability<?, ?> capability, CapabilityPosition query) {
        for (Port port : ports) {
            if (port.capability != capability || !port.pos.equals(query.posInMultiblock())) { continue; }
            RelativeBlockFace side = query.side();
            if (side == null) { return new CapabilityPosition(port.origin, null); }
            if (port.faces == null || port.faces.contains(null) || port.faces.contains(side)) { return new CapabilityPosition(port.origin, port.originFaceSet ? port.originFace : side); }
        }
        return null;
    }

    @Nullable public static CapabilityPosition resolve(ResourceLocation id, BlockCapability<?, ?> capability, CapabilityPosition position) {
        MultiblockOverride override = get(id);
        if (override == null || override.ignores(capability)) { return position; }
        CapabilityPosition mapped = override.map(capability, position);
        return mapped == null && position.side() == null ? position : mapped;
    }

    public static <State> CapabilityRegistrar<State> wrap(ResourceLocation id, CapabilityRegistrar<State> inner) {
        return new CapabilityRegistrar<>() {
            @Override public <T> void register(BlockCapability<T, Direction> capability, CapabilityGetter<T, State> getter) {
                inner.register(capability, (state, position) -> {
                    CapabilityPosition mapped = resolve(id, capability, position);
                    return mapped == null ? null : getter.getCapability(state, mapped);
                });
            }
        };
    }
}
