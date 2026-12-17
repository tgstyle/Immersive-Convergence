package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.api.capability.HeatCapabilities;
import com.immersiveconvergence.api.capability.MechanicalCapabilities;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelCreativeBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelMetalBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelOpenBlockEntity;
import com.immersiveconvergence.common.blocks.metal.barrel.logic.BarrelSteelBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.CreativeEnergySourceBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.HeatCreativeBlockEntity;
import com.immersiveconvergence.common.blocks.metal.logic.RotorCreativeBlockEntity;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;
import javax.annotation.Nullable;

@SuppressWarnings("DataFlowIssue") public class ICBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ICLib.MODID);

    public static final Supplier<BlockEntityType<RotorCreativeBlockEntity>> ROTOR_CREATIVE = REGISTER.register(
            "rotor_creative",
            () -> BlockEntityType.Builder.of(RotorCreativeBlockEntity::new, ICBlocks.ROTOR_CREATIVE.get()).build(null)
    );

    public static final Supplier<BlockEntityType<HeatCreativeBlockEntity>> HEAT_CREATIVE = REGISTER.register(
            "heat_creative",
            () -> BlockEntityType.Builder.of(HeatCreativeBlockEntity::new, ICBlocks.HEAT_CREATIVE.get()).build(null)
    );

    @Nullable public static final Supplier<BlockEntityType<CreativeEnergySourceBlockEntity>> CREATIVE_ENERGY_SOURCE = ICBlocks.CREATIVE_ENERGY_SOURCE == null ? null : REGISTER.register(
            "creative_energy_source",
            () -> BlockEntityType.Builder.of(CreativeEnergySourceBlockEntity::new, ICBlocks.CREATIVE_ENERGY_SOURCE.get()).build(null)
    );

    @Nullable public static final Supplier<BlockEntityType<BarrelCreativeBlockEntity>> BARREL_CREATIVE = ICBlocks.BARREL_CREATIVE == null ? null : REGISTER.register(
            "barrel_creative",
            () -> BlockEntityType.Builder.of(BarrelCreativeBlockEntity::new, ICBlocks.BARREL_CREATIVE.get()).build(null)
    );

    @Nullable public static final Supplier<BlockEntityType<BarrelOpenBlockEntity>> BARREL_OPEN = ICBlocks.BARREL_OPEN == null ? null : REGISTER.register(
            "barrel_open",
            () -> BlockEntityType.Builder.of(BarrelOpenBlockEntity::new, ICBlocks.BARREL_OPEN.get()).build(null)
    );

    @Nullable public static final Supplier<BlockEntityType<BarrelSteelBlockEntity>> BARREL_STEEL = ICBlocks.BARREL_STEEL == null ? null : REGISTER.register(
            "barrel_steel",
            () -> BlockEntityType.Builder.of(BarrelSteelBlockEntity::new, ICBlocks.BARREL_STEEL.get()).build(null)
    );

    @Nullable public static final Supplier<BlockEntityType<BarrelMetalBlockEntity>> BARREL_METAL = ICBlocks.BARREL_METAL == null ? null : REGISTER.register(
            "barrel_metal",
            () -> BlockEntityType.Builder.of(BarrelMetalBlockEntity::new, ICBlocks.BARREL_METAL.get()).build(null)
    );

    public static void init(IEventBus bus) { REGISTER.register(bus); }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(MechanicalCapabilities.MECHANICAL_PROVIDER, ROTOR_CREATIVE.get(), RotorCreativeBlockEntity::getMechanicalProvider);
        event.registerBlockEntity(HeatCapabilities.HEAT_PROVIDER, HEAT_CREATIVE.get(), (be, side) -> be.getHeatProvider());
        if (CREATIVE_ENERGY_SOURCE != null) { event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CREATIVE_ENERGY_SOURCE.get(), CreativeEnergySourceBlockEntity::getEnergyStorage); }
        if (BARREL_CREATIVE != null) { event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BARREL_CREATIVE.get(), (be, side) -> be.getFluidHandler()); }
        if (BARREL_OPEN != null) { event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BARREL_OPEN.get(), BarrelOpenBlockEntity::getFluidHandler); }
        if (BARREL_STEEL != null) { event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BARREL_STEEL.get(), BarrelSteelBlockEntity::getFluidHandler); }
        if (BARREL_METAL != null) { event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BARREL_METAL.get(), BarrelMetalBlockEntity::getFluidHandler); }
    }
}
