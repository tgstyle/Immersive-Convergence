package com.immersiveconvergence.api.client;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.common.model.IModelPart;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.model.Models;
import net.minecraftforge.common.model.TRSRTransformation;

import java.util.Optional;
import java.util.Set;

@SuppressWarnings("unused") public final class ICObjParts {
    public static final String BODY = "cube";
    private static final String PREFIX = BODY + "_";

    private ICObjParts() {}

    public static String part(String name) { return PREFIX + name; }

    public static IModel flipV(IModel model) { return model.process(ImmutableMap.of("flip-v", "true")); }

    public static IModel obj(ResourceLocation location) { return flipV(ModelLoaderRegistry.getModelOrMissing(location)); }

    public static IBakedModel bake(IModel model, String part, IModelState rest) { return model.bake(only(ImmutableSet.of(part), rest), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter()); }

    public static IModelState moved(TRSRTransformation transform) { return part -> part.isPresent() ? Optional.empty() : Optional.of(transform); }

    public static Optional<TRSRTransformation> hidden(IModelPart part, Set<String> visible) {
        UnmodifiableIterator<String> path = Models.getParts(part);
        return path.hasNext() && !visible.contains(path.next()) ? Optional.of(TRSRTransformation.identity()) : Optional.empty();
    }

    public static IModelState only(Set<String> shown, IModelState rest) {
        return part -> {
            if (!part.isPresent() || part.get() instanceof ItemCameraTransforms.TransformType) { return rest.apply(part); }
            return hidden(part.get(), shown);
        };
    }
}
