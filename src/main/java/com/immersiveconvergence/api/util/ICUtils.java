package com.immersiveconvergence.api.util;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.core.util.ICLib;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class ICUtils {
    public static final Random RANDOM = new Random();
    public static final RandomSource RANDOM_SOURCE = RandomSource.createNewThreadLocalInstance();
    private static final TagKey<Item> FORMATION_TOOLS = TagKey.create(Registries.ITEM, ICLib.rl("tools/formation"));
    private static final TagKey<Item> TOGGLE_TOOLS = TagKey.create(Registries.ITEM, ICLib.rl("tools/toggle"));
    private static final TagKey<Item> SCREWDRIVERS = TagKey.create(Registries.ITEM, ICLib.rl("tools/screwdrivers"));
    public static final int RECIPE_MEMO_TICKS = 100;

    public static boolean isHammer(ItemStack stack) { return stack.is(FORMATION_TOOLS); }

    public static boolean isScrewdriver(ItemStack stack) { return stack.is(SCREWDRIVERS); }

    public static boolean isToggleTool(ItemStack stack) { return stack.is(TOGGLE_TOOLS); }

    public static void addFutureServerTask(Level level, Runnable task) {
        MinecraftServer server = level.getServer();
        if (server != null) { server.tell(new TickTask(server.getTickCount(), task)); }
    }

    public static void updateObservers(Level level, BlockPos pos) { level.getBlockState(pos).updateNeighbourShapes(level, pos, Block.UPDATE_ALL); }

    public static ItemStack preferredStack(ItemStack[] stacks) {
        if (ICMods.immersiveEngineering()) { return ICBridges.integration().preferredStack(stacks); }
        return Arrays.stream(stacks).min(Comparator.comparing(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()))).orElseThrow(() -> new IllegalArgumentException("Empty array?"));
    }

    public static void consumeOne(NonNullList<ItemStack> slots, int slot) {
        ItemStack stack = slots.get(slot);
        ItemStack container = stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
        stack.shrink(1);
        if (stack.isEmpty()) { slots.set(slot, container); }
    }

    @Nullable public static DyeColor dyeColor(ItemStack stack) {
        for (DyeColor color : DyeColor.values()) { if (stack.is(color.getTag())) { return color; } }
        return null;
    }

    public static boolean acceptsMatchingFluid(ItemStack stack, IFluidTank tank) {
        IFluidHandler handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null || handler.getTanks() == 0) { return false; }
        FluidStack contents = handler.getFluidInTank(0);
        if (contents.isEmpty()) { return false; }
        return tank.getFluidAmount() <= 0 || FluidStack.isSameFluid(contents, tank.getFluid());
    }
}
