package com.immersiveconvergence.common.recipes;

import com.immersiveconvergence.core.config.ICCommonConfig;

import com.google.gson.JsonObject;
import net.minecraftforge.common.crafting.IConditionFactory;
import net.minecraftforge.common.crafting.JsonContext;
import java.util.function.BooleanSupplier;

@SuppressWarnings("unused") public final class FormationToolEnabledConditionFactory implements IConditionFactory {
    @Override public BooleanSupplier parse(JsonContext context, JsonObject json) { return () -> ICCommonConfig.tools.formationTool_enable; }
}
