package com.immersiveconvergence.core.manual.search;

import com.immersiveconvergence.core.manual.format.ManualBlock;
import com.immersiveconvergence.core.manual.format.ManualDocument;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public final class SearchIndex {
    private static final int SNIPPET_LENGTH = 60;
    private static final int WEIGHT_TITLE = 100;
    private static final int WEIGHT_HEADING = 40;
    private static final int WEIGHT_SUBTITLE = 30;
    private static final int WEIGHT_BODY = 10;

    private final Map<String, Entry> entries = new LinkedHashMap<>();

    public void add(String entryId, ManualDocument doc, Function<String, String> resolveItemName) { add(entryId, doc, resolveItemName, block -> null); }

    public void add(String entryId, ManualDocument doc, Function<String, String> resolveItemName, Function<ManualBlock, String> widgetText) {
        remove(entryId);
        Entry entry = new Entry(entryId, doc.frontMatter().title() == null ? "" : doc.frontMatter().title());
        entry.addSegment(doc.frontMatter().title(), WEIGHT_TITLE);
        entry.addSegment(doc.frontMatter().subtitle(), WEIGHT_SUBTITLE);
        for (ManualBlock block : doc.blocks()) {
            switch (block.kind()) {
                case WIDGET:
                    addWidget(entry, block, resolveItemName, widgetText);
                    break;
                case HEADING:
                    addText(entry, block, WEIGHT_HEADING, resolveItemName);
                    break;
                default:
                    addText(entry, block, WEIGHT_BODY, resolveItemName);
                    break;
            }
        }
        entries.put(entryId, entry);
    }

    public void remove(String entryId) {
        entries.remove(entryId);
    }

    public List<SearchHit> search(String query, int limit) {
        List<SearchHit> hits = new ArrayList<>();
        List<Term> terms = parseQuery(query);
        if (terms.isEmpty() || limit <= 0) { return hits; }
        List<Match> matches = new ArrayList<>();
        for (Entry entry : entries.values()) {
            Match match = entry.match(terms);
            if (match != null) { matches.add(match); }
        }
        matches.sort(Comparator.<Match>comparingInt(m -> -m.hit.score())
                .thenComparing(m -> m.title, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(m -> m.hit.entryId()));
        for (int i = 0; i < matches.size() && i < limit; i++) { hits.add(matches.get(i).hit); }
        return hits;
    }

    private static void addText(Entry entry, ManualBlock block, int weight, Function<String, String> resolveItemName) {
        StringBuilder text = new StringBuilder();
        List<String> names = new ArrayList<>();
        for (ManualSpan span : block.spans()) {
            switch (span.kind()) {
                case TEXT:
                case LINK:
                    if (span.text() != null) { text.append(span.text()); }
                    break;
                case BREAK:
                    text.append('\n');
                    break;
                case ITEM:
                    names.add(itemName(resolveItemName, span.text()));
                    break;
                default:
                    break;
            }
        }
        entry.addSegment(text.toString(), weight);
        for (String name : names) { entry.addSegment(name, WEIGHT_BODY); }
    }

    private static void addWidget(Entry entry, ManualBlock block, Function<String, String> resolveItemName, Function<ManualBlock, String> widgetText) {
        WidgetSyntax widget = block.widget();
        if (widget == null) { return; }
        if (widget.typeId().equals("box")) {
            for (String line : block.body()) { entry.addSegment(line, WEIGHT_BODY); }
        }
        else if (widget.typeId().equals("table")) {
            for (String line : block.body()) {
                for (String cell : line.split(" \\| ")) { entry.addSegment(cell, WEIGHT_BODY); }
            }
        }
        else if (widget.typeId().equals("image")) {
            String caption = widget.option("caption");
            if (caption == null && widget.positional().size() > 1) { caption = String.join(" ", widget.positional().subList(1, widget.positional().size())); }
            entry.addSegment(caption, WEIGHT_BODY);
        }
        else if (widget.typeId().equals("item") && !widget.positional().isEmpty()) { entry.addSegment(itemName(resolveItemName, widget.positional().get(0)), WEIGHT_BODY); }
        else if (!widget.typeId().equals("item") && widgetText != null) { entry.addSegment(widgetText.apply(block), WEIGHT_BODY); }
    }

    private static String itemName(Function<String, String> resolveItemName, String id) {
        return resolveItemName == null || id == null ? null : resolveItemName.apply(id);
    }

    private static List<Term> parseQuery(String query) {
        List<Term> terms = new ArrayList<>();
        if (query == null) { return terms; }
        Folded folded = fold(query);
        List<int[]> tokens = tokenize(folded.text);
        Term run = null;
        int runEnd = -1;
        for (int[] token : tokens) {
            String text = folded.text.substring(token[0], token[1]);
            if (token[2] == 1) {
                if (run != null && runEnd == token[0]) { run.text += text; }
                else {
                    run = new Term(text, true);
                    terms.add(run);
                }
                runEnd = token[1];
            }
            else {
                run = null;
                terms.add(new Term(text, false));
            }
        }
        return terms;
    }

    private static List<int[]> tokenize(String text) {
        List<int[]> tokens = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            int width = Character.charCount(cp);
            if (isCjk(cp)) {
                tokens.add(new int[] {i, i + width, 1});
                i += width;
            }
            else if (Character.isLetterOrDigit(cp)) {
                int end = i + width;
                while (end < text.length()) {
                    int next = text.codePointAt(end);
                    if (isCjk(next) || !Character.isLetterOrDigit(next)) { break; }
                    end += Character.charCount(next);
                }
                tokens.add(new int[] {i, end, 0});
                i = end;
            }
            else { i += width; }
        }
        return tokens;
    }

    private static boolean isCjk(int cp) {
        Character.UnicodeScript script = Character.UnicodeScript.of(cp);
        return script == Character.UnicodeScript.HAN || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA || script == Character.UnicodeScript.HANGUL;
    }

    private static Folded fold(String original) {
        StringBuilder text = new StringBuilder();
        List<Integer> from = new ArrayList<>();
        List<Integer> to = new ArrayList<>();
        int i = 0;
        while (i < original.length()) {
            int cp = original.codePointAt(i);
            int width = Character.charCount(cp);
            String piece = new String(Character.toChars(cp)).toLowerCase(Locale.ROOT).replace("ß", "ss");
            piece = Normalizer.normalize(piece, Normalizer.Form.NFD);
            for (int j = 0; j < piece.length(); j++) {
                char c = piece.charAt(j);
                int type = Character.getType(c);
                if (type == Character.NON_SPACING_MARK || type == Character.ENCLOSING_MARK || type == Character.COMBINING_SPACING_MARK) { continue; }
                text.append(c);
                from.add(i);
                to.add(i + width);
            }
            i += width;
        }
        Folded folded = new Folded();
        folded.text = text.toString();
        folded.from = new int[from.size()];
        folded.to = new int[to.size()];
        for (int k = 0; k < folded.from.length; k++) {
            folded.from[k] = from.get(k);
            folded.to[k] = to.get(k);
        }
        return folded;
    }

    public static String foldKey(String text) {
        return fold(text).text;
    }

    private static final class Folded {
        private String text;
        private int[] from;
        private int[] to;
    }

    private static final class Term {
        private String text;
        private final boolean cjk;

        private Term(String text, boolean cjk) {
            this.text = text;
            this.cjk = cjk;
        }
    }

    private static final class Segment {
        private final String original;
        private final Folded folded;
        private final List<int[]> tokens;
        private final int weight;

        private Segment(String original, int weight) {
            this.original = original;
            this.folded = fold(original);
            this.tokens = tokenize(folded.text);
            this.weight = weight;
        }

        private int find(Term term) {
            if (term.cjk) {
                return folded.text.indexOf(term.text);
            }
            for (int[] token : tokens) {
                if (token[2] == 0 && folded.text.startsWith(term.text, token[0]) && token[0] + term.text.length() <= token[1]) { return token[0]; }
            }
            return -1;
        }
    }

    private static final class Match {
        private final String title;
        private final SearchHit hit;

        private Match(String title, SearchHit hit) {
            this.title = title;
            this.hit = hit;
        }
    }

    private static final class Entry {
        private final String id;
        private final String title;
        private final List<Segment> segments = new ArrayList<>();

        private Entry(String id, String title) {
            this.id = id;
            this.title = title;
        }

        private void addSegment(String text, int weight) {
            if (text != null && !text.trim().isEmpty()) { segments.add(new Segment(text, weight)); }
        }

        private Match match(List<Term> terms) {
            int score = 0;
            SearchHit hit = null;
            for (Term term : terms) {
                Segment best = null;
                int bestAt = -1;
                for (Segment segment : segments) {
                    int at = segment.find(term);
                    if (at >= 0 && (best == null || segment.weight > best.weight)) {
                        best = segment;
                        bestAt = at;
                    }
                }
                if (best == null) { return null; }
                score += best.weight;
                if (hit == null) { hit = snippet(best, bestAt, bestAt + term.text.length()); }
            }
            return hit == null ? null : new Match(title, new SearchHit(id, hit.snippet, hit.hitStart, hit.hitEnd, score));
        }

        private SearchHit snippet(Segment segment, int foldedStart, int foldedEnd) {
            String original = segment.original;
            int hitFrom = segment.folded.from[foldedStart];
            int hitTo = segment.folded.to[foldedEnd - 1];
            int start = 0;
            int end = original.length();
            if (end > SNIPPET_LENGTH) {
                int pad = Math.max(0, (SNIPPET_LENGTH - (hitTo - hitFrom)) / 2);
                start = Math.max(0, hitFrom - pad);
                end = Math.min(original.length(), start + SNIPPET_LENGTH);
                start = Math.max(0, Math.min(start, end - SNIPPET_LENGTH));
                end = Math.max(end, hitTo);
                if (start > 0 && Character.isLowSurrogate(original.charAt(start))) { start--; }
                if (end < original.length() && Character.isLowSurrogate(original.charAt(end))) { end++; }
            }
            String text = original.substring(start, end).replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
            return new SearchHit(id, text, hitFrom - start, hitTo - start, 0);
        }
    }

    public static final class SearchHit {
        private final String entryId;
        private final String snippet;
        private final int hitStart;
        private final int hitEnd;
        private final int score;

        private SearchHit(String entryId, String snippet, int hitStart, int hitEnd, int score) {
            this.entryId = entryId;
            this.snippet = snippet;
            this.hitStart = hitStart;
            this.hitEnd = hitEnd;
            this.score = score;
        }

        public String entryId() {
            return entryId;
        }

        public String snippet() {
            return snippet;
        }

        public int hitStart() {
            return hitStart;
        }

        public int hitEnd() {
            return hitEnd;
        }

        public int score() {
            return score;
        }
    }
}
