package com.plainston.gtquality.integration.bogosorter;

import net.minecraft.inventory.Slot;

import com.cleanroommc.bogosorter.BogoSortAPI;
import com.cleanroommc.bogosorter.ClientEventHandler;
import com.cleanroommc.bogosorter.api.IButtonPos;
import com.cleanroommc.bogosorter.client.PinnedSlotClient;
import com.cleanroommc.bogosorter.client.keybinds.KeyBind;
import com.cleanroommc.bogosorter.common.sort.ButtonPos;
import com.cleanroommc.bogosorter.common.sort.GuiSortingContext;
import com.cleanroommc.bogosorter.common.sort.SlotGroup;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.plainston.gtquality.integration.modularui.ModularGtScreen;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.gui.ContainerCommon;

/** BogoSorter-facing helpers; only loaded when the BogoSorter mod is present. */
@SideOnly(Side.CLIENT)
final class BogoSorterUi {

    private BogoSorterUi() {}

    static void addSortButtons(ModularGtScreen screen, ModularPanel panel, ContainerCommon container) {
        if (!BogoSortAPI.isValidSortable(container)) return;
        GuiSortingContext context = GuiSortingContext.create(container);
        for (SlotGroup group : context.getSlotGroups()) {
            if (!group.canBeSorted() || group.getPosSetter() == null) continue;
            ButtonPos position = new ButtonPos();
            position.reset();
            group.getPosSetter()
                .setButtonPos(group, position);
            if (!position.isEnabled() || position.getX() <= -1000) continue;
            boolean horizontal = position.getLayout() == IButtonPos.Layout.HORIZONTAL;
            boolean top = position.getAlignment() == IButtonPos.Alignment.TOP_LEFT
                || position.getAlignment() == IButtonPos.Alignment.TOP_RIGHT;
            boolean left = position.getAlignment() == IButtonPos.Alignment.TOP_LEFT
                || position.getAlignment() == IButtonPos.Alignment.BOTTOM_LEFT;
            BogoSortButtonLayout layout = BogoSortButtonLayout
                .compute(position.getX(), position.getY(), BogoSortButton.SIZE, horizontal, top, left);
            panel.child(
                new BogoSortButton(screen, group, true).pos(layout.sortX(), layout.sortY())
                    .size(BogoSortButton.SIZE, BogoSortButton.SIZE));
            panel.child(
                new BogoSortButton(screen, group, false).pos(layout.settingsX(), layout.settingsY())
                    .size(BogoSortButton.SIZE, BogoSortButton.SIZE));
        }
    }

    static boolean handleInput(ModularGtScreen screen, boolean fromMouse) {
        KeyBind.checkKeys(ClientEventHandler.getTicks());
        return ClientEventHandler.handleInput(screen, fromMouse);
    }

    static void beginSlot(ModularGtScreen screen, Slot slot) {
        PinnedSlotClient.beginSlot(screen, slot);
    }

    static void endSlot(ModularGtScreen screen, Slot slot) {
        PinnedSlotClient.endSlot(screen, slot);
    }
}
