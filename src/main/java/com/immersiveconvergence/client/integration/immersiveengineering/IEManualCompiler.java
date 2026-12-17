package com.immersiveconvergence.client.integration.immersiveengineering;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEManualNames;
import com.immersiveconvergence.core.manual.compile.BookCompiler;
import com.immersiveconvergence.core.manual.compile.CompiledEntry;
import com.immersiveconvergence.core.manual.compile.CompiledPage;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;

import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.lib.manual.IManualPage;
import blusunrize.lib.manual.ManualInstance;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
public final class IEManualCompiler {

    private IEManualCompiler() {
    }

    public static boolean enabled() { return ICMods.immersiveEngineering(); }

    public static void compileAll() {
        ManualInstance manual = ManualHelper.getManual();
        if (manual == null) { return; }
        IEManualNames.retire(manual.manualContents);
        IEManualEnv env = new IEManualEnv(manual, IEManualNames.ownNames());
        ManualRegistry registry = ManualRegistry.get();
        List<CompiledEntry> entries = new BookCompiler(env, ManualText.language()).compile(registry.books(), registry::loaded, registry::codeEntries);
        List<String> warnings = new ArrayList<>(env.warnings());
        int added = 0;
        for (CompiledEntry entry : entries) {
            List<IManualPage> pages = new ArrayList<>();
            for (CompiledPage page : entry.pages()) {
                IManualPage built = IEPageFactory.build(manual, page, warnings);
                if (built != null) { pages.add(built); }
            }
            if (pages.isEmpty()) {
                warnings.add("Entry " + entry.id() + " has no pages left and is skipped");
                continue;
            }
            manual.addEntry(entry.name(), entry.category(), pages.toArray(new IManualPage[0]));
            IEManualNames.record(entry, manual.getEntry(entry.name()));
            added++;
        }
        manual.indexRecipes();
        ICLogger.info("IE manual: compiled " + added + " entries, " + warnings.size() + " warnings");
        for (String warning : warnings) { ICLogger.warn(warning); }
    }
}
