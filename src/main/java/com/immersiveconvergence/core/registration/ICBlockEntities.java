package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelCreativeBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelMetalBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelOpenBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelSteelBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.CreativeEnergySourceBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.HeatCreativeBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.RotorCreativeBlockEntity;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;

@SuppressWarnings("ConstantConditions") public class ICBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ICLib.MODID);

    public static final RegistryObject<BlockEntityType<RotorCreativeBlockEntity>> ROTOR_CREATIVE = REGISTER.register(
            "rotor_creative",
            () -> BlockEntityType.Builder.of(RotorCreativeBlockEntity::new, ICBlocks.ROTOR_CREATIVE.get()).build(null)
    );

    public static final RegistryObject<BlockEntityType<HeatCreativeBlockEntity>> HEAT_CREATIVE = REGISTER.register(
            "heat_creative",
            () -> BlockEntityType.Builder.of(HeatCreativeBlockEntity::new, ICBlocks.HEAT_CREATIVE.get()).build(null)
    );

    @Nullable public static final RegistryObject<BlockEntityType<CreativeEnergySourceBlockEntity>> CREATIVE_ENERGY_SOURCE = ICBlocks.CREATIVE_ENERGY_SOURCE == null ? null : REGISTER.register(
            "creative_energy_source",
            () -> BlockEntityType.Builder.of(CreativeEnergySourceBlockEntity::new, ICBlocks.CREATIVE_ENERGY_SOURCE.get()).build(null)
    );

    @Nullable public static final RegistryObject<BlockEntityType<BarrelCreativeBlockEntity>> BARREL_CREATIVE = ICBlocks.BARREL_CREATIVE == null ? null : REGISTER.register(
            "barrel_creative",
            () -> BlockEntityType.Builder.of(BarrelCreativeBlockEntity::new, ICBlocks.BARREL_CREATIVE.get()).build(null)
    );

    @Nullable public static final RegistryObject<BlockEntityType<BarrelOpenBlockEntity>> BARREL_OPEN = ICBlocks.BARREL_OPEN == null ? null : REGISTER.register(
            "barrel_open",
            () -> BlockEntityType.Builder.of(BarrelOpenBlockEntity::new, ICBlocks.BARREL_OPEN.get()).build(null)
    );

    @Nullable public static final RegistryObject<BlockEntityType<BarrelSteelBlockEntity>> BARREL_STEEL = ICBlocks.BARREL_STEEL == null ? null : REGISTER.register(
            "barrel_steel",
            () -> BlockEntityType.Builder.of(BarrelSteelBlockEntity::new, ICBlocks.BARREL_STEEL.get()).build(null)
    );

    @Nullable public static final RegistryObject<BlockEntityType<BarrelMetalBlockEntity>> BARREL_METAL = ICBlocks.BARREL_METAL == null ? null : REGISTER.register(
            "barrel_metal",
            () -> BlockEntityType.Builder.of(BarrelMetalBlockEntity::new, ICBlocks.BARREL_METAL.get()).build(null)
    );

    public static void init(IEventBus bus) { REGISTER.register(bus); }
}
