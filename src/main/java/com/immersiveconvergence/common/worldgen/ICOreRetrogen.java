package com.immersiveconvergence.common.worldgen;

import com.immersiveconvergence.api.worldgen.ICOreVein;
import com.immersiveconvergence.api.worldgen.ICOres;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.event.level.ChunkDataEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class ICOreRetrogen {
    private final Map<ResourceKey<Level>, Map<ChunkPos, Pending>> queues = new HashMap<>();

    public static long chunkSeed(long worldSeed, int chunkX, int chunkZ) {
        Random random = new Random(worldSeed);
        long xSeed = random.nextLong() >> 3;
        long zSeed = random.nextLong() >> 3;
        return xSeed * chunkX + zSeed * chunkZ ^ worldSeed;
    }

    @SubscribeEvent public void chunkSave(ChunkDataEvent.Save event) {
        if (!(event.getLevel() instanceof ServerLevel level)) { return; }
        Map<ChunkPos, Pending> queue = queues.get(level.dimension());
        Pending pending = queue == null ? null : queue.get(event.getChunk().getPos());
        for (ICOres.ICOreSet set : ICOres.sets()) {
            if (pending != null && pending.sets.contains(set)) { continue; }
            CompoundTag tag = event.getData().getCompound(set.modId());
            tag.putBoolean(set.settings().retrogenKey(), true);
            event.getData().put(set.modId(), tag);
        }
    }

    @SubscribeEvent public void chunkLoad(ChunkDataEvent.Load event) {
        if (event.getStatus() != ChunkStatus.ChunkType.LEVELCHUNK || !(event.getLevel() instanceof ServerLevel level)) { return; }
        ChunkPos pos = event.getChunk().getPos();
        for (ICOres.ICOreSet set : ICOres.sets()) {
            if (set.settings().retrogen() && set.settings().dimensions().contains(level.dimension().location()) && !event.getData().getCompound(set.modId()).contains(set.settings().retrogenKey())) {
                Pending pending = queues.computeIfAbsent(level.dimension(), key -> new LinkedHashMap<>()).computeIfAbsent(pos, Pending::new);
                if (!pending.sets.contains(set)) { pending.sets.add(set); }
            }
        }
    }

    @SubscribeEvent public void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) { return; }
        Map<ChunkPos, Pending> queue = queues.get(level.dimension());
        if (queue == null) { return; }
        int cap = Integer.MAX_VALUE;
        for (ICOres.ICOreSet set : ICOres.sets()) { cap = Math.min(cap, set.settings().retrogenPerTick()); }
        int attempts = queue.size();
        for (int done = 0; done < cap && attempts-- > 0 && !queue.isEmpty(); ) {
            Iterator<Pending> iterator = queue.values().iterator();
            Pending pending = iterator.next();
            iterator.remove();
            ChunkAccess chunk = level.getChunkSource().getChunkNow(pending.pos.x, pending.pos.z);
            if (chunk == null) { continue; }
            if (!neighborsLoaded(level, pending.pos)) {
                queue.put(pending.pos, pending);
                continue;
            }
            for (ICOres.ICOreSet set : pending.sets) { generate(level, set, pending.pos); }
            chunk.setUnsaved(true);
            done++;
        }
    }

    private static void generate(ServerLevel level, ICOres.ICOreSet set, ChunkPos pos) {
        RandomSource random = RandomSource.create(chunkSeed(level.getSeed(), pos.x, pos.z) ^ set.modId().hashCode());
        BlockPos origin = pos.getWorldPosition();
        for (ICOreVein vein : set.veins()) {
            PlacedFeature feature = level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE).get(vein.feature());
            if (feature != null) { feature.placeWithBiomeCheck(level, level.getChunkSource().getGenerator(), random, origin); }
        }
    }

    private static boolean neighborsLoaded(ServerLevel level, ChunkPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getChunkSource().getChunkNow(pos.x + dx, pos.z + dz) == null) { return false; }
            }
        }
        return true;
    }

    private static final class Pending {
        final ChunkPos pos;
        final List<ICOres.ICOreSet> sets = new ArrayList<>();

        Pending(ChunkPos pos) { this.pos = pos; }
    }
}
