package com.plainston.gtquality.integration.modularui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.IThemeApi;
import com.cleanroommc.modularui.api.layout.IViewportStack;
import com.cleanroommc.modularui.api.widget.IVanillaSlot;
import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.screen.ClientScreenHandler;
import com.cleanroommc.modularui.screen.RichTooltip;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.Widget;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.gui.Slot_Base;
import gregapi.gui.Slot_Render;

/** StandardResizer positions each IVanillaSlot during layout, even before the first hover. */
@SideOnly(Side.CLIENT)
final class GtSlotWidget extends Widget<GtSlotWidget> implements IVanillaSlot, Interactable {

    private final Slot slot;

    GtSlotWidget(GtPanelWidget.SlotView view) {
        slot = view.slot();
        pos(view.borderX(), view.borderY()).size(18, 18);
        disableThemeBackground(true);
    }

    static void constructWithSlotPositions(List<GtPanelWidget.SlotView> views, int[] originalX, int[] originalY,
        Runnable construct) {
        try {
            // BogoSorter reads positions before ModularUI performs its first layout.
            for (GtPanelWidget.SlotView view : views) {
                view.slot().xDisplayPosition = view.borderX() + 1;
                view.slot().yDisplayPosition = view.borderY() + 1;
            }
            construct.run();
        } catch (Throwable failure) {
            for (int i = 0; i < views.size(); i++) {
                Slot slot = views.get(i)
                    .slot();
                slot.xDisplayPosition = originalX[i];
                slot.yDisplayPosition = originalY[i];
            }
            throw failure;
        }
    }

    @Override
    public Slot getVanillaSlot() {
        return slot;
    }

    @Override
    public boolean handleAsVanillaSlot() {
        return true;
    }

    @Override
    public boolean isInside(IViewportStack stack, int mx, int my, boolean absolute) {
        int x = absolute ? stack.unTransformX(mx, my) : mx;
        int y = absolute ? stack.unTransformY(mx, my) : my;
        return x >= 1 && x < 17 && y >= 1 && y < 17;
    }

    boolean containsPointer(int panelX, int panelY) {
        return isInside(null, panelX - slot.xDisplayPosition + 1, panelY - slot.yDisplayPosition + 1, false);
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        ClientScreenHandler.clickSlot(getScreen(), slot);
        return Result.SUCCESS;
    }

    @Override
    public boolean onMouseRelease(int mouseButton) {
        ClientScreenHandler.releaseSlot();
        return true;
    }

    @Override
    public void onMouseDrag(int mouseButton, long timeSinceClick) {
        ClientScreenHandler.dragSlot(timeSinceClick);
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        if (context.getTopHovered() != this) return;
        int color = getPanel().getTheme()
            .getWidgetTheme(slot instanceof Slot_Render ? IThemeApi.FLUID_SLOT : IThemeApi.ITEM_SLOT)
            .getTheme()
            .getSlotHoverColor();
        GuiDraw.drawRect(1, 1, 16, 16, color);
    }

    @Override
    public void drawForeground(ModularGuiContext context) {
        if (context.getTopHovered() != this) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.thePlayer.inventory.getItemStack() != null) return;
        ItemStack stack = slot.getStack();
        RichTooltip tooltip = new RichTooltip().parent(context.getScreenArea());
        if (stack != null) {
            tooltip.addFromItem(stack);
        } else if (slot instanceof Slot_Base gtSlot) {
            List<String> lines = gtSlot.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips);
            if (lines == null || lines.isEmpty()) return;
            for (int i = 0; i < lines.size(); i++) {
                if (i > 0) tooltip.newLine();
                tooltip.add(lines.get(i));
            }
        } else {
            return;
        }
        context.queueForegroundRender(() -> tooltip.draw(context));
    }
}
