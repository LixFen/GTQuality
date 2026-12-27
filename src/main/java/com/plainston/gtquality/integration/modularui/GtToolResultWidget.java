package com.plainston.gtquality.integration.modularui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.Widget;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Draws GT6 tool-click feedback over the machine panel and dismisses on click or timeout. */
@SideOnly(Side.CLIENT)
final class GtToolResultWidget extends Widget<GtToolResultWidget> implements Interactable {

    private static final int DISPLAY_TICKS = 200;

    private List<String> lines = Collections.emptyList();
    private int ticksLeft;

    GtToolResultWidget() {
        disableThemeBackground(true);
        disableHoverBackground();
        disableHoverOverlay();
    }

    void show(List<String> newLines) {
        if (newLines == null || newLines.isEmpty()) {
            clear();
            return;
        }
        lines = new ArrayList<>(newLines);
        ticksLeft = DISPLAY_TICKS;
        setEnabled(true);
    }

    void clear() {
        lines = Collections.emptyList();
        ticksLeft = 0;
        setEnabled(false);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!lines.isEmpty() && --ticksLeft <= 0) clear();
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        if (lines.isEmpty()) return;
        int width = getArea().width;
        int height = getArea().height;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int maxTextWidth = Math.max(24, width - 24);
        List<String> wrapped = new ArrayList<>();
        for (String line : lines) wrapped.addAll(font.listFormattedStringToWidth(line, maxTextWidth));
        int maxLines = Math.max(1, (height - 16) / 10);
        if (wrapped.size() > maxLines) {
            wrapped = new ArrayList<>(wrapped.subList(0, maxLines));
            wrapped.set(maxLines - 1, "...");
        }
        int textWidth = 0;
        for (String line : wrapped) textWidth = Math.max(textWidth, font.getStringWidth(line));
        int boxWidth = Math.min(width - 8, Math.max(60, textWidth + 8));
        int boxHeight = wrapped.size() * 10 + 8;
        int boxX = (width - boxWidth) / 2;
        int boxY = (height - boxHeight) / 2;
        GuiDraw.drawRect(boxX, boxY, boxWidth, boxHeight, 0xE8000000);
        GuiDraw.drawRect(boxX, boxY, boxWidth, 1, 0xFF7070B0);
        GuiDraw.drawRect(boxX, boxY + boxHeight - 1, boxWidth, 1, 0xFF7070B0);
        GuiDraw.drawRect(boxX, boxY, 1, boxHeight, 0xFF7070B0);
        GuiDraw.drawRect(boxX + boxWidth - 1, boxY, 1, boxHeight, 0xFF7070B0);
        for (int i = 0; i < wrapped.size(); i++) {
            GuiDraw.drawText(wrapped.get(i), boxX + 4, boxY + 5 + i * 10, 1F, 0xFFFFFFFF, true);
        }
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        clear();
        return Result.SUCCESS;
    }
}
