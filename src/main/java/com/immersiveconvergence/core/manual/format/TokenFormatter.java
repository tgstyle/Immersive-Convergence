package com.immersiveconvergence.core.manual.format;

import java.lang.reflect.Array;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TokenFormatter {
    private TokenFormatter() {
    }

    public static String format(Object value, String formatName) {
        return format(value, formatName, Locale.ROOT);
    }

    public static String format(Object value, String formatName, Locale locale) {
        if (formatName == null) { return String.valueOf(value); }
        int slash = formatName.indexOf('/');
        String name = slash < 0 ? formatName : formatName.substring(0, slash);
        String argument = slash < 0 ? null : formatName.substring(slash + 1);
        switch (name) {
            case "int":
                return formatInt(value, locale);
            case "fluid":
                return formatInt(value, locale) + " mB";
            case "rf":
                return formatInt(value, locale) + " Flux/t";
            case "percent":
                return formatPercent(value, locale);
            case "double":
                return formatDouble(value, locale);
            case "bool":
                return formatBool(value, argument);
            case "ints":
            case "doubles":
                return formatList(value, "doubles".equals(name), argument, locale);
            default:
                return String.valueOf(value);
        }
    }

    private static String formatInt(Object value, Locale locale) {
        if (!(value instanceof Number)) { return String.valueOf(value); }
        NumberFormat format = NumberFormat.getIntegerInstance(locale);
        format.setGroupingUsed(true);
        return format.format(((Number) value).longValue());
    }

    private static String formatDouble(Object value, Locale locale) {
        if (!(value instanceof Number)) { return String.valueOf(value); }
        return new DecimalFormat("##0.0##", DecimalFormatSymbols.getInstance(locale)).format(((Number) value).doubleValue());
    }

    private static String formatPercent(Object value, Locale locale) {
        if (!(value instanceof Number)) { return String.valueOf(value); }
        return new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(locale)).format(((Number) value).doubleValue() * 100.0) + "%";
    }

    private static String formatBool(Object value, String argument) {
        if (argument == null) { return String.valueOf(value); }
        int slash = argument.indexOf('/');
        String yes = slash < 0 ? argument : argument.substring(0, slash);
        String no = slash < 0 ? "" : argument.substring(slash + 1);
        return Boolean.parseBoolean(String.valueOf(value)) ? yes : no;
    }

    private static String formatList(Object value, boolean decimals, String argument, Locale locale) {
        if (value == null || !value.getClass().isArray()) { return String.valueOf(value); }
        int length = Array.getLength(value);
        int limit = length;
        if (argument != null) {
            try { limit = Math.min(length, Integer.parseInt(argument.trim())); }
            catch (NumberFormatException ignored) {
            }
        }
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            Object element = Array.get(value, i);
            parts.add(decimals ? formatDouble(element, locale) : String.valueOf(element));
        }
        return String.join(", ", parts);
    }
}
