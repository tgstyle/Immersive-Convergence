package com.immersiveconvergence.data;

import com.immersiveconvergence.api.loot.BlockEntityDropLootEntry;
import com.immersiveconvergence.core.registration.ICBlocks;

import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;

import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Stream;

public class ICBlockLoot extends BlockLootSubProvider {
    public ICBlockLoot() { super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags()); }

    @Override protected void generate() {
        getKnownBlocks().forEach(block -> { if (!isBarrel(block)) { dropSelf(block); } });
        barrels().forEach(entry -> add(entry.get(), LootTable.lootTable().withPool(LootPool.lootPool().when(ExplosionCondition.survivesExplosion()).add(BlockEntityDropLootEntry.builder()))));
    }

    private static Stream<ICBlocks.ICBlockEntry<?>> barrels() { return Stream.<ICBlocks.ICBlockEntry<?>>of(ICBlocks.BARREL_CREATIVE, ICBlocks.BARREL_OPEN, ICBlocks.BARREL_STEEL, ICBlocks.BARREL_METAL).filter(Objects::nonNull); }

    private static boolean isBarrel(Block block) { return barrels().anyMatch(entry -> entry.get() == block); }

    @Override @Nonnull protected Iterable<Block> getKnownBlocks() { return () -> ICBlocks.ICBlockEntry.ALL_ENTRIES.stream().filter(entry -> entry != ICBlocks.CREATIVE_ENERGY_SOURCE).map(entry -> (Block)entry.get()).iterator(); }
}
