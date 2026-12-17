package com.immersiveconvergence.core.registration;

import com.immersiveconvergence.api.worldgen.ICOres;
import com.immersiveconvergence.common.worldgen.ICOreRetrogen;
import com.immersiveconvergence.core.util.ICLib;

import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ICOreWorldGen {
    public static final DeferredRegister<PlacementModifierType<?>> REGISTER = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, ICLib.MODID);
    public static final RegistryObject<PlacementModifierType<OreDimensions>> ORE_DIMENSIONS = REGISTER.register("ore_dimensions", () -> () -> Codec.unit(OreDimensions.INSTANCE));

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
        MinecraftForge.EVENT_BUS.register(new ICOreRetrogen());
    }

    public static final class OreDimensions extends PlacementModifier {
        public static final OreDimensions INSTANCE = new OreDimensions();

        private OreDimensions() {}

        @Override
        @Nonnull
        public Stream<BlockPos> getPositions(@Nonnull PlacementContext ctx, @Nonnull RandomSource random, @Nonnull BlockPos pos) {
            Optional<PlacedFeature> top = ctx.topFeature();
            if (top.isEmpty()) { return Stream.of(pos); }
            ResourceLocation key = ctx.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE).getKey(top.get());
            if (key == null) { return Stream.of(pos); }
            ICOres.ICOreSet set = ICOres.forMod(key.getNamespace());
            if (set == null) { return Stream.of(pos); }
            return set.settings().dimensions().contains(ctx.getLevel().getLevel().dimension().location()) ? Stream.of(pos) : Stream.empty();
        }

        @Override
        @Nonnull
        public PlacementModifierType<?> type() { return ORE_DIMENSIONS.get(); }
    }
}
