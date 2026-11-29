package com.immersiveconvergence.core.manual.layout;

import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ImageLayout {
    private static final Pattern SIZE = Pattern.compile("(\\d{1,4})[xX](\\d{1,4})");
    private static final int MAX_DRAW_WIDTH = 110;
    private static final int DEFAULT_WIDTH = PageGeometry.PAGE_WIDTH;
    private static final int DEFAULT_HEIGHT = 58;
    private static final int BORDER = 6;
    private static final int CAPTION_GAP = 3;

    private final String texture;
    private final int drawW;
    private final int drawH;
    private final List<String> captionLines;

    private ImageLayout(String texture, int drawW, int drawH, List<String> captionLines) {
        this.texture = texture;
        this.drawW = drawW;
        this.drawH = drawH;
        this.captionLines = captionLines;
    }

    public static ImageLayout of(WidgetSyntax syntax, String defaultNamespace, FontMetrics metrics) {
        List<String> positional = syntax.positional();
        String path = positional.isEmpty() ? "" : positional.getFirst();
        String texture = path.indexOf(':') >= 0 ? path : defaultNamespace + ":" + path;
        int width = DEFAULT_WIDTH;
        int height = DEFAULT_HEIGHT;
        if (positional.size() > 1) {
            Matcher matcher = SIZE.matcher(positional.get(1));
            if (matcher.matches()) {
                int parsedW = Integer.parseInt(matcher.group(1));
                int parsedH = Integer.parseInt(matcher.group(2));
                if (parsedW > 0 && parsedH > 0) {
                    width = parsedW;
                    height = parsedH;
                }
            }
        }
        int drawW = Math.min(width, MAX_DRAW_WIDTH);
        int drawH = width > MAX_DRAW_WIDTH ? Math.max(1, Math.round(height * (float) MAX_DRAW_WIDTH / width)) : height;
        return new ImageLayout(texture, drawW, drawH, caption(positional, metrics));
    }

    private static List<String> caption(List<String> positional, FontMetrics metrics) {
        if (positional.size() < 3) { return Collections.emptyList(); }
        String text = String.join(" ", positional.subList(2, positional.size()));
        List<ManualSpan> spans = Collections.singletonList(ManualSpan.text(text, 0, ManualSpan.DEFAULT_COLOR));
        List<String> lines = new ArrayList<>();
        for (LineBreaker.Line line : LineBreaker.wrap(spans, PageGeometry.PAGE_WIDTH, metrics, ManualSpan::text)) {
            StringBuilder joined = new StringBuilder();
            for (ManualSpan run : line.runs()) { joined.append(run.text()); }
            lines.add(joined.toString());
        }
        return Collections.unmodifiableList(lines);
    }

    public String texture() { return texture; }

    public int drawW() { return drawW; }

    public int drawH() { return drawH; }

    public List<String> captionLines() { return captionLines; }

    public int height() {
        int captionPx = captionLines.isEmpty() ? 0 : CAPTION_GAP + captionLines.size() * PageGeometry.LINE_HEIGHT;
        return drawH + BORDER + captionPx;
    }
}
