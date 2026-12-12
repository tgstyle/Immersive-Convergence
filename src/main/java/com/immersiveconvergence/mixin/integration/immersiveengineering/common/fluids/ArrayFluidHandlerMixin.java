package com.immersiveconvergence.mixin.integration.immersiveengineering.common.fluids;

import blusunrize.immersiveengineering.common.fluids.ArrayFluidHandler;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ArrayFluidHandler.class) public abstract class ArrayFluidHandlerMixin {
    @WrapWithCondition(method = {"fill(Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/neoforged/neoforge/fluids/capability/IFluidHandler$FluidAction;)I", "drain(Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/neoforged/neoforge/fluids/capability/IFluidHandler$FluidAction;)Lnet/neoforged/neoforge/fluids/FluidStack;", "drain(ILnet/neoforged/neoforge/fluids/capability/IFluidHandler$FluidAction;)Lnet/neoforged/neoforge/fluids/FluidStack;"}, at = @At(value = "INVOKE", target = "Ljava/lang/Runnable;run()V"), require = 3, remap = false) private boolean ic$transferOnExecute(Runnable afterTransfer, @Local(argsOnly = true) IFluidHandler.FluidAction action) { return action.execute(); }
}
