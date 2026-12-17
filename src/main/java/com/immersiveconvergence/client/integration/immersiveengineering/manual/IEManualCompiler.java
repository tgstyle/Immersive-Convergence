package com.immersiveconvergence.client.integration.immersiveengineering.manual;

import com.immersiveconvergence.client.integration.immersiveengineering.IEManualBridge;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEManualNames;
import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEPage;
import com.immersiveconvergence.core.manual.compile.BookCompiler;
import com.immersiveconvergence.core.manual.compile.CompiledEntry;
import com.immersiveconvergence.core.manual.compile.CompiledPage;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import com.immersiveconvergence.core.util.ICLib;

import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.Tree;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class IEManualCompiler {
    private static final Pattern LINK = Pattern.compile("<link;([^;>]*);(.*?);(\\d+)>");
    private static final String NEXT_PAGE = "<np>";
    private static final String PARAGRAPH = "<br><br>";

    private IEManualCompiler() {}

    public static void compileAll() {
        ManualInstance manual = ManualHelper.getManual();
        if (manual == null) { return; }
        IEManualNames.retire();
        ManualRegistry registry = ManualRegistry.get();
        IEManualEnv env = new IEManualEnv(manual);
        List<CompiledEntry> entries = new BookCompiler(env, ManualText.language()).compile(registry.books(), registry::loaded, registry::codeEntries);
        for (CompiledEntry entry : entries) { IEManualNames.record(entry); }
        for (CompiledEntry entry : entries) { add(manual, entry); }
        ICLib.IC_LOGGER.info("IE manual: compiled {} entries, {} warnings", entries.size(), env.warnings().size());
        for (String warning : env.warnings()) { ICLib.IC_LOGGER.warn(warning); }
    }

    private static void add(ManualInstance manual, CompiledEntry entry) {
        ManualEntry.ManualEntryBuilder builder = new ManualEntry.ManualEntryBuilder(manual);
        builder.setLocation(IEManualNames.location(entry.id()));
        builder.setContent(() -> content(manual, entry));
        ManualEntry added = builder.create();
        Tree.InnerNode<ResourceLocation, ManualEntry> node = IEManualBridge.node(manual, entry.id().substring(0, entry.id().indexOf(':')), entry.category());
        manual.addEntry(node, added, entry.order());
        IEManualNames.added(node, added);
    }

    private static ManualEntry.EntryData content(ManualInstance manual, CompiledEntry entry) {
        StringBuilder text = new StringBuilder();
        List<ManualEntry.SpecialElementData> specials = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<CompiledPage> pages = entry.pages();
        boolean previousCode = false;
        for (int i = 0; i < pages.size(); i++) {
            CompiledPage page = pages.get(i);
            IEPage built = page.kind() == CompiledPage.Kind.CODE ? IEManualBridge.build(manual, page.source()) : IEPageFactory.build(manual, page, warnings);
            if (built == null) { continue; }
            boolean code = page.kind() == CompiledPage.Kind.CODE;
            if (!text.isEmpty()) { text.append(previousCode && code && built.element() == null ? PARAGRAPH : NEXT_PAGE); }
            previousCode = code;
            text.append("<&p").append(i).append('>').append(links(built.text()));
            if (built.element() != null) { specials.add(new ManualEntry.SpecialElementData("p" + i, 0, built.element())); }
        }
        for (String warning : warnings) { ICLib.IC_LOGGER.warn("{}: {}", entry.id(), warning); }
        return new ManualEntry.EntryData(title(entry), subtext(manual, entry), text.toString(), specials);
    }

    private static String title(CompiledEntry entry) {
        String key = "ie.manual.entry." + entry.id().substring(entry.id().indexOf(':') + 1) + ".name";
        return I18n.exists(key) ? I18n.get(key) : entry.title();
    }

    private static String subtext(ManualInstance manual, CompiledEntry entry) {
        String key = "ie.manual.entry." + entry.id().substring(entry.id().indexOf(':') + 1) + ".subtext";
        String text = I18n.exists(key) ? I18n.get(key) : entry.subtitle() == null ? "" : entry.subtitle();
        return ManualCanvas.trim(Minecraft.getInstance().font, text, manual.pageWidth);
    }

    private static String links(String text) {
        Matcher matcher = LINK.matcher(text);
        StringBuilder out = new StringBuilder();
        int from = 0;
        while (matcher.find()) {
            out.append(text, from, matcher.start());
            from = matcher.end();
            ResourceLocation target = IEManualNames.locationByName(matcher.group(1));
            if (target == null) { out.append(matcher.group(2)); }
            else { out.append("<link;").append(target).append(';').append(matcher.group(2)).append(";p").append(matcher.group(3)).append('>'); }
        }
        return out.append(text.substring(from)).toString();
    }
}
