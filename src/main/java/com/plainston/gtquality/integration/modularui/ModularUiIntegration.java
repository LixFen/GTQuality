package com.plainston.gtquality.integration.modularui;

import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;

import com.cleanroommc.modularui.api.event.MouseInputEvent;
import com.cleanroommc.modularui.screen.ClientScreenHandler;
import com.plainston.gtquality.integration.bogosorter.BogoSorterBridge;
import com.plainston.gtquality.integration.bogosorter.BogoSorterInputHandler;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.gui.ContainerClient;
import gregapi.tileentity.tools.MultiTileEntityAdvancedCraftingTable.MultiTileEntityGUIClientAdvancedCraftingTable;

/** Replaces GT6 container screens with ModularUI2 screens when the integration is enabled. */
@SideOnly(Side.CLIENT)
public final class ModularUiIntegration {

    private static final Logger LOG = LogManager.getLogger("GTQuality ModularUI");

    private ModularUiIntegration() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new Handler());
        if (BogoSorterBridge.isAvailable()) {
            MinecraftForge.EVENT_BUS.register(new BogoSorterInputHandler());
        }
    }

    public static final class Handler {

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onMouseInput(MouseInputEvent.Pre event) {
            if (event.gui instanceof ModularGtScreen screen
                && screen.getScreen() == ClientScreenHandler.getMuiScreen()) {
                screen.refreshMouseTarget(Mouse.getEventX(), Mouse.getEventY(), Mouse.getEventButton());
            }
        }

        @SubscribeEvent(priority = EventPriority.HIGH)
        public void onGuiOpen(GuiOpenEvent event) {
            // Returning from NEI can reopen the same screen with already relocated slots.
            if (!(event.gui instanceof ContainerClient original) || original instanceof ModularGtScreen) return;
            try {
                event.gui = original instanceof MultiTileEntityGUIClientAdvancedCraftingTable
                    ? new ModularGtScreen.CraftingTable(original)
                    : new ModularGtScreen(original);
            } catch (Throwable failure) {
                LOG.warn(
                    "Falling back to GT6 screen " + original.getClass()
                        .getName(),
                    failure);
                event.gui = original;
            }
        }
    }
}
