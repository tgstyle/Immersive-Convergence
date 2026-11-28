package com.immersiveconvergence.common.recipes;

import com.immersiveconvergence.common.blocks.types.ICBlockType_MetalBarrel;

import com.google.gson.JsonObject;
import net.minecraft.util.JsonUtils;
import net.minecraftforge.common.crafting.IConditionFactory;
import net.minecraftforge.common.crafting.JsonContext;
import java.util.Locale;
import java.util.function.BooleanSupplier;

@SuppressWarnings("unused") public final class BarrelEnabledConditionFactory implements IConditionFactory {
    @Override public BooleanSupplier parse(JsonContext context, JsonObject json) { return ICBlockType_MetalBarrel.valueOf(JsonUtils.getString(json, "barrel").toUpperCase(Locale.ENGLISH))::enabled; }
}
