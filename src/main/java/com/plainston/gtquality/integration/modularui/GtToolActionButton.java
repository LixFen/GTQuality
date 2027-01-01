package com.plainston.gtquality.integration.modularui;

import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.ITheme;
import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.Widget;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
final class GtToolActionButton extends Widget<GtToolActionButton> implements Interactable {

    private final ModularGtScreen screen;
    private final GtToolAction action;
    private final int buttonY;
    private ItemStack playerTool;

    GtToolActionButton(ModularGtScreen screen, GtToolAction action, int buttonY) {
        this.screen = screen;
        this.action = action;
        this.buttonY = buttonY;
        playerTool = screen.findUsableTool(action.toolType());
        tooltipBuilder(tooltip -> {
            tooltip.addLine(action.description());
            if (action.requiresSide()) {
                tooltip.addLine(EnumChatFormatting.GRAY + StatCollector.translateToLocal("gtquality.tool.choose_side"));
            }
            if (playerTool != null) {
                tooltip.addLine(EnumChatFormatting.DARK_GRAY + action.toolName());
            } else {
                tooltip.addLine(
                    EnumChatFormatting.RED
                        + StatCollector.translateToLocalFormatted("gtquality.tool.missing", action.toolName()));
            }
        });
    }

    @Override
    protected WidgetThemeEntry<?> getWidgetThemeInternal(ITheme theme) {
        return theme.getButtonTheme();
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        ItemStack icon = playerTool != null ? playerTool : GtToolSupport.defaultIcon(action.toolType());
        if (icon != null) GuiDraw.drawItem(icon, 1, 1, 16, 16, context.getCurrentDrawingZ());
        if (playerTool == null) {
            GuiDraw.drawRect(0, 0, getArea().width, getArea().height, 0xB0707070);
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        boolean wasAvailable = playerTool != null;
        playerTool = screen.findUsableTool(action.toolType());
        if (wasAvailable != (playerTool != null)) markTooltipDirty();
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        if (mouseButton == 0 && screen.findUsableTool(action.toolType()) != null) {
            screen.onToolActionPressed(action, buttonY);
            Interactable.playButtonClickSound();
        }
        return Result.SUCCESS;
    }
}
