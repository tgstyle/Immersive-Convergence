package com.immersiveconvergence.client.integration.immersiveengineering;

import com.immersiveconvergence.api.manual.ICManualPage;
import com.immersiveconvergence.api.manual.ICManualTokens;
import com.immersiveconvergence.client.integration.immersiveengineering.manual.IEManualOpener;
import com.immersiveconvergence.core.integration.immersiveengineering.IEMultiblockBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEPage;
import com.immersiveconvergence.core.manual.registry.CodeCategories;

import blusunrize.immersiveengineering.client.manual.ManualElementMultiblock;
import blusunrize.lib.manual.ManualElementCrafting;
import blusunrize.lib.manual.ManualElementImage;
import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.SpecialManualElement;
import blusunrize.lib.manual.Tree;
import blusunrize.lib.manual.utils.ManualRecipeRef;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;

public final class IEManualBridge {
    private static final Pattern CONFIG_TAG = Pattern.compile("<config;(i|d|str);([^;>]+)>");

    private IEManualBridge() {}

    public static void open(@Nullable String bookId, @Nullable String entry, @Nullable String anchor) { IEManualOpener.open(bookId, entry, anchor); }

    public static ResourceLocation categoryLocation(ManualInstance manual, String bookId, String category) {
        return CodeCategories.known(category) ? ManualUtils.getLocationForManual(category, manual) : ResourceLocation.fromNamespaceAndPath(bookId, "category." + (category.indexOf(':') < 0 ? category : category.substring(category.indexOf(':') + 1)));
    }

    public static Tree.InnerNode<ResourceLocation, ManualEntry> node(ManualInstance manual, String bookId, String category) {
        ResourceLocation location = categoryLocation(manual, bookId, category);
        Tree.InnerNode<ResourceLocation, ManualEntry> root = manual.getRoot();
        return root.getSubnode(location).orElseGet(() -> root.getOrCreateSubnode(location, CodeCategories.weight(category)));
    }

    @Nullable public static IEPage build(ManualInstance manual, ICManualPage page) {
        String text = page.key() == null ? "" : resolveConfig(I18n.get("ie.manual.entry." + page.key()));
        return switch (page.kind()) {
            case TEXT -> new IEPage(text, null);
            case CRAFTING -> new IEPage(text, crafting(manual, page.arguments()));
            case IMAGE -> new IEPage(text, image(manual, page.arguments()));
            case MULTIBLOCK -> page.multiblock() == null ? null : new IEPage(text, new ManualElementMultiblock(manual, IEMultiblockBridge.adapt(page.multiblock())));
            case WIDGET -> null;
        };
    }

    private static String resolveConfig(String text) {
        Matcher matcher = CONFIG_TAG.matcher(text);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            Object value = ICManualTokens.configValue(matcher.group(2));
            String replacement = value instanceof Number number && "i".equals(matcher.group(1)) ? Integer.toString(number.intValue()) : value == null ? matcher.group() : String.valueOf(value);
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        return matcher.appendTail(out).toString();
    }

    private static SpecialManualElement crafting(ManualInstance manual, Object[] arguments) {
        ManualRecipeRef[][] rows = new ManualRecipeRef[arguments.length][];
        for (int i = 0; i < arguments.length; i++) {
            ManualRecipeRef ref = arguments[i] instanceof ItemStack stack ? new ManualRecipeRef(stack) : new ManualRecipeRef(ResourceLocation.parse(String.valueOf(arguments[i])));
            rows[i] = new ManualRecipeRef[] {ref};
        }
        return new ManualElementCrafting(manual, rows);
    }

    private static SpecialManualElement image(ManualInstance manual, Object[] arguments) {
        ManualElementImage.ManualImage[] images = new ManualElementImage.ManualImage[arguments.length];
        for (int i = 0; i < arguments.length; i++) {
            String[] parts = String.valueOf(arguments[i]).split(";");
            images[i] = new ManualElementImage.ManualImage(ResourceLocation.parse(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[3]), Integer.parseInt(parts[2]), Integer.parseInt(parts[4]));
        }
        return new ManualElementImage(manual, images);
    }
}
