package com.immersiveconvergence.common.worldgen;

import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class ICOreGenerator implements IWorldGenerator {
    public static final ICOreGenerator INSTANCE = new ICOreGenerator();
    private final List<ICOreSet> sets = new ArrayList<>();

    private ICOreGenerator() {}

    public void add(ICOreSet set) { sets.add(set); }

    public List<ICOreSet> sets() { return sets; }

    public int retrogenCap() {
        int cap = Integer.MAX_VALUE;
        for (ICOreSet set : sets) { cap = Math.min(cap, set.settings.retrogenPerTick()); }
        return cap;
    }

    public static long chunkSeed(World world, int chunkX, int chunkZ) {
        long worldSeed = world.getSeed();
        Random random = new Random(worldSeed);
        long xSeed = random.nextLong() >> 3;
        long zSeed = random.nextLong() >> 3;
        return xSeed * chunkX + zSeed * chunkZ ^ worldSeed;
    }

    public void generateSet(ICOreSet set, World world, int chunkX, int chunkZ) {
        set.generate(world, new Random(chunkSeed(world, chunkX, chunkZ) ^ set.modId.hashCode()), chunkX, chunkZ);
    }

    @Override public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        for (ICOreSet set : sets) { generateSet(set, world, chunkX, chunkZ); }
    }
}
