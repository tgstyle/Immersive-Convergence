package com.immersiveconvergence.mixin.world.gen.structure.template;

import com.immersiveconvergence.api.multiblock.ICBlockTags;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.gen.structure.template.Template;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Template.class) public abstract class MixinTemplate {
    @Redirect(method = "read(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTUtil;readBlockState(Lnet/minecraft/nbt/NBTTagCompound;)Lnet/minecraft/block/state/IBlockState;")) private IBlockState redirectReadBlockState(NBTTagCompound tag) { return ICBlockTags.resolve(tag); }
}
