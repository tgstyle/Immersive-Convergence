package com.immersiveconvergence.core.manual.format;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WidgetSyntax {
    private final String typeId;
    private final String rawArgs;
    private final List<String> positional;
    private final Map<String, String> options;

    private WidgetSyntax(String typeId, String rawArgs, List<String> positional, Map<String, String> options) {
        this.typeId = typeId;
        this.rawArgs = rawArgs;
        this.positional = positional;
        this.options = options;
    }

    public static WidgetSyntax parse(String braceContent) {
        String content = braceContent == null ? "" : braceContent.trim();
        if (content.isEmpty()) { throw new IllegalArgumentException("Empty widget"); }
        int split = 0;
        while (split < content.length() && !Character.isWhitespace(content.charAt(split))) { split++; }
        String typeId = content.substring(0, split);
        String rawArgs = content.substring(split).trim();
        List<String> tokens = new ArrayList<>();
        List<Boolean> quoted = new ArrayList<>();
        tokenize(rawArgs, tokens, quoted);
        List<String> positional = new ArrayList<>();
        Map<String, String> options = new LinkedHashMap<>();
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            int eq = token.indexOf('=');
            if (!quoted.get(i) && eq > 0 && isKey(token.substring(0, eq))) { options.put(token.substring(0, eq), token.substring(eq + 1)); }
            else { positional.add(token); }
        }
        return new WidgetSyntax(typeId, rawArgs, Collections.unmodifiableList(positional), options);
    }

    private static boolean isKey(String key) {
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_' && c != '-') { return false; }
        }
        return true;
    }

    private static void tokenize(String args, List<String> tokens, List<Boolean> quoted) {
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;
        boolean started = false;
        boolean wasQuoted = false;
        int length = args.length();
        for (int i = 0; i <= length; i++) {
            boolean end = i == length;
            char c = end ? ' ' : args.charAt(i);
            if (!end && c == '"') {
                inQuote = !inQuote;
                started = true;
                wasQuoted = true;
            }
            else if (end || !inQuote && Character.isWhitespace(c)) {
                if (started) {
                    tokens.add(current.toString());
                    quoted.add(wasQuoted);
                }
                current.setLength(0);
                started = false;
                wasQuoted = false;
            }
            else {
                current.append(c);
                started = true;
            }
        }
    }

    public static boolean isClosing(String braceContent) {
        if (braceContent == null) { return false; }
        String content = braceContent.trim();
        return content.equals("/box") || content.equals("/table");
    }

    public String typeId() {
        return typeId;
    }

    public String rawArgs() {
        return rawArgs;
    }

    public List<String> positional() {
        return positional;
    }

    public boolean flag(String name) {
        return positional.contains(name);
    }

    public String option(String key) {
        return options.get(key);
    }

    public boolean isBlockLevel() {
        return !"config".equals(typeId) && !"key".equals(typeId) && !"item".equals(typeId);
    }

    public boolean isBlockType() {
        return typeId.equals("box") || typeId.equals("table");
    }
}
