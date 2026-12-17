package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.api.block.ModBlockItem;
import com.immersiveconvergence.api.registration.BlockEntry;
import com.immersiveconvergence.common.blocks.metal.CreativeEnergySourceBlock;
import com.immersiveconvergence.common.blocks.metal.HeatCreativeBlock;
import com.immersiveconvergence.common.blocks.metal.RotorCreativeBlock;
import com.immersiveconvergence.common.blocks.metal.barrel.BarrelCreativeBlock;
import com.immersiveconvergence.common.blocks.metal.barrel.BarrelMetalBlock;
import com.immersiveconvergence.common.blocks.metal.barrel.BarrelOpenBlock;
import com.immersiveconvergence.common.blocks.metal.barrel.BarrelSteelBlock;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelCreativeBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelMetalBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelOpenBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelSteelBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.CreativeEnergySourceBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.HeatCreativeBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.RotorCreativeBlockEntity;
import com.immersiveconvergence.core.config.ICCommonConfig;
import com.immersiveconvergence.core.util.ICLib;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ICBlocks {
    public static final DeferredRegister<Block> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCKS, ICLib.MODID);

    private static final Supplier<BlockBehaviour.Properties> METAL_PROPERTIES_NO_OCCLUSION = () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(3.0F, 15.0F)
            .noOcclusion()
            .dynamicShape();
    private static final Supplier<BlockBehaviour.Properties> BARREL_PROPERTIES = () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(3.0F, 15.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false);

    public static final ICBlockEntry<RotorCreativeBlock> ROTOR_CREATIVE = new ICBlockEntry<>(
            "rotor_creative",
            METAL_PROPERTIES_NO_OCCLUSION,
            p -> new RotorCreativeBlock(RotorCreativeBlockEntity::new, p)
    );

    public static final ICBlockEntry<HeatCreativeBlock> HEAT_CREATIVE = new ICBlockEntry<>(
            "heat_creative",
            METAL_PROPERTIES_NO_OCCLUSION,
            p -> new HeatCreativeBlock(HeatCreativeBlockEntity::new, p)
    );

    @Nullable public static final ICBlockEntry<CreativeEnergySourceBlock> CREATIVE_ENERGY_SOURCE = ICCommonConfig.creativeEnergySourceEnabled() ? new ICBlockEntry<>(
            "creative_energy_source",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(3.0F, 15.0F),
            p -> new CreativeEnergySourceBlock(CreativeEnergySourceBlockEntity::new, p)
    ) : null;

    @Nullable public static final ICBlockEntry<BarrelCreativeBlock> BARREL_CREATIVE = ICCommonConfig.barrelEnabled("creative") ? new ICBlockEntry<>(
            "barrel_creative",
            BARREL_PROPERTIES,
            p -> new BarrelCreativeBlock(BarrelCreativeBlockEntity::new, p)
    ) : null;

    @Nullable public static final ICBlockEntry<BarrelOpenBlock> BARREL_OPEN = ICCommonConfig.barrelEnabled("open") ? new ICBlockEntry<>(
            "barrel_open",
            BARREL_PROPERTIES,
            p -> new BarrelOpenBlock(BarrelOpenBlockEntity::new, p)
    ) : null;

    @Nullable public static final ICBlockEntry<BarrelSteelBlock> BARREL_STEEL = ICCommonConfig.barrelEnabled("steel") ? new ICBlockEntry<>(
            "barrel_steel",
            BARREL_PROPERTIES,
            p -> new BarrelSteelBlock(BarrelSteelBlockEntity::new, p)
    ) : null;

    @Nullable public static final ICBlockEntry<BarrelMetalBlock> BARREL_METAL = ICCommonConfig.metalBarrelEnabled() ? new ICBlockEntry<>(
            "barrel_metal",
            BARREL_PROPERTIES,
            p -> new BarrelMetalBlock(BarrelMetalBlockEntity::new, p)
    ) : null;

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
        for (ICBlockEntry<?> entry : ICBlockEntry.ALL_ENTRIES) { ICItems.REGISTER.register(entry.getId().getPath(), () -> new ModBlockItem(entry.get())); }
    }

    public static final class ICBlockEntry<T extends Block> extends BlockEntry<T> {
        public static final Collection<ICBlockEntry<?>> ALL_ENTRIES = new ArrayList<>();

        public ICBlockEntry(String name, Supplier<BlockBehaviour.Properties> properties, Function<BlockBehaviour.Properties, T> make) {
            super(REGISTER, name, properties, make);
            ALL_ENTRIES.add(this);
        }
    }
}
