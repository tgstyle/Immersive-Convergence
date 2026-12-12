package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.multiblocks.logic;

import com.immersiveconvergence.core.integration.immersiveengineering.IRecipeMissMemoHolder;

import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.api.multiblocks.blocks.env.IMultiblockContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.MetalPressLogic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;

@Mixin(MetalPressLogic.class) public abstract class MetalPressLogicMixin {
    @WrapOperation(method = "onEntityCollision(Lblusunrize/immersiveengineering/api/multiblocks/blocks/env/IMultiblockContext;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lblusunrize/immersiveengineering/api/crafting/MetalPressRecipe;findRecipe(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/item/crafting/RecipeHolder;"), remap = false) private RecipeHolder<MetalPressRecipe> ic$skipKnownMiss(ItemStack mold, ItemStack input, Level world, Operation<RecipeHolder<MetalPressRecipe>> original, @Local(argsOnly = true) IMultiblockContext<MetalPressLogic.State> ctx) { return ((IRecipeMissMemoHolder) ctx.getState()).ic$recipeMemo().find(List.of(mold), List.of(input), List.of(), () -> original.call(mold, input, world)); }
}
