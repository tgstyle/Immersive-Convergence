package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.api.manual.ICManualTokens;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.TokenFormatter;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.Locale;

public final class ManualText {
    private static final String CODE_CATEGORY_KEY = "ie.manual.category.";
    public static final String ICON_PREFIX = "  ";

    private ManualText() {}

    private static Item resolve(String itemId) {
        ResourceLocation location = new ResourceLocation(itemId);
        Item item = Item.REGISTRY.getObject(location);
        if (item == null || (item == Items.AIR && !location.equals(Items.AIR.getRegistryName()))) { return null; }
        return item;
    }

    public static ItemStack stack(String itemId) {
        Item item = itemId == null ? null : resolve(itemId);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static String itemName(String itemId) {
        if (itemId == null) { return null; }
        Item item = resolve(itemId);
        return item == null ? itemId : new ItemStack(item).getDisplayName();
    }

    public static String display(ManualSpan span) {
        if (span.kind() == ManualSpan.Kind.ITEM) {
            String name = itemName(span.text());
            return name == null || resolve(span.text()) == null ? name : ICON_PREFIX + name;
        }
        if (span.kind() == ManualSpan.Kind.CONFIG) {
            Object value = ICManualTokens.configValue(span.key());
            if (value != null) { return TokenFormatter.format(value, span.format()); }
        }
        if (span.text() != null) { return span.text(); }
        return span.key() != null ? span.key() : "";
    }

    public static String categoryKey(String bookId, String categoryId) {
        int colon = categoryId.indexOf(':');
        String path = colon < 0 ? categoryId : categoryId.substring(colon + 1);
        return "manual." + bookId + ".category." + path;
    }

    public static String categoryName(String bookId, String categoryId) {
        String key = categoryKey(bookId, categoryId);
        if (I18n.hasKey(key)) { return I18n.format(key); }
        int colon = categoryId.indexOf(':');
        String path = colon < 0 ? categoryId : categoryId.substring(colon + 1);
        String codeKey = CODE_CATEGORY_KEY + path + ".name";
        return I18n.hasKey(codeKey) ? I18n.format(codeKey) : path;
    }

    public static String language() { return Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode().toLowerCase(Locale.ROOT); }

    public static String entryTitle(LoadedEntry entry) {
        String title = entry.document(language()).frontMatter().title();
        return title == null || title.isEmpty() ? entry.id() : title;
    }
}
