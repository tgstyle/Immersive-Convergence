package com.immersiveconvergence.core.manual.format;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ManualParser {
    private static final String FENCE = "---";
    private static final Pattern HEADING = Pattern.compile("^(#{1,3}) +(.*)$");
    private static final Pattern BULLET = Pattern.compile("^( *)[-*] +(.*)$");
    private static final Pattern ORDERED = Pattern.compile("^( *)(\\d+\\.) +(.*)$");
    private static final String BULLET_MARK = "•";

    public static final class ManualFormatException extends RuntimeException {
        private final int line;

        public ManualFormatException(int line, String message) {
            super("Line " + line + ": " + message);
            this.line = line;
        }

        public int line() {
            return line;
        }
    }

    private final String[] lines;
    private final List<ManualBlock> blocks = new ArrayList<>();
    private final StringBuilder paragraph = new StringBuilder();
    private int frontMatterEnd = -1;

    private ManualParser(String[] lines) {
        this.lines = lines;
    }

    public static ManualDocument parse(String text) {
        String normalized = (text == null ? "" : text).replace("\r\n", "\n");
        ManualParser parser = new ManualParser(normalized.split("\n", -1));
        FrontMatter frontMatter = parser.readFrontMatter();
        parser.readBlocks(parser.frontMatterEnd + 1);
        return new ManualDocument(frontMatter, parser.blocks);
    }

    private FrontMatter readFrontMatter() {
        if (!lines[0].equals(FENCE)) { return FrontMatter.parse(Collections.emptyList()); }
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].equals(FENCE)) {
                frontMatterEnd = i;
                try { return FrontMatter.parse(Arrays.asList(lines).subList(1, i)); }
                catch (IllegalArgumentException e) { throw new ManualFormatException(1, e.getMessage()); }
            }
        }
        throw new ManualFormatException(1, "Front matter is not closed with ---");
    }

    private void readBlocks(int start) {
        int i = start;
        while (i < lines.length) { i = readLine(i); }
        flushParagraph();
    }

    private int readLine(int index) {
        String line = lines[index];
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            flushParagraph();
            return index + 1;
        }
        WidgetSyntax widget = loneWidget(trimmed);
        if (widget != null && widget.isBlockLevel()) {
            flushParagraph();
            return readWidget(index, widget);
        }
        if (widget == null && readStructured(line)) { return index + 1; }
        addText(trimmed);
        return index + 1;
    }

    private boolean readStructured(String line) {
        Matcher heading = HEADING.matcher(line);
        if (heading.matches()) {
            flushParagraph();
            blocks.add(ManualBlock.heading(InlineParser.parse(heading.group(2).trim()), null));
            return true;
        }
        Matcher bullet = BULLET.matcher(line);
        if (bullet.matches()) {
            addListItem(bullet.group(1), BULLET_MARK, bullet.group(2));
            return true;
        }
        Matcher ordered = ORDERED.matcher(line);
        if (ordered.matches()) {
            addListItem(ordered.group(1), ordered.group(2), ordered.group(3));
            return true;
        }
        return false;
    }

    private void addListItem(String indent, String marker, String text) {
        flushParagraph();
        blocks.add(ManualBlock.listItem(indent.length() / 2, marker, InlineParser.parse(text.trim())));
    }

    private int readWidget(int index, WidgetSyntax widget) {
        if (!widget.isBlockType()) {
            blocks.add(ManualBlock.widget(widget, Collections.emptyList()));
            return index + 1;
        }
        String closing = "/" + widget.typeId();
        List<String> body = new ArrayList<>();
        for (int i = index + 1; i < lines.length; i++) {
            if (closing.equals(braceContent(lines[i].trim()))) {
                blocks.add(ManualBlock.widget(widget, body));
                return i + 1;
            }
            body.add(lines[i]);
        }
        throw new ManualFormatException(index + 1, "Missing {" + closing + "} for {" + widget.typeId() + "}");
    }

    private static String braceContent(String trimmed) {
        if (trimmed.length() < 2 || trimmed.charAt(0) != '{' || trimmed.indexOf('}') != trimmed.length() - 1) { return null; }
        String content = trimmed.substring(1, trimmed.length() - 1);
        return content.indexOf('{') >= 0 ? null : content.trim();
    }

    private static WidgetSyntax loneWidget(String trimmed) {
        String content = braceContent(trimmed);
        if (content == null || content.isEmpty() || WidgetSyntax.isClosing(content)) { return null; }
        try { return WidgetSyntax.parse(content); }
        catch (IllegalArgumentException e) { return null; }
    }

    private void addText(String trimmed) {
        if (paragraph.length() > 0) { paragraph.append(' '); }
        paragraph.append(trimmed);
    }

    private void flushParagraph() {
        if (paragraph.length() > 0) {
            blocks.add(ManualBlock.paragraph(InlineParser.parse(paragraph.toString())));
            paragraph.setLength(0);
        }
    }
}
