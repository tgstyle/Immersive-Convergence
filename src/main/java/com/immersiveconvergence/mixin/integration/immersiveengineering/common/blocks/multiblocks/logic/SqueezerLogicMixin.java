package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.multiblocks.logic;

import com.immersiveconvergence.core.integration.immersiveengineering.IRecipeMissMemoHolder;

import blusunrize.immersiveengineering.api.crafting.SqueezerRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.SqueezerLogic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;

@Mixin(SqueezerLogic.class) public abstract class SqueezerLogicMixin {
    @WrapOperation(method = "enqueueProcesses(Lblusunrize/immersiveengineering/common/blocks/multiblocks/logic/SqueezerLogic$State;Lnet/minecraft/world/level/Level;)V", at = @At(value = "INVOKE", target = "Lblusunrize/immersiveengineering/api/crafting/SqueezerRecipe;findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/RecipeHolder;"), remap = false) private RecipeHolder<SqueezerRecipe> ic$skipKnownMiss(Level level, ItemStack input, Operation<RecipeHolder<SqueezerRecipe>> original, @Local(argsOnly = true) SqueezerLogic.State state) { return ((IRecipeMissMemoHolder) state).ic$recipeMemo().find(List.of(), List.of(input), List.of(), () -> original.call(level, input)); }
}
