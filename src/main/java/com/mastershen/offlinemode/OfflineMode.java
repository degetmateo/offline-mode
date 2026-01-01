package com.mastershen.offlinemode;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ShareToLanScreen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionType;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(OfflineMode.MOD_ID)
public class OfflineMode {
    private static boolean authenticate = true;
    private static MinecraftServer server = null;

    public static final String MOD_ID = "offlinemode";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static Button toggleButton;

    public OfflineMode(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(OfflineMode::onServerStarted);
        NeoForge.EVENT_BUS.addListener(OfflineMode::onScreenInit);
        NeoForge.EVENT_BUS.addListener(OfflineMode::onScreenTick);
        NeoForge.EVENT_BUS.addListener(OfflineMode::onRegisterCommands);
    }

    private static void onServerStarted (ServerStartedEvent event) {
        server = event.getServer();
    }

    private static void onScreenInit (ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof ShareToLanScreen screen)) return;
        if (OfflineMode.server == null) return;

        int x = screen.width / 2 - 100;
        int y = screen.height - 60;

        toggleButton = Button.builder(
                OfflineMode.getLabel(),
                btn -> setOnlineMode(!OfflineMode.authenticate)
        ).bounds(x, y, 200, 20).build();

        event.addListener(toggleButton);
    }

    private static void onScreenTick (ScreenEvent.Render.Post event) {
        if (toggleButton != null) {
            toggleButton.setMessage(OfflineMode.getLabel());
        }
    }

    private static net.minecraft.network.chat.Component getLabel () {
        return net.minecraft.network.chat.Component.literal(
            "Online Mode: " + (OfflineMode.authenticate ? "ON" : "OFF")
        );
    }

    private static void setOnlineMode (boolean authenticate) {
        OfflineMode.authenticate = authenticate;
        server.setUsesAuthentication(OfflineMode.authenticate);
    }

    private static void onRegisterCommands (RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> command =
                Commands.literal("online-mode")
                    .then(Commands.literal("on").executes(ctx -> {
                        ctx.getSource().sendSuccess(
                            () -> {
                                setOnlineMode(true);
                                return net.minecraft.network.chat.Component.literal("Online Mode is now ON.");
                            },
                            false
                        );
                        return 1;
                    }))
                    .then(Commands.literal("off").executes(ctx -> {
                        ctx.getSource().sendSuccess(
                            () -> {
                                setOnlineMode(false);
                                return net.minecraft.network.chat.Component.literal("Online Mode is now OFF.");
                            },
                            false
                        );
                        return 1;
                    }));

        event.getDispatcher().register(command);
    }

    private void commonSetup(FMLCommonSetupEvent event) {}
    private void addCreative(BuildCreativeModeTabContentsEvent event) {}
    @SubscribeEvent
    public void onServerStarting(ServerStartedEvent event) {}
}
