package com.immersiveconvergence.mixin.integration.immersiveengineering.common.blocks.multiblocks.logic;

import com.immersiveconvergence.core.integration.immersiveengineering.IERecipeMissMemo;

import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.AlloySmelterLogic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import java.util.List;
import java.util.function.Supplier;

@Mixin(AlloySmelterLogic.State.class) public abstract class AlloySmelterLogicStateMixin {
    @Unique private final IERecipeMissMemo ic$recipeMemo = new IERecipeMissMemo();

    @WrapOperation(method = "getRecipeForInput()Lblusunrize/immersiveengineering/api/crafting/AlloyRecipe;", at = @At(value = "INVOKE", target = "Ljava/util/function/Supplier;get()Ljava/lang/Object;"), remap = false) private Object ic$skipKnownMiss(Supplier<?> cachedRecipe, Operation<Object> original) {
        IItemHandlerModifiable inventory = ((AlloySmelterLogic.State) (Object) this).getInventory();
        return ic$recipeMemo.find(List.of(), List.of(inventory.getStackInSlot(0), inventory.getStackInSlot(1)), List.of(), () -> original.call(cachedRecipe));
    }
}
