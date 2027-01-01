package com.plainston.gtquality.integration.bogosorter;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.inventory.Slot;

import com.cleanroommc.modularui.screen.ModularPanel;
import com.plainston.gtquality.integration.modularui.ModularGtScreen;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.gui.ContainerCommon;

/** Keeps InventoryBogoSorter classes out of the class loader unless the mod is installed. */
@SideOnly(Side.CLIENT)
public final class BogoSorterBridge {

    private static Boolean available;

    private BogoSorterBridge() {}

    public static boolean isAvailable() {
        if (available == null) available = Loader.isModLoaded("bogosorter");
        return available;
    }

    public static void addSortButtons(ModularGtScreen screen, ModularPanel panel, ContainerCommon container) {
        if (isAvailable()) BogoSorterUi.addSortButtons(screen, panel, container);
    }

    public static void beginSlot(ModularGtScreen screen, Slot slot) {
        if (isAvailable()) BogoSorterUi.beginSlot(screen, slot);
    }

    public static void endSlot(ModularGtScreen screen, Slot slot) {
        if (isAvailable()) BogoSorterUi.endSlot(screen, slot);
    }

    public static boolean handleInput(ModularGtScreen screen, boolean fromMouse) {
        return isAvailable() && BogoSorterUi.handleInput(screen, fromMouse);
    }

    public static boolean shouldHandleGuiScreen(GuiScreen screen) {
        return screen instanceof ModularGtScreen && isAvailable();
    }
}
