package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.api.particles.ColoredSmoke;
import com.immersiveconvergence.core.util.ICLib;

import com.mojang.serialization.Codec;
import javax.annotation.Nonnull;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ICParticles {
    public static final DeferredRegister<ParticleType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, ICLib.MODID);
    public static final RegistryObject<ParticleType<ColoredSmoke>> COLORED_SMOKE = REGISTER.register("colored_smoke", () -> new ParticleType<>(false, ColoredSmoke.DESERIALIZER) {
        @Override @Nonnull public Codec<ColoredSmoke> codec() { return ColoredSmoke.CODEC; }
    });
    public static final RegistryObject<SimpleParticleType> SMOKE_CUSTOM = REGISTER.register("smoke_custom", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> CAMPFIRE_SMOKE = REGISTER.register("campfire_smoke", () -> new SimpleParticleType(true));

    public static void init(IEventBus bus) {
        ColoredSmoke.typeSupplier = COLORED_SMOKE::get;
        REGISTER.register(bus);
    }
}
