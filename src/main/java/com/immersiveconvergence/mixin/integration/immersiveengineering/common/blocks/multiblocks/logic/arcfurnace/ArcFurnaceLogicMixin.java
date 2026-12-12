package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.multiblocks.logic.arcfurnace;

import com.immersiveconvergence.core.integration.immersiveengineering.IRecipeMissMemoHolder;

import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.arcfurnace.ArcFurnaceLogic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;

@Mixin(ArcFurnaceLogic.class) public abstract class ArcFurnaceLogicMixin {
    @WrapOperation(method = "enqueueProcesses(Lblusunrize/immersiveengineering/common/blocks/multiblocks/logic/arcfurnace/ArcFurnaceLogic$State;Lnet/minecraft/world/level/Level;)V", at = @At(value = "INVOKE", target = "Lblusunrize/immersiveengineering/api/crafting/ArcFurnaceRecipe;findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/NonNullList;)Lnet/minecraft/world/item/crafting/RecipeHolder;"), remap = false) private RecipeHolder<ArcFurnaceRecipe> ic$skipKnownMiss(Level level, ItemStack input, NonNullList<ItemStack> additives, Operation<RecipeHolder<ArcFurnaceRecipe>> original, @Local(argsOnly = true) ArcFurnaceLogic.State state) { return ((IRecipeMissMemoHolder) state).ic$recipeMemo().find(additives, List.of(input), List.of(), () -> original.call(level, input, additives)); }
}
