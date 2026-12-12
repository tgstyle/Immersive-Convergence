package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.multiblocks.logic;

import com.immersiveconvergence.core.integration.immersiveengineering.IRecipeMissMemoHolder;

import blusunrize.immersiveengineering.api.crafting.FermenterRecipe;
import blusunrize.immersiveengineering.api.multiblocks.blocks.env.IMultiblockContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.FermenterLogic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;

@Mixin(FermenterLogic.class) public abstract class FermenterLogicMixin {
    @WrapOperation(method = "enqueueNewProcesses(Lblusunrize/immersiveengineering/api/multiblocks/blocks/env/IMultiblockContext;)Z", at = @At(value = "INVOKE", target = "Lblusunrize/immersiveengineering/api/crafting/FermenterRecipe;findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/RecipeHolder;"), remap = false) private RecipeHolder<FermenterRecipe> ic$skipKnownMiss(Level level, ItemStack input, Operation<RecipeHolder<FermenterRecipe>> original, @Local(argsOnly = true) IMultiblockContext<FermenterLogic.State> ctx) { return ((IRecipeMissMemoHolder) ctx.getState()).ic$recipeMemo().find(List.of(), List.of(input), List.of(), () -> original.call(level, input)); }
}
