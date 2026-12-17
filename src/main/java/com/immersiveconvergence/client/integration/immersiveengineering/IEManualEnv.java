package com.immersiveconvergence.client.integration.immersiveengineering;

import com.immersiveconvergence.api.manual.ICManualTokens;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEConfigProbe;
import com.immersiveconvergence.core.manual.compile.CompileEnv;
import com.immersiveconvergence.core.manual.format.TokenFormatter;

import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualInstance.ManualEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.Locale;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SideOnly(Side.CLIENT)
public class IEManualEnv implements CompileEnv {
    private static final Pattern INDEXED = Pattern.compile("^(.*)\\[(\\d+)]$");
    private final ManualInstance manual;
    private final Set<String> ownNames;
    private final List<String> warnings = new ArrayList<>();
    private static final int INDEX_WIDTH = 100;
    private static final String ELLIPSIS = "...";
    private static final String LOCALE_FIELD = "field_135054_a";
    private static final String PROPERTIES_FIELD = "field_135032_a";
    private Map<String, String> translations;

    public IEManualEnv(ManualInstance manual, Set<String> ownNames) {
        this.manual = manual;
        this.ownNames = ownNames;
    }

    public List<String> warnings() { return warnings; }

    @Override
    public int wrap(String ieText, int width) {
        FontRenderer font = manual.fontRenderer;
        boolean unicode = font.getUnicodeFlag();
        font.setUnicodeFlag(true);
        int lines = lineCount(manual.formatText(ieText), width);
        font.setUnicodeFlag(unicode);
        return lines;
    }

    @Override
    public int tableHeight(String[][] rows, String text) {
        FontRenderer font = manual.fontRenderer;
        boolean unicode = font.getUnicodeFlag();
        font.setUnicodeFlag(true);
        boolean hasText = text != null && !text.isEmpty();
        int height = (hasText ? lineCount(manual.formatText(text), 120) : 0) * font.FONT_HEIGHT + 6;
        String[][] cells = new String[rows.length][];
        int[] bars = new int[1];
        for (int i = 0; i < rows.length; i++) {
            cells[i] = new String[rows[i].length];
            for (int j = 0; j < rows[i].length; j++) {
                if (rows[i][j] != null) { cells[i][j] = I18n.format(rows[i][j]); }
            }
            if (rows[i].length - 1 > bars.length) {
                int[] grown = new int[rows[i].length - 1];
                System.arraycopy(bars, 0, grown, 0, bars.length);
                bars = grown;
            }
            for (int j = 0; j < rows[i].length - 1; j++) {
                if (cells[i][j] != null) { bars[j] = Math.max(bars[j], font.getStringWidth(cells[i][j])); }
            }
        }
        int[] offsets = new int[bars.length];
        int x = 0;
        for (int i = 0; i < bars.length; i++) {
            x += bars[i] + 8;
            offsets[i] = x;
        }
        font.setUnicodeFlag(false);
        for (String[] row : cells) {
            int rowLines = 0;
            for (int j = 0; j < row.length; j++) {
                if (row[j] == null) { continue; }
                int width = Math.max(10, 120 - (j > 0 ? offsets[j - 1] : 0));
                rowLines = Math.max(rowLines, font.listFormattedStringToWidth(row[j], width).size());
            }
            height += rowLines * (font.FONT_HEIGHT + 1);
        }
        font.setUnicodeFlag(unicode);
        return height;
    }

    @Override
    public String itemName(String id) {
        Item item = Item.REGISTRY.getObject(new ResourceLocation(id));
        return item == null ? id : new ItemStack(item).getDisplayName();
    }

    @Override
    public boolean entryCompiled(String name) { return ManualHelper.getManual().getEntry(name) != null; }

    @Override
    public String config(String key, String format) {
        Object own = ICManualTokens.configValue(key);
        if (own != null) { return TokenFormatter.format(own, format); }
        String tag = ieTag(key, format);
        if (tag != null) { return tag; }
        Object value = IEConfigProbe.value(key);
        return value == null ? null : TokenFormatter.format(value, format);
    }

