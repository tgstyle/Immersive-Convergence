package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.ICManualEvents;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.client.manual.widget.BuiltInWidgets;
import com.immersiveconvergence.core.manual.layout.DefaultLayout;
import com.immersiveconvergence.core.manual.layout.FontMetrics;
import com.immersiveconvergence.core.manual.registry.BookLoader;
import com.immersiveconvergence.core.manual.registry.LoadedBook;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import com.immersiveconvergence.core.manual.registry.PackResourceSource;
import com.immersiveconvergence.core.manual.validate.ValidationIssue;
import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid = ICLib.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD) public final class ManualClientLoader {
    private static final FontMetrics METRICS = text -> Minecraft.getInstance().font.width(text);
    private static final ICLayout LAYOUT = new DefaultLayout(METRICS);

    private ManualClientLoader() {}

    public static ICLayout layout() { return LAYOUT; }

    @SubscribeEvent public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        BuiltInWidgets.register();
        ManualRegistry.get().opener(ManualCommand::queue);
        ICManualEvents.onReload(ManualSession::resetAll);
        event.registerReloadListener((ResourceManagerReloadListener) ManualClientLoader::reload);
    }

    private static void reload(ResourceManager resourceManager) {
        ManualRegistry registry = ManualRegistry.get();
        registry.loaderHook(loaded -> loadAll(loaded, resourceManager));
        registry.reload();
    }

    private static void loadAll(ManualRegistry registry, ResourceManager resourceManager) {
        String language = ManualText.language();
        for (ICBook book : registry.books()) {
            int[] counts = new int[2];
            Consumer<ValidationIssue> log = issue -> {
                if (issue.severity() == ValidationIssue.Severity.ERROR) {
                    counts[0]++;
                    ICLib.IC_LOGGER.error(issue.toString());
                }
                else {
                    counts[1]++;
                    ICLib.IC_LOGGER.warn(issue.toString());
                }
            };
            LoadedBook loaded = BookLoader.load(book, new PackResourceSource(resourceManager), language, registry.validationContext(), log, METRICS, registry.sizer(METRICS, ManualText::display), ManualText::display, CodeEntryDocuments.build(book.id(), registry.codeEntries(book.id())));
            registry.loaded(book.id(), loaded);
            ICLib.IC_LOGGER.info("manual {}: {} entries, {} errors, {} warnings, language {}", book.id(), loaded.entries().size(), counts[0], counts[1], language);
        }
    }
}
