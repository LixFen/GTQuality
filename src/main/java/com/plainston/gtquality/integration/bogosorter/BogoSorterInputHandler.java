package com.plainston.gtquality.integration.bogosorter;

import com.cleanroommc.modularui.api.event.KeyboardInputEvent;
import com.cleanroommc.modularui.api.event.MouseInputEvent;
import com.plainston.gtquality.integration.modularui.ModularGtScreen;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Runs BogoSorter's GUI input handling before ModularUI consumes the event for GT6 container screens. */
@SideOnly(Side.CLIENT)
public final class BogoSorterInputHandler {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onKeyboardInput(KeyboardInputEvent.Pre event) {
        if (!(event.gui instanceof ModularGtScreen screen)) return;
        if (!BogoSorterBridge.shouldHandleGuiScreen(screen)) return;
        if (screen.getScreen()
            .getContext()
            .isFocused()) return;
        if (BogoSorterBridge.handleInput(screen, false)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMouseInput(MouseInputEvent.Pre event) {
        if (!(event.gui instanceof ModularGtScreen screen)) return;
        if (!BogoSorterBridge.shouldHandleGuiScreen(screen)) return;
        if (BogoSorterBridge.handleInput(screen, true)) event.setCanceled(true);
    }
}
