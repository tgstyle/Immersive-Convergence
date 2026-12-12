package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.multiblocks.logic;

import com.immersiveconvergence.core.integration.immersiveengineering.IRecipeMissMemoHolder;

import blusunrize.immersiveengineering.api.crafting.RefineryRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.RefineryLogic;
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

@Mixin(RefineryLogic.class) public abstract class RefineryLogicMixin {
    @WrapOperation(method = "tryEnqueueProcess(Lblusunrize/immersiveengineering/common/blocks/multiblocks/logic/RefineryLogic$State;Lnet/minecraft/world/level/Level;)V", at = @At(value = "INVOKE", target = "Lblusunrize/immersiveengineering/api/crafting/RefineryRecipe;findRecipe(Lnet/minecraft/world/level/Level;Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/RecipeHolder;"), remap = false) private RecipeHolder<RefineryRecipe> ic$skipKnownMiss(Level level, FluidStack input0, FluidStack input1, ItemStack catalyst, Operation<RecipeHolder<RefineryRecipe>> original, @Local(argsOnly = true) RefineryLogic.State state) { return ((IRecipeMissMemoHolder) state).ic$recipeMemo().find(List.of(), List.of(catalyst), List.of(input0, input1), () -> original.call(level, input0, input1, catalyst)); }
}
