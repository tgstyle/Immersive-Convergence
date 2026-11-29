package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.client.manual.widget.BuiltInWidgets;
import com.immersiveconvergence.core.manual.layout.DefaultLayout;
import com.immersiveconvergence.core.manual.layout.FontMetrics;
import com.immersiveconvergence.core.manual.registry.BookLoader;
import com.immersiveconvergence.core.manual.registry.ContainerResourceSource;
import com.immersiveconvergence.core.manual.registry.LoadedBook;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import com.immersiveconvergence.core.manual.validate.ValidationIssue;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import java.util.function.Consumer;

public final class ManualClientLoader {
    private static final FontMetrics METRICS = text -> {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = 0;
        for (int i = 0; i < text.length(); i++) { width += font.getCharWidth(text.charAt(i)); }
        return width;
    };
    private static final ICLayout LAYOUT = new DefaultLayout(METRICS);

    private ManualClientLoader() {}

    public static void install() {
        BuiltInWidgets.register();
        ManualRegistry.get().loaderHook(ManualClientLoader::loadAll);
    }

    public static ICLayout layout() { return LAYOUT; }

    private static void loadAll(ManualRegistry registry) {
        String language = ManualText.language();
        for (ICBook book : registry.books()) {
            int[] counts = new int[2];
            Consumer<ValidationIssue> log = issue -> {
                if (issue.severity() == ValidationIssue.Severity.ERROR) {
                    counts[0]++;
                    ICLogger.error(issue.toString());
                }
                else {
                    counts[1]++;
                    ICLogger.warn(issue.toString());
                }
            };
            LoadedBook loaded = BookLoader.load(book, new ContainerResourceSource(), language, registry.validationContext(), log, METRICS, registry.sizer(METRICS, ManualText::display), ManualText::display, CodeEntryDocuments.build(book.id(), registry.codeEntries(book.id())));
            registry.loaded(book.id(), loaded);
            ICLogger.info("manual " + book.id() + ": " + loaded.entries().size() + " entries, " + counts[0] + " errors, " + counts[1] + " warnings, language " + language);
        }
    }
}
