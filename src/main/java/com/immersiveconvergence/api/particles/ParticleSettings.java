package com.immersiveconvergence.api.particles;

import com.immersiveconvergence.core.config.ICClientConfig;

import java.util.function.BooleanSupplier;

@SuppressWarnings("unused") public class ParticleSettings {
    public static final double COLORED_SMOKE_HEIGHT_DEFAULT = 0.7;
    public static BooleanSupplier particleCollide = () -> ICClientConfig.particles.collide;
}
