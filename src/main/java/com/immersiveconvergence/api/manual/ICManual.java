package com.immersiveconvergence.api.manual;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.manual.client.ICRecipeRenderer;
import com.immersiveconvergence.api.multiblock.MultiblockHandler.IMultiblock;
import com.immersiveconvergence.core.config.ICClientConfig;
import com.immersiveconvergence.core.manual.registry.ManualOpener;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused") public final class ICManual {
    public static final String CAT_GENERAL = "general";
    public static final String CAT_CONSTRUCTION = "construction";
    public static final String CAT_ENERGY = "energy";
    public static final String CAT_MACHINES = "machines";
    public static final String CAT_TOOLS = "tools";

    private static final List<ICManualEntry> PENDING = new ArrayList<>();

    private ICManual() {}

    public static boolean available() { return ICMods.immersiveEngineering(); }

    public static boolean ownBook() { return !available() || ICClientConfig.useOwnBookWithIE; }

    public static void addEntry(String name, String category, ICManualPage... pages) {
        ICManualEntry.Builder builder = ICManualEntry.builder(name).category(category);
        for (ICManualPage page : pages) { builder.page(page); }
        ICManualEntry entry = builder.build();
        if (ManualRegistry.get().book(ICLib.MODID) != null) {
            ManualRegistry.get().registerEntry(ICLib.MODID, entry);
        }
        else {
            PENDING.add(entry);
        }
    }

    public static void registerBook(ICBook book) {
        ManualRegistry registry = ManualRegistry.get();
        registry.registerBook(book);
        if (ICLib.MODID.equals(book.id())) {
            for (ICManualEntry entry : PENDING) { registry.registerEntry(book.id(), entry); }
            PENDING.clear();
        }
    }

    public static void registerWidgetType(ICManualWidgetType type) { ManualRegistry.get().registerWidgetType(type); }

    public static void registerRecipeRenderer(ICRecipeRenderer renderer) { ManualRegistry.get().registerRecipeRenderer(renderer); }

    public static ICManualPage text(String key) { return ICManualPage.text(key); }

    public static ICManualPage multiblock(String key, IMultiblock multiblock) { return ICManualPage.multiblock(key, multiblock); }

    public static ICManualPage crafting(String key, Object... stacks) { return ICManualPage.crafting(key, stacks); }

    public static ICManualPage image(String key, String... images) { return ICManualPage.image(key, images); }

    public static void open(String bookId) { open(bookId, null, null); }

    public static void open(ItemStack stack) { open(ICLib.MODID, null, null); }

    public static void open(String bookId, String entry, String anchor) {
        if (!ownBook()) {
            ICBridges.integration().openManual(bookId, entry, anchor);
            return;
        }
        ManualOpener opener = ManualRegistry.get().opener();
        if (opener == null) { return; }
        opener.open(bookId, entry, anchor);
    }
}
