package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.api.manual.ICManualEntry;
import com.immersiveconvergence.api.manual.ICManualMultiblocks;
import com.immersiveconvergence.api.manual.ICManualPage;
import com.immersiveconvergence.api.multiblock.ICMultiblock;
import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.core.manual.format.ManualDocument;
import com.immersiveconvergence.core.manual.format.ManualParser;
import com.immersiveconvergence.core.manual.registry.CodeCategories;
import com.immersiveconvergence.core.manual.registry.CodeContent;
import com.immersiveconvergence.core.manual.registry.ICMultiblockAdapter;
import com.immersiveconvergence.core.manual.registry.ManualRecipes;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CodeEntryDocuments {
    private static final String ENTRY_KEY = "ie.manual.entry.";
    private static final String BREAK = "\n\n";
    private static final String ICON = ImmersiveConvergence.MODID + ":manual";
    private static final String ESCAPED = "\\*[{";
    private static final Pattern LINE_START = Pattern.compile("^( *)(?:(-(?= )|#(?=#* ))|(\\d+)\\.(?= ))", Pattern.MULTILINE);

    private CodeEntryDocuments() {}

    public static CodeContent build(String bookId, List<ICManualEntry> entries) {
        Map<String, ICManualCategory> categories = new LinkedHashMap<>();
        Map<String, String> categoryIcons = new LinkedHashMap<>();
        Map<String, ManualDocument> documents = new LinkedHashMap<>();
        for (int i = 0; i < entries.size(); i++) {
            ICManualEntry entry = entries.get(i);
            if (!entry.enabled().getAsBoolean()) { continue; }
            String category = CodeCategories.qualify(bookId, entry.category());
            try { documents.put(entry.id(), ManualParser.parse(text(entry, category, i))); }
            catch (ManualParser.ManualFormatException e) {
                ICLogger.error("Manual code entry " + entry.id() + " could not be converted: " + e.getMessage());
                continue;
            }
            categories.computeIfAbsent(category, id -> new ICManualCategory(id, CodeCategories.weight(entry.category()), ICON));
            String icon = icon(entry);
            if (icon != null) { categoryIcons.putIfAbsent(category, icon); }
        }
        categoryIcons.forEach((id, icon) -> categories.computeIfPresent(id, (key, plain) -> new ICManualCategory(key, plain.order(), icon)));
        return new CodeContent(new ArrayList<>(categories.values()), documents);
    }

    private static String text(ICManualEntry entry, String category, int index) {
        StringBuilder text = new StringBuilder("---\ntitle: ");
        String id = entry.id();
        text.append(I18n.hasKey(ENTRY_KEY + id + ".name") ? I18n.format(ENTRY_KEY + id + ".name") : id).append('\n');
        if (I18n.hasKey(ENTRY_KEY + id + ".subtext")) { text.append("subtitle: ").append(I18n.format(ENTRY_KEY + id + ".subtext")).append('\n'); }
        String icon = icon(entry);
        if (icon != null) { text.append("icon: ").append(icon).append('\n'); }
        text.append("category: ").append(category).append("\norder: ").append(entry.order() + index).append("\n---");
        for (ICManualPage page : entry.pages()) { page(entry, page, text); }
        return text.append('\n').toString();
    }

    private static String icon(ICManualEntry entry) {
        for (ICManualPage page : entry.pages()) {
            if (page.kind() != ICManualPage.Kind.CRAFTING) { continue; }
            for (Object argument : page.arguments()) {
                if (argument instanceof ItemStack && !((ItemStack) argument).isEmpty()) { return ManualRecipes.reference((ItemStack) argument); }
            }
            return null;
        }
        return null;
    }

    private static void page(ICManualEntry entry, ICManualPage page, StringBuilder text) {
        if (page.kind() == ICManualPage.Kind.WIDGET) {
            String args = page.args();
            text.append(BREAK).append('{').append(page.typeId()).append(args == null || args.isEmpty() ? "" : " " + args).append('}');
            return;
        }
        if (page.key() != null) { text.append(BREAK).append(markup(I18n.format(ENTRY_KEY + page.key()))); }
        switch (page.kind()) {
            case MULTIBLOCK:
                ICMultiblock multiblock = page.multiblock();
                if (multiblock == null) { break; }
                String id = new ResourceLocation(multiblock.getUniqueName()).toString();
                if (ICManualMultiblocks.get(id) == null) { ICManualMultiblocks.register(new ResourceLocation(id), ICMultiblockAdapter.adapt(multiblock)); }
                text.append(BREAK).append("{multiblock ").append(id).append('}');
                break;
            case CRAFTING:
                for (Object argument : page.arguments()) { crafting(entry, argument, text); }
                break;
            case IMAGE:
                for (Object argument : page.arguments()) { image(String.valueOf(argument), text); }
                break;
            default:
                break;
        }
    }

    private static void crafting(ICManualEntry entry, Object argument, StringBuilder text) {
        if (argument instanceof ItemStack) { text.append(BREAK).append("{recipe crafting ").append(ManualRecipes.reference((ItemStack) argument)).append('}'); }
        else { ICLogger.warn("Manual entry " + entry.id() + " has a crafting argument that is not an item stack: " + argument); }
    }

    private static void image(String argument, StringBuilder text) {
        String[] parts = argument.split(";");
        text.append(BREAK).append("{image ").append(parts[0]);
        if (parts.length >= 5) {
            try { text.append(' ').append(Integer.parseInt(parts[3]) - Integer.parseInt(parts[1])).append('x').append(Integer.parseInt(parts[4]) - Integer.parseInt(parts[2])); }
            catch (NumberFormatException e) { ICLogger.warn("Manual image " + argument + " has no numeric size"); }
        }
        text.append('}');
    }

    static String markup(String ie) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < ie.length()) {
            char c = ie.charAt(i);
            int end = c == '<' ? ie.indexOf('>', i) : -1;
            String converted = end > i ? tag(ie.substring(i + 1, end)) : null;
            if (converted != null) {
                out.append(converted);
                i = end + 1;
                continue;
            }
            if (ESCAPED.indexOf(c) >= 0) { out.append('\\'); }
            out.append(c);
            i++;
        }
        return lineStart(out.toString());
    }

    private static String tag(String body) {
        String[] parts = body.split(";");
        switch (parts[0]) {
            case "br":
                return parts.length == 1 ? "<br>" : null;
            case "config":
                return parts.length >= 3 ? config(parts) : null;
            case "link":
                return parts.length >= 3 ? "[" + parts[2].replace("]", "\\]") + "](" + parts[1] + ")" : null;
            case "keybind":
                return parts.length >= 2 ? "{key " + parts[1] + "}" : null;
            default:
                return null;
        }
    }

    private static String config(String[] parts) {
        String key = parts[2];
        switch (parts[1]) {
            case "i":
                return "{config " + key + ":int}";
            case "d":
                return "{config " + key + ":double}";
            case "b":
                return "{config " + key + ":bool" + (parts.length > 3 ? "/" + String.join("/", Arrays.copyOfRange(parts, 3, parts.length)) : "") + "}";
            case "iA":
                return parts.length > 3 ? "?" : "{config " + key + ":ints}";
            case "dA":
                return parts.length > 3 ? "?" : "{config " + key + ":doubles}";
            default:
                return null;
        }
    }

    private static String lineStart(String text) {
        Matcher matcher = LINE_START.matcher(text);
        StringBuffer out = new StringBuffer();
        while (matcher.find()) { matcher.appendReplacement(out, Matcher.quoteReplacement(matcher.group(1) + (matcher.group(2) != null ? "\\" + matcher.group(2) : matcher.group(3) + "\\."))); }
        matcher.appendTail(out);
        return out.toString();
    }
}
