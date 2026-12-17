package com.immersiveconvergence.api.util;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.multiblock.util.CapabilityReference;
import com.immersiveconvergence.api.multiblock.util.DirectionalBlockPos;
import com.immersiveconvergence.core.util.ICLib;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;
import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.JsonUtils;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;

public class ICUtils {
    public static final Random RANDOM = new Random();
    public static final RandomSource RANDOM_SOURCE = RandomSource.createNewThreadLocalInstance();
    private static final TagKey<Item> FORMATION_TOOLS = TagKey.create(Registries.ITEM, ICLib.rl("tools/formation"));
    private static final TagKey<Item> TOGGLE_TOOLS = TagKey.create(Registries.ITEM, ICLib.rl("tools/toggle"));
    private static final TagKey<Item> SCREWDRIVERS = TagKey.create(Registries.ITEM, ICLib.rl("tools/screwdrivers"));
    private static final Gson GSON = new Gson();
    public static final int RECIPE_MEMO_TICKS = 100;

    public static FluidStack fluidStack(JsonObject json, String key) { return jsonDeserializeFluidStack(GsonHelper.getAsJsonObject(json, key)); }

    @Nullable public static FluidStack optionalFluidStack(JsonObject json, String key) { return json.has(key) ? fluidStack(json, key) : null; }

    public static FluidStack jsonDeserializeFluidStack(JsonObject jsonObject) {
        FluidStack fluidStack = new FluidStack(Objects.requireNonNull(ForgeRegistries.FLUIDS.getValue(ResourceLocation.parse(GsonHelper.getAsString(jsonObject, "fluid")))),GsonHelper.getAsInt(jsonObject, "amount"));
        if (GsonHelper.isValidNode(jsonObject, "tag")) { fluidStack.setTag(JsonUtils.readNBT(jsonObject, "tag")); }
        return fluidStack;
    }

    public static JsonElement jsonSerializeFluidStack(FluidStack fluidStack) {
        if (fluidStack == null) { return JsonNull.INSTANCE; }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("fluid", Objects.requireNonNull(ForgeRegistries.FLUIDS.getKey(fluidStack.getFluid())).toString());
        jsonObject.addProperty("amount", fluidStack.getAmount());
        if (fluidStack.hasTag()) { jsonObject.addProperty("tag", String.valueOf(fluidStack.getTag())); }
        return jsonObject;
    }

    public static CompoundTag parseNbtFromJson(JsonElement jsonElement) throws CommandSyntaxException { return TagParser.parseTag(jsonElement.isJsonObject() ? GSON.toJson(jsonElement) : jsonElement.getAsString()); }

    public static ItemStack preferredStack(ItemStack[] stacks) {
        if (ICMods.immersiveEngineering()) { return ICBridges.integration().preferredStack(stacks); }
        return Arrays.stream(stacks).min(Comparator.comparing(stack -> Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(stack.getItem())))).orElseThrow(() -> new IllegalArgumentException("Empty array?"));
    }

    public static boolean isHammer(ItemStack stack) { return stack.is(FORMATION_TOOLS); }

    public static boolean isScrewdriver(ItemStack stack) { return stack.is(SCREWDRIVERS); }

    public static boolean isToggleTool(ItemStack stack) { return stack.is(TOGGLE_TOOLS); }

    public static void addFutureServerTask(Level level, Runnable task) {
        MinecraftServer server = level.getServer();
        if (server != null) { server.tell(new TickTask(server.getTickCount(), task)); }
    }

    public static void updateObservers(Level level, BlockPos pos) { level.getBlockState(pos).updateNeighbourShapes(level, pos, Block.UPDATE_ALL); }

    public static <T> CapabilityReference<T> forNeighbor(BlockEntity local, Capability<T> cap, @Nonnull Direction side) { return CapabilityReference.forBlockEntityAt(local, () -> new DirectionalBlockPos(local.getBlockPos().relative(side), side.getOpposite()), cap); }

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
        return FluidUtil.getFluidHandler(stack).map(handler -> acceptsFirst(handler, tank)).orElse(false);
    }

    private static boolean acceptsFirst(IFluidHandler handler, IFluidTank tank) {
        if (handler.getTanks() == 0) { return false; }
        FluidStack contents = handler.getFluidInTank(0);
        if (contents.isEmpty()) { return false; }
        return tank.getFluidAmount() <= 0 || contents.isFluidEqual(tank.getFluid());
    }
}
