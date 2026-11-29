package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.manual.ICManual;
import com.immersiveconvergence.api.manual.ICManualEvents;
import com.immersiveconvergence.client.gui.GuiManual;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

import javax.annotation.Nonnull;

public final class ManualCommand extends CommandBase {
    private static GuiScreen pending;

    @Override @Nonnull public String getName() { return "icmanual"; }

    @Override @Nonnull public String getUsage(@Nonnull ICommandSender sender) { return "/icmanual [book] [entry] [anchor]"; }

    @Override public int getRequiredPermissionLevel() { return 0; }

    @Override public boolean checkPermission(@Nonnull MinecraftServer server, @Nonnull ICommandSender sender) { return true; }

    @Override public void execute(@Nonnull MinecraftServer server, @Nonnull ICommandSender sender, @Nonnull String[] args) throws WrongUsageException {
        if (args.length > 3) { throw new WrongUsageException(getUsage(sender)); }
        String book = args.length > 0 ? args[0] : ImmersiveConvergence.MODID;
        if (ManualRegistry.get().loaded(book) == null) {
            sender.sendMessage(new TextComponentTranslation("manual.ui.nobook"));
            return;
        }
        ICManual.open(book, args.length > 1 ? args[1] : null, args.length > 2 ? args[2] : null);
    }

    public static void install() {
        ClientCommandHandler.instance.registerCommand(new ManualCommand());
        ManualRegistry.get().opener((book, entry, anchor) -> pending = new GuiManual(book, entry, anchor));
        ICManualEvents.onReload(ManualSession::resetAll);
        MinecraftForge.EVENT_BUS.register(ManualCommand.class);
    }

    @SubscribeEvent public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || pending == null) { return; }
        GuiScreen screen = pending;
        pending = null;
        Minecraft.getMinecraft().displayGuiScreen(screen);
    }

    @SubscribeEvent public static void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) { ManualSession.resetAll(); }
}