    private static String ieTag(String key, String format) {
        if (format == null) { return null; }
        int slash = format.indexOf('/');
        String name = slash < 0 ? format : format.substring(0, slash);
        String argument = slash < 0 ? null : format.substring(slash + 1);
        Matcher indexed = INDEXED.matcher(key);
        if (indexed.matches()) {
            String base = indexed.group(1);
            if (argument != null) { return null; }
            if ("int".equals(name)) { return IEConfigProbe.has('I', base) ? "<config;iA;" + base + ";" + indexed.group(2) + ">" : null; }
            if ("double".equals(name)) { return IEConfigProbe.has('D', base) ? "<config;dA;" + base + ";" + indexed.group(2) + ">" : null; }
            return null;
        }
        switch (name) {
            case "bool":
                if (!IEConfigProbe.has('b', key)) { return null; }
                return argument == null ? "<config;b;" + key + ">" : "<config;b;" + key + ";" + argument.replace('/', ';') + ">";
            case "int":
                return argument == null && IEConfigProbe.has('i', key) ? "<config;i;" + key + ">" : null;
            case "double":
                return argument == null && IEConfigProbe.has('d', key) ? "<config;d;" + key + ">" : null;
            case "ints":
                if (!IEConfigProbe.has('I', key)) { return null; }
                return argument == null ? "<config;iA;" + key + ">" : "<config;iA;" + key + ";l" + argument + ">";
            case "doubles":
                return argument == null && IEConfigProbe.has('D', key) ? "<config;dA;" + key + ">" : null;
            default:
                return null;
        }
    }

    @Override
    public String keybind(String name) {
        for (KeyBinding binding : Minecraft.getMinecraft().gameSettings.keyBindings) {
            if (binding.getKeyDescription().equalsIgnoreCase(name)) { return "<keybind;" + binding.getKeyDescription() + ">"; }
        }
        return name;
    }

    @Override
    public Set<String> takenNames() {
        Set<String> names = new HashSet<>();
        for (ManualEntry entry : ManualHelper.getManual().manualContents.values()) {
            String name = entry.getName().toLowerCase();
            if (!ownNames.contains(name)) { names.add(name); }
        }
        return names;
    }

    @Override
    public String codeTitle(String id) {
        String key = "ie.manual.entry." + id + ".name";
        return I18n.hasKey(key) ? I18n.format(key) : null;
    }

    @Override
    public boolean ensureCategoryKey(String bookId, String rawCategory, String category) {
        String key = "ie.manual.category." + category + ".name";
        if (I18n.hasKey(key)) { return true; }
        if (rawCategory == null) { return false; }
        translations().put(key, fit(ManualText.categoryName(bookId, rawCategory)));
        return true;
    }

    private Map<String, String> translations() {
        if (translations == null) {
            Locale locale = ObfuscationReflectionHelper.getPrivateValue(I18n.class, null, LOCALE_FIELD);
            translations = ObfuscationReflectionHelper.getPrivateValue(Locale.class, locale, PROPERTIES_FIELD);
        }
        return translations;
    }

    private String fit(String title) {
        FontRenderer font = manual.fontRenderer;
        boolean unicode = font.getUnicodeFlag();
        font.setUnicodeFlag(true);
        String bold = TextFormatting.BOLD.toString();
        String fitted = title;
        if (font.getStringWidth(bold + title) > INDEX_WIDTH) {
            fitted = font.trimStringToWidth(bold + title, INDEX_WIDTH - font.getStringWidth(bold + ELLIPSIS)).substring(bold.length()) + ELLIPSIS;
        }
        font.setUnicodeFlag(unicode);
        return fitted;
    }

    @Override
    public void warn(String message) { warnings.add(message); }

    private int lineCount(String text, int width) {
        return manual.fontRenderer.listFormattedStringToWidth(text == null ? "" : text, width).size();
    }
}
