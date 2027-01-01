package com.plainston.gtquality.fluid;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

import com.plainston.gtquality.GTQualityConfig;

import gregapi.gui.ContainerClientBasicMachine;
import gregapi.gui.Slot_Render;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;

public final class GuiFluidInteractionClient {

    private GuiFluidInteractionClient() {}

    public static boolean shiftClick(Container container, int x, int y, int button) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!GTQualityConfig.guiFluidInteraction || !GuiScreen.isShiftKeyDown()
            || (button != 0 && button != 1)
            || mc.thePlayer.inventory.getItemStack() == null) return false;
        for (Object entry : container.inventorySlots) {
            if (entry instanceof Slot_Render slot && x >= slot.xDisplayPosition - 1
                && x < slot.xDisplayPosition + 17
                && y >= slot.yDisplayPosition - 1
                && y < slot.yDisplayPosition + 17) {
                mc.playerController.windowClick(container.windowId, slot.slotNumber, button, 1, mc.thePlayer);
                return true;
            }
        }
        return false;
    }

    static Object create(EntityPlayer player, MultiTileEntityBasicMachine machine, int guiId) {
        return new FluidMachineScreen(player, machine, guiId);
    }

    private static final class FluidMachineScreen extends ContainerClientBasicMachine {

        private boolean consumedShiftClick;

        FluidMachineScreen(EntityPlayer player, MultiTileEntityBasicMachine machine, int guiId) {
            super(player.inventory, machine, machine.mRecipes, guiId, machine.mGUITexture);
        }

        @Override
        protected void mouseClicked(int mouseX, int mouseY, int button) {
            consumedShiftClick = shiftClick(inventorySlots, mouseX - getLeft(), mouseY - getTop(), button);
            if (consumedShiftClick) return;
            super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
            if (consumedShiftClick && (state == 0 || state == 1)) {
                consumedShiftClick = false;
                return;
            }
            super.mouseMovedOrUp(mouseX, mouseY, state);
        }
    }
}
