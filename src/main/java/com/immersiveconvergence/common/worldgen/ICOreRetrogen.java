package com.immersiveconvergence.common.worldgen;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ICOreRetrogen {
    private final Map<Integer, Map<ChunkPos, Pending>> queues = new HashMap<>();

    @SubscribeEvent public void chunkSave(ChunkDataEvent.Save event) {
        Map<ChunkPos, Pending> queue = queues.get(event.getWorld().provider.getDimension());
        Pending pending = queue == null ? null : queue.get(event.getChunk().getPos());
        for (ICOreSet set : ICOreGenerator.INSTANCE.sets()) {
            if (pending != null && pending.sets.contains(set)) { continue; }
            NBTTagCompound tag = event.getData().getCompoundTag(set.modId);
            tag.setBoolean(set.settings.retrogenKey(), true);
            event.getData().setTag(set.modId, tag);
        }
    }

    @SubscribeEvent public void chunkLoad(ChunkDataEvent.Load event) {
        if (!event.getChunk().isTerrainPopulated()) { return; }
        int dimension = event.getWorld().provider.getDimension();
        ChunkPos pos = event.getChunk().getPos();
        for (ICOreSet set : ICOreGenerator.INSTANCE.sets()) {
            if (set.settings.retrogen() && set.generatesIn(dimension) && !event.getData().getCompoundTag(set.modId).hasKey(set.settings.retrogenKey())) {
                Pending pending = queues.computeIfAbsent(dimension, key -> new LinkedHashMap<>()).computeIfAbsent(pos, Pending::new);
                if (!pending.sets.contains(set)) { pending.sets.add(set); }
            }
        }
    }

    @SubscribeEvent public void worldTick(TickEvent.WorldTickEvent event) {
        if (event.world.isRemote || event.phase == TickEvent.Phase.START) { return; }
        Map<ChunkPos, Pending> queue = queues.get(event.world.provider.getDimension());
        if (queue == null) { return; }
        IChunkProvider provider = event.world.getChunkProvider();
        int cap = ICOreGenerator.INSTANCE.retrogenCap();
        for (int done = 0; done < cap && !queue.isEmpty(); done++) {
            Iterator<Pending> iterator = queue.values().iterator();
            Pending pending = iterator.next();
            iterator.remove();
            if (provider.getLoadedChunk(pending.pos.x, pending.pos.z) == null) { continue; }
            if (!neighborsLoaded(provider, pending.pos)) {
                queue.put(pending.pos, pending);
                continue;
            }
            for (ICOreSet set : pending.sets) { ICOreGenerator.INSTANCE.generateSet(set, event.world, pending.pos.x, pending.pos.z); }
        }
    }

    private static boolean neighborsLoaded(IChunkProvider provider, ChunkPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (provider.getLoadedChunk(pos.x + dx, pos.z + dz) == null) { return false; }
            }
        }
        return true;
    }

    private static final class Pending {
        final ChunkPos pos;
        final List<ICOreSet> sets = new ArrayList<>();

        Pending(ChunkPos pos) { this.pos = pos; }
    }
}
