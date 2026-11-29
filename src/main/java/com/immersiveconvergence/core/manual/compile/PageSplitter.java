package com.immersiveconvergence.core.manual.compile;

import com.immersiveconvergence.core.manual.format.ManualBlock;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.layout.TableLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PageSplitter {

    public static final int BODY_HEIGHT = 148;
    private static final int PAGE_WIDTH = 120;
    private static final int LINE_STEP = 9;
    private static final int CRAFTING_RESERVED = 62;
    private static final int SMELTING_RESERVED = 40;
    private static final int IMAGE_GAP = 5;
    private static final int MAX_IMAGE_WIDTH = 110;
    private static final String BREAK = "<br>";
    private static final String SEPARATOR = BREAK + BREAK;
    private static final String BOLD = "§l";
    private static final Pattern SIZE = Pattern.compile("(\\d+)x(\\d+)");

    public static final class Result {

        private final List<CompiledPage> pages;
        private final Map<String, Integer> anchorPages;

        private Result(List<CompiledPage> pages, Map<String, Integer> anchorPages) {
            this.pages = Collections.unmodifiableList(pages);
            this.anchorPages = Collections.unmodifiableMap(anchorPages);
        }

        public List<CompiledPage> pages() {
            return pages;
        }

        public Map<String, Integer> anchorPages() {
            return anchorPages;
        }
    }

    private final CompileEnv env;
    private final TextEmitter emitter;
    private List<CompiledPage> pages = new ArrayList<>();
    private Map<String, Integer> anchors = new LinkedHashMap<>();
    private String pending = "";

    public PageSplitter(CompileEnv env, TextEmitter emitter) {
        this.env = env;
        this.emitter = emitter;
    }

    public Result split(List<ManualBlock> blocks) {
        pages = new ArrayList<>();
        anchors = new LinkedHashMap<>();
        pending = "";
        for (ManualBlock block : blocks) { place(block); }
        flushText();
        return new Result(pages, anchors);
    }

    private void place(ManualBlock block) {
        if (block.kind() == ManualBlock.Kind.WIDGET) { widget(block); }
        else if (block.kind() == ManualBlock.Kind.HEADING) { addText(emitter.block(block), block.anchor()); }
        else { addText(emitter.block(block), null); }
    }

    private void widget(ManualBlock block) {
        WidgetSyntax syntax = block.widget();
        switch (syntax.typeId()) {
            case "box":
                addText(emitter.box(block), null);
                break;
            case "recipe":
                recipe(syntax);
                break;
            case "image":
                image(syntax);
                break;
            case "table":
                table(syntax, block.body());
                break;
            case "multiblock":
                multiblock(syntax);
                break;
            default:
                drop(syntax);
                break;
        }
    }

    private void recipe(WidgetSyntax syntax) {
        List<String> args = syntax.positional();
        String kind = args.isEmpty() ? "" : args.getFirst();
        if (args.size() < 2) { drop(syntax); }
        else if (kind.equals("crafting")) { pages.add(CompiledPage.crafting(textAbove(BODY_HEIGHT - CRAFTING_RESERVED), Collections.singletonList(args.get(1)))); }
        else if (kind.equals("smelting")) { pages.add(CompiledPage.smelting(textAbove(BODY_HEIGHT - SMELTING_RESERVED), Collections.singletonList(args.get(1)))); }
        else { drop(syntax); }
    }

    private void image(WidgetSyntax syntax) {
        List<String> args = syntax.positional();
        Matcher size = args.size() > 1 ? SIZE.matcher(args.get(1)) : null;
        if (size == null || !size.matches() || Integer.parseInt(size.group(1)) <= 0 || Integer.parseInt(size.group(2)) <= 0) {
            drop(syntax);
            return;
        }
        int width = Integer.parseInt(size.group(1));
        int height = Integer.parseInt(size.group(2));
        int drawW = Math.min(width, MAX_IMAGE_WIDTH);
        int drawH = width > MAX_IMAGE_WIDTH ? Math.max(1, Math.round(height * (float) drawW / width)) : height;
        String caption = String.join(" ", args.subList(Math.min(2, args.size()), args.size()));
        if (env.wrap(caption, PAGE_WIDTH) * LINE_STEP > BODY_HEIGHT - (drawH + IMAGE_GAP)) { env.warn("image " + args.getFirst() + " caption does not fit beside the image"); }
        flushText();
        pages.add(CompiledPage.image(caption, args.getFirst(), drawW, drawH));
    }

    private void multiblock(WidgetSyntax syntax) {
        List<String> args = syntax.positional();
        if (args.isEmpty()) {
            drop(syntax);
            return;
        }
        flushText();
        pages.add(CompiledPage.multiblock("", args.getFirst()));
    }

    private void drop(WidgetSyntax syntax) {
        env.warn("widget " + syntax.typeId() + " " + syntax.rawArgs() + " dropped");
    }

    private String textAbove(int capacity) {
        if (pending.isEmpty()) { return ""; }
        if (env.wrap(pending, PAGE_WIDTH) * LINE_STEP > capacity) {
            flushText();
            return "";
        }
        String text = pending;
        pending = "";
        return text;
    }

    private void table(WidgetSyntax syntax, List<String> body) {
        boolean header = syntax.flag("header") || syntax.option("header") != null && !"false".equals(syntax.option("header"));
        List<List<String>> raw = new ArrayList<>();
        int widest = 0;
        for (String line : body) {
            if (line.trim().isEmpty()) { continue; }
            List<String> cells = TableLayout.split(line.trim());
            widest = Math.max(widest, cells.size());
            raw.add(cells);
        }
        if (raw.isEmpty()) {
            drop(syntax);
            return;
        }
        int columns = Math.max(1, columnCount(syntax.option("cols"), widest));
        String[][] rows = new String[raw.size()][columns];
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < columns; c++) {
                String cell = c < raw.get(r).size() ? emitter.cell(raw.get(r).get(c)) : "";
                rows[r][c] = header && r == 0 ? BOLD + cell : cell;
            }
        }
        tablePages(rows, header);
    }

    private void tablePages(String[][] rows, boolean header) {
        String lead = pending;
        pending = "";
        int index = header ? 1 : 0;
        do {
            int remaining = rows.length - index;
            int count = fittingRows(rows, header, index, lead);
            if (count == 0 && remaining > 0 && !lead.isEmpty()) {
                pages.add(CompiledPage.text(lead));
                lead = "";
                count = fittingRows(rows, header, index, lead);
            }
            count = Math.clamp(count, Math.min(1, remaining), remaining);
            pages.add(CompiledPage.table(lead, slice(rows, header, index, count)));
            lead = "";
            index += count;
        } while (index < rows.length);
    }

    private int fittingRows(String[][] rows, boolean header, int from, String lead) {
        int count = 0;
        while (from + count < rows.length && env.tableHeight(slice(rows, header, from, count + 1), lead) <= BODY_HEIGHT) { count++; }
        return count;
    }

    private static String[][] slice(String[][] rows, boolean header, int from, int count) {
        int lead = header ? 1 : 0;
        String[][] slice = new String[count + lead][];
        if (header) { slice[0] = rows[0]; }
        System.arraycopy(rows, from, slice, lead, count);
        return slice;
    }

    private static int columnCount(String option, int widest) {
        if (option == null) { return widest; }
        try {
            return Integer.parseInt(option.trim());
        }
        catch (NumberFormatException e) {
            return widest;
        }
    }

    private void addText(String text, String anchor) {
        if (text.trim().isEmpty()) {
            mark(anchor);
            return;
        }
        String remaining = text;
        String pendingAnchor = anchor;
        while (!remaining.trim().isEmpty()) {
            String joined = join(pending, remaining);
            if (fits(joined)) {
                pending = joined;
                mark(pendingAnchor);
                return;
            }
            List<String> words = words(remaining);
            int count = fittingWords(words, join(pending, ""));
            if (count == 0 && !pending.isEmpty()) {
                flushText();
                continue;
            }
            count = Math.max(1, count);
            String piece = String.join(" ", words.subList(0, count));
            pending = join(pending, piece);
            mark(pendingAnchor);
            pendingAnchor = null;
            if (count >= words.size()) { return; }
            String format = TextEmitter.openFormat(piece);
            flushText();
            remaining = format + String.join(" ", words.subList(count, words.size()));
        }
    }

    private int fittingWords(List<String> words, String prefix) {
        StringBuilder candidate = new StringBuilder(prefix);
        int count = 0;
        for (String word : words) {
            candidate.append(count == 0 ? "" : " ").append(word);
            if (!fits(candidate.toString())) { break; }
            count++;
        }
        return count;
    }

    private boolean fits(String text) {
        return env.wrap(text, PAGE_WIDTH) * LINE_STEP <= BODY_HEIGHT;
    }

    private static String join(String first, String second) {
        return first.isEmpty() || first.endsWith(BREAK) ? first + second : first + SEPARATOR + second;
    }

    private void mark(String anchor) {
        if (anchor != null) { anchors.putIfAbsent(anchor, pages.size()); }
    }

    private void flushText() {
        if (pending.isEmpty()) { return; }
        pages.add(CompiledPage.text(pending));
        pending = "";
    }

    private static List<String> words(String text) {
        List<String> words = new ArrayList<>();
        int length = text.length();
        int lead = 0;
        while (lead < length && text.charAt(lead) == ' ') { lead++; }
        StringBuilder word = new StringBuilder(text.substring(0, lead));
        char closer = 0;
        for (int i = lead; i < length; i++) {
            char c = text.charAt(i);
            if (closer != 0) {
                if (c == closer) { closer = 0; }
            }
            else if (c == '<') { closer = '>'; }
            else if (c == '@' && i + 1 < length && text.charAt(i + 1) == '{') {
                closer = '}';
                word.append(c);
                i++;
                c = '{';
            }
            else if (c == ' ') {
                if (!word.isEmpty()) { words.add(word.toString()); }
                word.setLength(0);
                continue;
            }
            word.append(c);
        }
        if (!word.isEmpty()) { words.add(word.toString()); }
        return words;
    }
}
