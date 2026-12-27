package com.plainston.gtquality.integration.modularui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.core.mixins.early.minecraft.GuiContainerAccessor;
import com.cleanroommc.modularui.core.mixins.early.minecraft.GuiScreenAccessor;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.screen.ClientScreenHandler;
import com.cleanroommc.modularui.screen.RichTooltip;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.utils.Platform;
import com.cleanroommc.modularui.widget.Widget;
import com.github.bsideup.jabel.Desugar;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.gui.Slot_Base;
import gregapi.gui.Slot_Render;

/** Draws and positions the GT6 slots inside a ModularUI2 panel while GT6's container handles the interactions. */
@SideOnly(Side.CLIENT)
final class GtPanelWidget extends Widget<GtPanelWidget> implements Interactable {

    @Desugar
    record SlotView(Slot slot, int borderX, int borderY, int textureX, int textureY, boolean textured) {}

    private final ModularGtScreen screen;
    private final List<SlotView> views;
    private final GtMachineProgress.FrameSupplier progressSupplier;
    private final GtMachineLayout machineLayout;
    private SlotView hovered;

    GtPanelWidget(ModularGtScreen screen, List<SlotView> views, GtMachineProgress.FrameSupplier progressSupplier,
        GtMachineLayout machineLayout) {
        this.screen = screen;
        this.views = views;
        this.progressSupplier = progressSupplier;
        this.machineLayout = machineLayout;
        disableThemeBackground(true);
    }

    boolean isOverProgress(int x, int y) {
        if (progressSupplier == null || machineLayout == null) return false;
        return x >= GtMachineLayout.ARROW_X && x < GtMachineLayout.ARROW_X + GtMachineLayout.ARROW_WIDTH
            && y >= machineLayout.arrowY()
            && y < machineLayout.arrowY() + GtMachineLayout.ARROW_HEIGHT;
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        if (progressSupplier != null && machineLayout != null) drawProgress();
        for (SlotView view : views) {
            if (view.textured()) {
                GuiDraw.drawTexture(
                    screen.texture(),
                    view.borderX(),
                    view.borderY(),
                    18,
                    18,
                    view.textureX(),
                    view.textureY(),
                    256,
                    256);
            } else {
                UITexture slotTexture = view.slot() instanceof Slot_Render ? Gt5uTextures.SLOT_FLUID
                    : Gt5uTextures.SLOT_ITEM;
                slotTexture
                    .draw(context, view.borderX(), view.borderY(), 18, 18, getActiveWidgetTheme(widgetTheme, false));
            }
        }
        drawItems();

        SlotView hoveredView = viewAt(context.getMouseX(), context.getMouseY());
        hovered = hoveredView;
        ((GuiContainerAccessor) (Object) screen).setHoveredSlot(hoveredView == null ? null : hoveredView.slot());
        if (hoveredView != null) {
            GuiDraw.drawRect(hoveredView.borderX() + 1, hoveredView.borderY() + 1, 16, 16, 0x60FFFFFF);
        }
    }

    Slot slotAt(int x, int y) {
        SlotView view = viewAt(x, y);
        return view == null ? null : view.slot();
    }

    Slot hoveredSlot() {
        return hovered == null ? null : hovered.slot();
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        int mouseX = getContext().getMouseX();
        int mouseY = getContext().getMouseY();
        if ((mouseButton == 0 || mouseButton == 1) && isOverProgress(mouseX, mouseY)
            && screen.openRecipes(mouseButton)) {
            return Result.SUCCESS;
        }
        Slot slot = slotAt(mouseX, mouseY);
        if (slot == null) return Result.IGNORE;
        ClientScreenHandler.clickSlot(screen.getScreen(), slot);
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

    private SlotView viewAt(int mouseX, int mouseY) {
        for (SlotView view : views) {
            if (mouseX >= view.borderX() + 1 && mouseX < view.borderX() + 17
                && mouseY >= view.borderY() + 1
                && mouseY < view.borderY() + 17) {
                return view;
            }
        }
        return null;
    }

    @Override
    public void drawForeground(ModularGuiContext context) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) return;
        if (hovered != null) {
            List<String> lines = tooltipLines(mc, hovered.slot());
            if (!lines.isEmpty()) {
                RichTooltip tooltip = new RichTooltip().parent(context.getScreenArea());
                for (String line : lines) tooltip.add(line)
                    .newLine();
                context.queueForegroundRender(() -> tooltip.draw(context));
            }
        } else if (isOverProgress(context.getMouseX(), context.getMouseY())) {
            RichTooltip tooltip = new RichTooltip().parent(context.getScreenArea());
            tooltip.add(StatCollector.translateToLocal("gtquality.tool.nei_query"))
                .newLine();
            context.queueForegroundRender(() -> tooltip.draw(context));
        }
    }

    private void drawProgress() {
        GtMachineLayout layout = machineLayout;
        int arrowX = GtMachineLayout.ARROW_X, arrowY = layout.arrowY();
        GuiDraw.drawTexture(
            screen.texture(),
            arrowX,
            arrowY,
            GtMachineLayout.ARROW_WIDTH,
            GtMachineLayout.ARROW_HEIGHT,
            78,
            24,
            256,
            256);
        GtMachineProgress.Frame frame = progressSupplier.get();
        if (frame.width() > 0 && frame.height() > 0) {
            GuiDraw.drawTexture(
                screen.texture(),
                arrowX + frame.x(),
                arrowY + frame.y(),
                frame.width(),
                frame.height(),
                176 + frame.x(),
                frame.y(),
                256,
                256);
        }
    }

    private void drawItems() {
        RenderItem renderItem = GuiScreenAccessor.getItemRender();
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        for (SlotView view : views) {
            ItemStack stack = view.slot()
                .getStack();
            if (stack == null) continue;
            drawItem(renderItem, font, stack, view.borderX() + 1, view.borderY() + 1);
        }
    }

    private static void drawItem(RenderItem renderItem, FontRenderer font, ItemStack stack, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        Platform.setupDrawItem();
        renderItem.zLevel = 100;
        renderItem.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), stack, x, y);
        GuiDraw.afterRenderItemAndEffectIntoGUI(stack);
        renderItem.renderItemOverlayIntoGUI(font, mc.getTextureManager(), stack, x, y, null);
        renderItem.zLevel = 0;
        Platform.endDrawItem();
    }

    private static List<String> tooltipLines(Minecraft mc, Slot slot) {
        List<String> lines = new ArrayList<>();
        ItemStack stack = slot.getStack();
        boolean advanced = mc.gameSettings.advancedItemTooltips;
        if (stack != null) {
            lines.addAll(stack.getTooltip(mc.thePlayer, advanced));
        } else if (slot instanceof Slot_Base) {
            List<String> gtLines = ((Slot_Base) slot).getTooltip(mc.thePlayer, advanced);
            if (gtLines != null) lines.addAll(gtLines);
        }
        return lines;
    }
}
