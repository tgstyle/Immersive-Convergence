package com.immersiveconvergence.mixin.world.level.levelgen.structure.templatesystem;

import com.immersiveconvergence.api.multiblock.ICBlockTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructureTemplateManager.class) public abstract class StructureTemplateManagerMixin {
    @Inject(method = "readStructure(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;", at = @At("HEAD")) private void ic$resolveTagPalettes(CompoundTag nbt, CallbackInfoReturnable<StructureTemplate> cir) { ICBlockTags.resolve(nbt); }
}
