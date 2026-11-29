package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.api.manual.ICManualTokens;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.TokenFormatter;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

public final class ManualText {
    private static final String CODE_CATEGORY_KEY = "ie.manual.category.";
    public static final String ICON_PREFIX = "  ";

    private ManualText() {}

    private static Item resolve(String itemId) {
        ResourceLocation location = ResourceLocation.tryParse(itemId);
        return location == null || !ForgeRegistries.ITEMS.containsKey(location) ? null : ForgeRegistries.ITEMS.getValue(location);
    }

    public static ItemStack stack(String itemId) {
        Item item = itemId == null ? null : resolve(itemId);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static String itemName(String itemId) {
        if (itemId == null) { return null; }
        Item item = resolve(itemId);
        return item == null ? itemId : new ItemStack(item).getHoverName().getString();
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
        if (I18n.exists(key)) { return I18n.get(key); }
        int colon = categoryId.indexOf(':');
        String path = colon < 0 ? categoryId : categoryId.substring(colon + 1);
        String codeKey = CODE_CATEGORY_KEY + path + ".name";
        return I18n.exists(codeKey) ? I18n.get(codeKey) : path;
    }

    public static String language() { return Minecraft.getInstance().getLanguageManager().getSelected().toLowerCase(Locale.ROOT); }

    public static String entryTitle(LoadedEntry entry) {
        String title = entry.document(language()).frontMatter().title();
        return title == null || title.isEmpty() ? entry.id() : title;
    }
}
