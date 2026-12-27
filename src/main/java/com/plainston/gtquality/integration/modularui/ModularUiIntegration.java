package com.plainston.gtquality.integration.modularui;

import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.gui.ContainerClient;

/** Replaces GT6 container screens with ModularUI2 screens when the integration is enabled. */
@SideOnly(Side.CLIENT)
public final class ModularUiIntegration {

    private ModularUiIntegration() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new Handler());
    }

    public static final class Handler {

        @SubscribeEvent(priority = EventPriority.HIGH)
        public void onGuiOpen(GuiOpenEvent event) {
            if (!(event.gui instanceof ContainerClient original)) return;
            try {
                event.gui = new ModularGtScreen(original);
            } catch (Throwable ignored) {
                event.gui = original;
            }
        }
    }
}
