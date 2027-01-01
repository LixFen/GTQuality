package com.plainston.gtquality.integration.modularui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.core.mixins.early.minecraft.GuiContainerAccessor;
import com.cleanroommc.modularui.core.mixins.early.minecraft.GuiScreenAccessor;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.screen.RichTooltip;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.utils.Platform;
import com.cleanroommc.modularui.widget.Widget;
import com.github.bsideup.jabel.Desugar;
import com.plainston.gtquality.integration.bogosorter.BogoSorterBridge;

import codechicken.nei.guihook.GuiContainerManager;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.gui.Slot_Render;

/** Draws the original GT6 slot artwork and progress arrow on the GT5u panel. */
@SideOnly(Side.CLIENT)
final class GtPanelWidget extends Widget<GtPanelWidget> implements Interactable {

    @Desugar
    record SlotView(Slot slot, int borderX, int borderY, int textureX, int textureY, boolean textured) {

        static SlotView fromOriginal(Slot slot, int x, int y, ResourceLocation texture) {
            // Capture UVs before the layout moves the slot. GT6 stores item positions one pixel inside the frame.
            int u = slot.xDisplayPosition - 1;
            int v = slot.yDisplayPosition - 1;
            String path = texture.getResourcePath();
            // Large chests and filters draw the lower half from a fixed strip regardless of visible rows.
            boolean split = path.equals("textures/gui/chests/54.png")
                || path.equals("textures/gui/machines/Filter.png");
            if (split && slot.inventory instanceof InventoryPlayer) {
                int index = slot.getSlotIndex();
                v = 139 + (index < 9 ? 58 : (index / 9 - 1) * 18);
            }
            boolean textured = !path.equals("textures/gui/void.png") && u >= 0 && v >= 0 && u <= 238 && v <= 238;
            return new SlotView(slot, x, y, u, v, textured);
        }
    }

    private final boolean nei = Loader.isModLoaded("NotEnoughItems");
    private final ModularGtScreen screen;
    private final List<SlotView> views;
    private final GtMachineProgress.FrameSupplier progressSupplier;
    private final GtMachineLayout machineLayout;

    GtPanelWidget(ModularGtScreen screen, List<SlotView> views, GtMachineProgress.FrameSupplier progressSupplier,
        GtMachineLayout machineLayout) {
        this.screen = screen;
        this.views = views;
        this.progressSupplier = progressSupplier;
        this.machineLayout = machineLayout;
        disableThemeBackground(true);
    }

    private boolean isOverProgress(int x, int y) {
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
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        int mouseX = getContext().getMouseX();
        int mouseY = getContext().getMouseY();
        if ((mouseButton == 0 || mouseButton == 1) && isOverProgress(mouseX, mouseY)
            && screen.openRecipes(mouseButton)) {
            return Result.SUCCESS;
        }
        return Result.IGNORE;
    }

    @Override
    public void drawForeground(ModularGuiContext context) {
        if (context.getTopHovered() != this || !isOverProgress(context.getMouseX(), context.getMouseY())) return;
        RichTooltip tooltip = new RichTooltip().parent(context.getScreenArea());
        tooltip.add(StatCollector.translateToLocal("gtquality.tool.nei_query"));
        context.queueForegroundRender(() -> tooltip.draw(context));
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
        GuiContainerAccessor gui = (GuiContainerAccessor) screen;
        ItemStack held = Minecraft.getMinecraft().thePlayer.inventory.getItemStack();
        boolean bogoSorter = BogoSorterBridge.isAvailable();
        for (SlotView view : views) {
            Slot slot = view.slot();
            if (bogoSorter) BogoSorterBridge.beginSlot(screen, slot);
            try {
                if (nei) drawNeiLayer(slot, false);
                drawSlot(gui, slot, held);
                if (nei) drawNeiLayer(slot, true);
            } finally {
                if (bogoSorter) BogoSorterBridge.endSlot(screen, slot);
            }
        }
    }

    private void drawNeiLayer(Slot slot, boolean overlay) {
        GuiContainerManager manager = GuiContainerManager.getManager();
        if (manager == null || manager.window != screen) return;
        if (overlay) manager.renderSlotOverlay(slot);
        else manager.renderSlotUnderlay(slot);
    }

    private void drawSlot(GuiContainerAccessor gui, Slot slot, ItemStack held) {
        ItemStack stack = slot.getStack();
        String label = null;
        int x = slot.xDisplayPosition, y = slot.yDisplayPosition;
        if (slot == gui.getClickedSlot() && gui.getDraggedStack() != null) {
            if (!gui.getIsRightMouseClick() || stack == null) return;
            stack = stack.copy();
            stack.stackSize /= 2;
        } else if (held != null && gui.getDragSplitting()
            && gui.getDragSplittingSlots()
                .contains(slot)) {
                    if (gui.getDragSplittingSlots()
                        .size() == 1) return;
                    if (Container.func_94527_a(slot, held, true) && screen.inventorySlots.canDragIntoSlot(slot)) {
                        int existing = stack == null ? 0 : stack.stackSize;
                        stack = held.copy();
                        Container
                            .func_94525_a(gui.getDragSplittingSlots(), gui.getDragSplittingLimit(), stack, existing);
                        int limit = Math.min(stack.getMaxStackSize(), slot.getSlotStackLimit());
                        if (stack.stackSize > limit) {
                            stack.stackSize = limit;
                            label = EnumChatFormatting.YELLOW.toString() + limit;
                        }
                        GuiDraw.drawRect(x, y, 16, 16, 0x80FFFFFF);
                    } else {
                        gui.getDragSplittingSlots()
                            .remove(slot);
                        gui.invokeUpdateDragSplitting();
                    }
                }
        if (stack == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        RenderItem renderItem = GuiScreenAccessor.getItemRender();
        FontRenderer font = mc.fontRenderer;
        float previousZ = renderItem.zLevel;
        Platform.setupDrawItem();
        try {
            renderItem.zLevel = 100;
            renderItem.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), stack, x, y);
            GuiDraw.afterRenderItemAndEffectIntoGUI(stack);
            renderItem.renderItemOverlayIntoGUI(font, mc.getTextureManager(), stack, x, y, label);
        } finally {
            renderItem.zLevel = previousZ;
            Platform.endDrawItem();
        }
    }
}
