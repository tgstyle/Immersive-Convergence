package com.immersiveconvergence.core.integration.immersiveengineering;

import com.immersiveconvergence.api.multiblock.MultiblockRegistry;

import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class IEHammerForming {
    private static final String PERMISSION = "multiblockPermission";
    private static final String INTERDICTION = "multiblockInterdiction";

    public static InteractionResult tryForm(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        Direction side = context.getClickedFace();
        List<ResourceLocation> permitted = names(stack, PERMISSION, player, "permission");
        if (ItemNBTHelper.hasKey(stack, PERMISSION) && permitted == null) { return InteractionResult.FAIL; }
        List<ResourceLocation> interdicted = names(stack, INTERDICTION, player, "interdiction");
        if (ItemNBTHelper.hasKey(stack, INTERDICTION) && interdicted == null) { return InteractionResult.FAIL; }
        Direction multiblockSide = side.getAxis() == Direction.Axis.Y && player != null ? Direction.fromYRot(player.getYRot()).getOpposite() : side;
        Predicate<ResourceLocation> allowed = name -> permitted != null ? permitted.contains(name) : interdicted == null || !interdicted.contains(name);
        return MultiblockRegistry.formFirstMatching(context.getLevel(), context.getClickedPos(), multiblockSide, player, stack, allowed) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Nullable private static List<ResourceLocation> names(ItemStack stack, String key, @Nullable Player player, String prefix) {
        if (!ItemNBTHelper.hasKey(stack, key)) { return null; }
        ListTag data = stack.getOrCreateTag().getList(key, Tag.TAG_STRING);
        List<ResourceLocation> result = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            String entry = data.getString(i);
            ResourceLocation name = ResourceLocation.tryParse(entry);
            if (name == null || MultiblockHandler.getByUniqueName(name) == null) {
                if (player != null && !player.level().isClientSide) { player.displayClientMessage(Component.literal("Invalid " + prefix + " entry: " + entry), false); }
                return null;
            }
            result.add(name);
        }
        return result;
    }
}
