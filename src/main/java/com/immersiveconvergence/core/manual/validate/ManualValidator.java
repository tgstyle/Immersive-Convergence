package com.immersiveconvergence.core.manual.validate;

import com.immersiveconvergence.core.manual.format.FrontMatter;
import com.immersiveconvergence.core.manual.format.InlineParser;
import com.immersiveconvergence.core.manual.format.LinkTarget;
import com.immersiveconvergence.core.manual.format.ManualBlock;
import com.immersiveconvergence.core.manual.format.ManualDocument;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.validate.ValidationIssue.Severity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class ManualValidator {
    static final String DEAD_LINK = "dead link: ";
    private static final String CELL_SEPARATOR = " | ";
    private static final String ESCAPED_BAR = "\\|";
    private static final String BAR_MARKER = "\u0000";

    private ManualValidator() {
    }

    public static List<ValidationIssue> validate(String entryId, String language, ManualDocument doc, ValidationContext ctx) {
        List<ValidationIssue> issues = new ArrayList<>();
        validateFrontMatter(entryId, language, doc.frontMatter(), ctx, issues);
        List<ManualBlock> blocks = doc.blocks();
        for (int i = 0; i < blocks.size(); i++) {
            ManualBlock block = blocks.get(i);
            Reporter reporter = new Reporter(entryId, language, i, doc, ctx, issues);
            if (block.kind() == ManualBlock.Kind.WIDGET) { validateWidget(block, reporter); }
            else { reporter.spans(block.spans()); }
        }
        return issues;
    }

    public static Set<Long> deadLinks(List<ValidationIssue> issues) {
        Set<Long> result = new HashSet<>();
        if (issues == null) { return result; }
        for (ValidationIssue issue : issues) {
            if (issue != null && issue.severity() == Severity.ERROR && issue.blockIndex() >= 0 && issue.message() != null && issue.message().startsWith(DEAD_LINK)) { result.add(((long) issue.blockIndex() << 32) | (issue.spanIndex() & 0xffffffffL)); }
        }
        return result;
    }

    private static void validateFrontMatter(String entryId, String language, FrontMatter front, ValidationContext ctx, List<ValidationIssue> issues) {
        for (String see : front.see()) {
            if (ctx.entryMissing(see)) { issues.add(new ValidationIssue(Severity.ERROR, entryId, language, -1, -1, "unknown see entry " + see)); }
        }
        String category = front.category();
        if (category != null && !ctx.categoryExists(category)) { issues.add(new ValidationIssue(Severity.ERROR, entryId, language, -1, -1, "unknown category " + category)); }
        String enabled = front.enabledConfigKey();
        if (enabled != null && !ctx.configKeyKnown(enabled)) { issues.add(new ValidationIssue(Severity.WARNING, entryId, language, -1, -1, "unknown enabled config key " + enabled)); }
    }

    private static void validateWidget(ManualBlock block, Reporter reporter) {
        WidgetSyntax widget = block.widget();
        String type = widget.typeId();
        if (!reporter.ctx.widgetTypeKnown(type)) {
            reporter.add(Severity.ERROR, -1, "unknown widget type " + type);
            return;
        }
        List<String> positional = widget.positional();
        String first = positional.isEmpty() ? "" : positional.getFirst();
        switch (type) {
            case "recipe":
                if (!reporter.ctx.recipeTypeKnown(first)) { reporter.add(Severity.ERROR, -1, "unknown recipe type " + first); }
                break;
            case "image":
                if (!reporter.ctx.imageExists(first)) { reporter.add(Severity.ERROR, -1, "missing image " + first); }
                break;
            case "multiblock":
                if (!reporter.ctx.multiblockKnown(first)) { reporter.add(Severity.ERROR, -1, "unknown multiblock " + first); }
                break;
            case "box":
                if (!first.equals("tip") && !first.equals("warning")) { reporter.add(Severity.ERROR, -1, "unknown box kind " + first); }
                for (String line : block.body()) { reporter.spans(InlineParser.parse(line)); }
                break;
            case "table":
                for (String line : block.body()) {
                    for (String cell : line.replace(ESCAPED_BAR, BAR_MARKER).split(Pattern.quote(CELL_SEPARATOR), -1)) { reporter.spans(InlineParser.parse(cell.replace(BAR_MARKER, "|").trim())); }
                }
                break;
            default:
                break;
        }
    }

    private static final class Reporter {
        private final String entryId;
        private final String language;
        private final int blockIndex;
        private final ManualDocument doc;
        private final ValidationContext ctx;
        private final List<ValidationIssue> issues;
        private int spanOffset;

        private Reporter(String entryId, String language, int blockIndex, ManualDocument doc, ValidationContext ctx, List<ValidationIssue> issues) {
            this.entryId = entryId;
            this.language = language;
            this.blockIndex = blockIndex;
            this.doc = doc;
            this.ctx = ctx;
            this.issues = issues;
        }

        private void add(Severity severity, int spanIndex, String message) {
            issues.add(new ValidationIssue(severity, entryId, language, blockIndex, spanIndex, message));
        }

        private void spans(List<ManualSpan> spans) {
            for (ManualSpan span : spans) {
                int index = spanOffset++;
                switch (span.kind()) {
                    case LINK:
                        link(span.target(), index);
                        break;
                    case CONFIG:
                        if (!ctx.configKeyKnown(span.key())) { add(Severity.ERROR, index, "unknown config key " + span.key()); }
                        break;
                    case KEY:
                        if (!ctx.keyKnown(span.key())) { add(Severity.WARNING, index, "unknown key " + span.key()); }
                        break;
                    case ITEM:
                        if (!ctx.itemKnown(span.text())) { add(Severity.WARNING, index, "unknown item " + span.text()); }
                        break;
                    default:
                        break;
                }
            }
        }

        private void link(LinkTarget target, int index) {
            if (target == null) { return; }
            String anchor = target.anchor();
            if (target.sameEntry()) {
                if (anchor != null && !doc.anchors().contains(anchor)) { add(Severity.ERROR, index, DEAD_LINK + "anchor " + anchor); }
                return;
            }
            if (ctx.entryMissing(target.entry())) { add(Severity.ERROR, index, DEAD_LINK + "unknown entry " + target.entry()); }
            else if (anchor != null && !ctx.anchorsOf(target.entry()).contains(anchor)) { add(Severity.ERROR, index, DEAD_LINK + "anchor " + anchor); }
        }
    }
}
