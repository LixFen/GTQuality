package com.plainston.gtquality.integration.modularui;

import java.util.List;

import net.minecraft.client.Minecraft;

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
final class GtSideButtonWidget extends Widget<GtSideButtonWidget> implements Interactable {

    private final ModularGtScreen screen;
    private final int relativeSide;

    GtSideButtonWidget(ModularGtScreen screen, int relativeSide) {
        this.screen = screen;
        this.relativeSide = relativeSide;
        tooltipBuilder(tooltip -> {
            tooltip.addLine(screen.sideTitle(relativeSide));
            List<String> roleLines = screen.sideDescription(relativeSide);
            for (String line : roleLines) tooltip.addLine(line);
            String hint = screen.sideActionHint(relativeSide);
            if (hint != null) tooltip.addLine(hint);
        });
    }

    @Override
    protected WidgetThemeEntry<?> getWidgetThemeInternal(ITheme theme) {
        return theme.getButtonTheme();
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        if (screen.isSideBlocked(relativeSide)) {
            GuiDraw.drawRect(0, 0, getArea().width, getArea().height, 0xB0707070);
        } else if (screen.sideMatchesAction(relativeSide)) {
            GuiDraw.drawRect(0, 0, getArea().width, getArea().height, 0x5030C030);
        }
        String label = screen.relativeShort(relativeSide);
        int textWidth = Minecraft.getMinecraft().fontRenderer.getStringWidth(label);
        GuiDraw.drawText(label, (getArea().width - textWidth) / 2F, (getArea().height - 8) / 2F, 1F, 0xFFFFFF, true);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        markTooltipDirty();
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        if (mouseButton == 0 && screen.chooseSide(relativeSide)) {
            Interactable.playButtonClickSound();
        }
        return Result.SUCCESS;
    }
}
