package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.metal;

import com.immersiveconvergence.core.integration.immersiveengineering.IERecipeMissMemo;

import blusunrize.immersiveengineering.common.blocks.metal.ClocheBlockEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;
import java.util.function.Supplier;

@Mixin(ClocheBlockEntity.class) public abstract class ClocheBlockEntityMixin {
    @Unique private final IERecipeMissMemo ic$recipeMemo = new IERecipeMissMemo();

    @WrapOperation(method = "tickServer()V", at = @At(value = "INVOKE", target = "Ljava/util/function/Supplier;get()Ljava/lang/Object;"), remap = false) private Object ic$skipKnownMiss(Supplier<?> cachedRecipe, Operation<Object> original, @Local(ordinal = 0) ItemStack seed, @Local(ordinal = 1) ItemStack soil) { return ic$recipeMemo.find(List.of(), List.of(seed, soil), List.of(((ClocheBlockEntity) (Object) this).tank.getFluid()), () -> original.call(cachedRecipe)); }
}
