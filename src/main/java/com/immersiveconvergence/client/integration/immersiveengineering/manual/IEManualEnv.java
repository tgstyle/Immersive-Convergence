package com.immersiveconvergence.client.integration.immersiveengineering.manual;

import com.immersiveconvergence.api.manual.ICManualTokens;
import com.immersiveconvergence.client.integration.immersiveengineering.IEManualBridge;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEManualNames;
import com.immersiveconvergence.core.manual.compile.CompileEnv;
import com.immersiveconvergence.core.manual.format.TokenFormatter;

import blusunrize.immersiveengineering.client.manual.IEManualInstance;
import blusunrize.lib.manual.ManualInstance;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IEManualEnv implements CompileEnv {
    private static final Pattern INDEXED = Pattern.compile("^(.*)\\[(\\d+)]$");
    private static final int TABLE_WIDTH = 120;
    private static final int LINE_STEP = 10;
    private final ManualInstance manual;
    private final List<String> warnings = new ArrayList<>();

    public IEManualEnv(ManualInstance manual) { this.manual = manual; }

    public List<String> warnings() { return warnings; }

    @Override public int wrap(String ieText, int width) { return lineCount(manual.formatText(ieText), width); }

    @Override public int tableHeight(String[][] rows, String text) {
        Font font = manual.fontRenderer();
        boolean hasText = text != null && !text.isEmpty();
        int height = (hasText ? lineCount(manual.formatText(text), TABLE_WIDTH) : 0) * font.lineHeight + 6;
        int[] bars = new int[1];
        for (String[] row : rows) {
            if (row.length - 1 > bars.length) { bars = Arrays.copyOf(bars, row.length - 1); }
            for (int j = 0; j < row.length - 1; j++) {
                if (row[j] != null) { bars[j] = Math.max(bars[j], font.width(Component.literal(row[j]))); }
            }
        }
        int[] offsets = new int[bars.length];
        int x = 0;
        for (int i = 0; i < bars.length; i++) {
            x += bars[i] + 8;
            offsets[i] = x;
        }
        for (String[] row : rows) {
            for (int j = 1; j < row.length; j++) {
                if (row[j] == null) { continue; }
                int width = Math.max(10, TABLE_WIDTH - offsets[j - 1]);
                height += font.split(Component.literal(row[j]), width).size() * LINE_STEP;
            }
        }
        return height;
    }

    @Override public String itemName(String id) { return ManualText.itemName(id); }

    @Override public boolean entryCompiled(String name) { return IEManualNames.hasName(name); }

    @Override public String config(String key, String format) {
        Object own = ICManualTokens.configValue(key);
        if (own != null) { return TokenFormatter.format(own, format); }
        String tag = ieTag(key, format);
        return tag != null ? tag : direct(key, format);
    }

    private Object ieValue(String key) {
        if (!(manual instanceof IEManualInstance ie)) { return null; }
        for (Function<String, Object> getter : ie.configGetters) {
            Object value;
            try {
                value = getter.apply(key);
            }
            catch (IllegalStateException e) {
                return null;
            }
            if (value != null) { return value; }
        }
        return null;
    }

    private static boolean ints(Object value) {
        return value instanceof List<?> list && !list.isEmpty() && list.stream().allMatch(Integer.class::isInstance);
    }

    private String direct(String key, String format) {
        Matcher indexed = INDEXED.matcher(key);
        if (!indexed.matches()) {
            Object value = ieValue(key);
            return value == null ? null : TokenFormatter.format(value, format);
        }
        int index = Integer.parseInt(indexed.group(2));
        return ieValue(indexed.group(1)) instanceof List<?> list && index < list.size() ? TokenFormatter.format(list.get(index), format) : null;
    }

    private String ieTag(String key, String format) {
        if (format == null) { return null; }
        int slash = format.indexOf('/');
        String name = slash < 0 ? format : format.substring(0, slash);
        String argument = slash < 0 ? null : format.substring(slash + 1);
        Matcher indexed = INDEXED.matcher(key);
        if (indexed.matches()) {
            boolean listOfInts = argument == null && "int".equals(name) && ints(ieValue(indexed.group(1)));
            return listOfInts ? "<config;iA;" + indexed.group(1) + ";" + indexed.group(2) + ">" : null;
        }
        Object value = ieValue(key);
        return switch (name) {
            case "bool" -> !(value instanceof Boolean) ? null : argument == null ? "<config;b;" + key + ">" : "<config;b;" + key + ";" + argument.replace('/', ';') + ">";
            case "int" -> argument == null && value instanceof Integer ? "<config;i;" + key + ">" : null;
            case "double" -> argument == null && value instanceof Double ? "<config;d;" + key + ">" : null;
            case "ints" -> !ints(value) ? null : argument == null ? "<config;iA;" + key + ">" : "<config;iA;" + key + ";l" + argument + ">";
            default -> null;
        };
    }

    @Override public String keybind(String name) {
        for (KeyMapping binding : Minecraft.getInstance().options.keyMappings) {
            if (binding.getName().equalsIgnoreCase(name)) { return "<keybind;" + binding.getName() + ">"; }
        }
        return name;
    }

    @Override public Set<String> takenNames() { return Collections.emptySet(); }

    @Override public String codeTitle(String id) {
        String key = "ie.manual.entry." + id + ".name";
        return I18n.exists(key) ? I18n.get(key) : null;
    }

    @Override public boolean ensureCategoryKey(String bookId, String rawCategory, String category) {
        ResourceLocation location = IEManualBridge.categoryLocation(manual, bookId, category);
        return I18n.exists("manual." + location.toString().replace(':', '.'));
    }

    @Override public void warn(String message) { warnings.add(message); }

    private int lineCount(String text, int width) { return manual.fontRenderer().split(Component.literal(text == null ? "" : text), width).size(); }
}
