package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.api.particles.ColoredSmoke;
import com.immersiveconvergence.core.util.ICLib;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nonnull;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ICParticles {
    public static final DeferredRegister<ParticleType<?>> REGISTER = DeferredRegister.create(Registries.PARTICLE_TYPE, ICLib.MODID);
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColoredSmoke>> COLORED_SMOKE = REGISTER.register("colored_smoke", () -> new ParticleType<>(false) {
        @Override @Nonnull public MapCodec<ColoredSmoke> codec() { return ColoredSmoke.CODEC; }

        @Override @Nonnull public StreamCodec<? super RegistryFriendlyByteBuf, ColoredSmoke> streamCodec() { return ColoredSmoke.STREAM_CODEC; }
    });
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SMOKE_CUSTOM = REGISTER.register("smoke_custom", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CAMPFIRE_SMOKE = REGISTER.register("campfire_smoke", () -> new SimpleParticleType(true));

    public static void init(IEventBus bus) {
        ColoredSmoke.typeSupplier = COLORED_SMOKE::get;
        REGISTER.register(bus);
    }
}
