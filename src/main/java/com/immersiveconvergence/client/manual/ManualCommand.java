package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.api.manual.ICManual;
import com.immersiveconvergence.client.gui.ManualScreen;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import com.immersiveconvergence.core.util.ICLib;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = ICLib.MODID, value = Dist.CLIENT) public final class ManualCommand {
    private static Screen pending;

    private ManualCommand() {}

    static void queue(String book, @Nullable String entry, @Nullable String anchor) { pending = new ManualScreen(book, entry, anchor); }

    @SubscribeEvent public static void onRegisterCommands(RegisterClientCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("icmanual").executes(context -> run(context, ICLib.MODID, null, null));
        root.then(Commands.argument("book", StringArgumentType.word()).executes(context -> run(context, StringArgumentType.getString(context, "book"), null, null))
                .then(Commands.argument("entry", StringArgumentType.word()).executes(context -> run(context, StringArgumentType.getString(context, "book"), StringArgumentType.getString(context, "entry"), null))
                        .then(Commands.argument("anchor", StringArgumentType.word()).executes(context -> run(context, StringArgumentType.getString(context, "book"), StringArgumentType.getString(context, "entry"), StringArgumentType.getString(context, "anchor"))))));
        event.getDispatcher().register(root);
    }

    @SubscribeEvent public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || pending == null) { return; }
        Screen screen = pending;
        pending = null;
        Minecraft.getInstance().setScreen(screen);
    }

    @SubscribeEvent public static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event) { ManualSession.resetAll(); }

    private static int run(CommandContext<CommandSourceStack> context, String book, @Nullable String entry, @Nullable String anchor) {
        if (ManualRegistry.get().loaded(book) == null) {
            context.getSource().sendFailure(Component.translatable("manual.ui.nobook"));
            return 0;
        }
        ICManual.open(book, entry, anchor);
        return 1;
    }
}
