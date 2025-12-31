package com.mastershen.offlinemode;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ShareToLanScreen;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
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
                btn -> {
                    OfflineMode.authenticate = !OfflineMode.authenticate;
                    server.setUsesAuthentication(OfflineMode.authenticate);
                }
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

    private void commonSetup(FMLCommonSetupEvent event) {
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }
}
