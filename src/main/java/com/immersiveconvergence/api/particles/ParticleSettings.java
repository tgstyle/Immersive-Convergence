package com.immersiveconvergence.api.particles;

import com.immersiveconvergence.core.config.ICClientConfig;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

public class ParticleSettings {
    public static BooleanSupplier particleCollide = () -> ICClientConfig.particleCollide;
    public static DoubleSupplier coloredSmokeHeight = () -> ICClientConfig.coloredSmokeHeight;
    public static DoubleSupplier customSmokeHeight = () -> ICClientConfig.customSmokeHeight;
}
