package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.multiblocks.logic.bottlingmachine;

import com.immersiveconvergence.core.integration.immersiveengineering.IRecipeMissMemoHolder;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.multiblocks.blocks.env.IMultiblockContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.bottling_machine.BottlingMachineLogic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;

@Mixin(BottlingMachineLogic.class) public abstract class BottlingMachineLogicMixin {
    @WrapOperation(method = "onEntityCollision(Lblusunrize/immersiveengineering/api/multiblocks/blocks/env/IMultiblockContext;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lblusunrize/immersiveengineering/api/crafting/BottlingMachineRecipe;findRecipe(Lnet/minecraft/world/level/Level;Lnet/neoforged/neoforge/fluids/FluidStack;[Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/RecipeHolder;"), remap = false) private RecipeHolder<BottlingMachineRecipe> ic$skipKnownMiss(Level level, FluidStack fluid, ItemStack[] input, Operation<RecipeHolder<BottlingMachineRecipe>> original, @Local(argsOnly = true) IMultiblockContext<BottlingMachineLogic.State> ctx) { return ((IRecipeMissMemoHolder) ctx.getState()).ic$recipeMemo().find(List.of(), List.of(input), List.of(fluid), () -> original.call(level, fluid, input)); }
}
