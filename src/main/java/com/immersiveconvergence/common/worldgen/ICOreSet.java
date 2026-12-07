package com.immersiveconvergence.common.worldgen;

import com.immersiveconvergence.api.worldgen.ICOreSettings;
import com.immersiveconvergence.api.worldgen.ICOreVein;

import net.minecraft.block.state.pattern.BlockMatcher;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenMinable;

import org.apache.commons.lang3.ArrayUtils;

import java.util.Random;

public final class ICOreSet {
    public final String modId;
    public final ICOreSettings settings;
    private final ICOreVein[] veins;
    private final WorldGenMinable[] gens;

    public ICOreSet(String modId, ICOreSettings settings, ICOreVein[] veins) {
        this.modId = modId;
        this.settings = settings;
        this.veins = veins;
        this.gens = new WorldGenMinable[veins.length];
        for (int i = 0; i < veins.length; i++) { gens[i] = new WorldGenMinable(veins[i].state, veins[i].size, BlockMatcher.forBlock(Blocks.STONE)); }
    }

    public boolean generatesIn(int dimension) { return ArrayUtils.contains(settings.dimensions(), dimension); }

    public void generate(World world, Random random, int chunkX, int chunkZ) {
        if (!generatesIn(world.provider.getDimension())) { return; }
        for (int i = 0; i < veins.length; i++) {
            ICOreVein vein = veins[i];
            for (int n = 0; n < vein.veinsPerChunk; n++) {
                if (random.nextInt(100) < vein.chance) { gens[i].generate(world, random, new BlockPos(chunkX * 16 + random.nextInt(16), vein.minY + random.nextInt(vein.maxY - vein.minY), chunkZ * 16 + random.nextInt(16))); }
            }
        }
    }
}
