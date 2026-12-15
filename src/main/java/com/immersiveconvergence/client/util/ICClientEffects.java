package com.immersiveconvergence.client.util;

import com.immersiveconvergence.api.particles.ICParticleKind;
import com.immersiveconvergence.api.particles.ParticleCampfireSmoke;
import com.immersiveconvergence.api.particles.ParticleColoredSmoke;
import com.immersiveconvergence.api.particles.ParticleFlameCustom;
import com.immersiveconvergence.api.particles.ParticleSmokeCustom;
import com.immersiveconvergence.core.config.ICClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleSmokeNormal;
import net.minecraft.world.World;

public final class ICClientEffects {
    private ICClientEffects() {}

    public static void addParticle(ICParticleKind kind, World world, double x, double y, double z, double vx, double vy, double vz, float r, float g, float b) {
        switch (kind) {
            case COLORED_SMOKE: coloredSmoke(world, x, y, z, vx, vy, vz, r, g, b); break;
            case FLAME_CUSTOM: Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleFlameCustom(world, x, y, z, vx, vy, vz)); break;
            case CAMPFIRE_SMOKE: Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleCampfireSmoke(world, x, y, z, vx, vy, vz)); break;
            case SMOKE_CUSTOM: smokeCustom(world, x, y, z, vx, vy, vz, r, g, b); break;
            case SMOKE_NORMAL: Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleSmokeNormal.Factory().createParticle(0, world, x, y, z, vx, vy, vz)); break;
        }
    }

    private static void coloredSmoke(World world, double x, double y, double z, double vx, double vy, double vz, float r, float g, float b) {
        ParticleColoredSmoke cloud = new ParticleColoredSmoke(world, x, y, z, vx, vy, vz, ICClientConfig.particles.colored_smoke_height);
        cloud.setRBGColorF(r, g, b);
        Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
    }

    private static void smokeCustom(World world, double x, double y, double z, double vx, double vy, double vz, float r, float g, float b) {
        ParticleSmokeCustom cloud = new ParticleSmokeCustom(world, x, y, z, vx, vy, vz, 7);
        cloud.setRBGColorF(r, g, b);
        Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
    }
}
