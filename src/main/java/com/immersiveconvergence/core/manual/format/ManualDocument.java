package com.immersiveconvergence.core.manual.format;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ManualDocument {
    private final FrontMatter frontMatter;
    private final List<ManualBlock> blocks;
    private final Set<String> anchors;

    ManualDocument(FrontMatter frontMatter, List<ManualBlock> blocks) {
        this.frontMatter = frontMatter;
        this.blocks = Collections.unmodifiableList(new ArrayList<>(blocks));
        Set<String> found = new LinkedHashSet<>();
        for (ManualBlock block : this.blocks) {
            if (block.kind() == ManualBlock.Kind.HEADING) { found.add(block.anchor()); }
        }
        this.anchors = Collections.unmodifiableSet(found);
    }

    public FrontMatter frontMatter() {
        return frontMatter;
    }

    public List<ManualBlock> blocks() {
        return blocks;
    }

    public Set<String> anchors() {
        return anchors;
    }

    public String plainBody() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < blocks.size(); i++) {
            if (i > 0) { builder.append('\n'); }
            builder.append(blockText(blocks.get(i)));
        }
        return builder.toString();
    }

    private static String blockText(ManualBlock block) {
        if (block.kind() == ManualBlock.Kind.WIDGET) { return String.join("\n", block.body()); }
        StringBuilder builder = new StringBuilder();
        for (ManualSpan span : block.spans()) {
            if (span.text() != null) {
                builder.append(span.text());
            }
        }
        return builder.toString();
    }
}
