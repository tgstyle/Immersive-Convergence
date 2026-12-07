package com.immersiveconvergence.api.client;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import java.util.List;

public class ICSoundEvent extends SoundEvent {
    public final SoundCategory soundCategory;

    public ICSoundEvent(ResourceLocation name, SoundCategory soundCategory) {
        super(name);
        this.soundCategory = soundCategory;
        setRegistryName(name);
    }

    public static ICSoundEvent create(String modid, String name, List<ICSoundEvent> list) {
        ICSoundEvent event = new ICSoundEvent(new ResourceLocation(modid, name), SoundCategory.BLOCKS);
        list.add(event);
        return event;
    }

    public static void registerAll(List<ICSoundEvent> list) { for (ICSoundEvent event : list) { ForgeRegistries.SOUND_EVENTS.register(event); } }

    public void playOnce(BlockPos pos, float volume, float pitch) { ICSoundHandler.playOnce(pos, this, soundCategory, volume, pitch); }

    public void playRepeating(BlockPos pos, float volume, float pitch) { ICSoundHandler.playRepeating(pos, this, soundCategory, volume, pitch); }
}
