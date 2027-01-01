package com.plainston.gtquality.integration.bogosorter;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.bogosorter.BogoSortAPI;
import com.cleanroommc.bogosorter.ClientEventHandler;
import com.cleanroommc.bogosorter.client.keybinds.control.BSKeybinds;
import com.cleanroommc.bogosorter.common.config.BogoSorterConfig;
import com.cleanroommc.bogosorter.common.sort.ButtonHandler;
import com.cleanroommc.bogosorter.common.sort.SlotGroup;
import com.cleanroommc.bogosorter.mixins.early.minecraft.SlotAccessor;
import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetTheme;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.widget.Widget;
import com.plainston.gtquality.integration.modularui.ModularGtScreen;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** ModularUI version of BogoSorter's sort/config buttons for GT6 container screens. */
@SideOnly(Side.CLIENT)
final class BogoSortButton extends Widget<BogoSortButton> implements Interactable {

    static final int SIZE = ButtonHandler.BUTTON_SIZE;

    private static final int COLOR_NORMAL = 14737632;
    private static final int COLOR_HOVERED = 16777120;

    private final ModularGtScreen screen;
    private final SlotGroup group;
    private final boolean sort;

    BogoSortButton(ModularGtScreen screen, SlotGroup group, boolean sort) {
        this.screen = screen;
        this.group = group;
        this.sort = sort;
        disableThemeBackground(true);
        disableHoverBackground();
        disableHoverOverlay();
        tooltipBuilder(tooltip -> {
            if (sort) {
                tooltip.addLine(I18n.format("key.sort_gui"));
                tooltip.addLine(
                    EnumChatFormatting.DARK_GRAY + I18n.format("key.tooltip.keybind")
                        + " : "
                        + GameSettings.getKeyDisplayString(BSKeybinds.sortKeyInGUI.getKeyCode()));
            } else {
                tooltip.addLine(I18n.format("key.sort_config"));
                tooltip.addLine(
                    EnumChatFormatting.DARK_GRAY + I18n.format("key.tooltip.keybind")
                        + " : "
                        + GameSettings.getKeyDisplayString(BSKeybinds.configGuiKey.getKeyCode()));
            }
        });
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        boolean enabled = BogoSorterConfig.buttonEnabled;
        if (isEnabled() != enabled) setEnabled(enabled);
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        if (!BogoSorterConfig.buttonEnabled) return;
        WidgetTheme theme = getActiveWidgetTheme(widgetTheme, false);
        int width = getArea().width, height = getArea().height;
        Color.setGlColor(BogoSorterConfig.buttonColor);
        ButtonHandler.BUTTON_BACKGROUND.draw(context, 0, 0, width, height, theme);
        Color.resetGlColor();
        int color = isHovering() ? COLOR_HOVERED : COLOR_NORMAL;
        Color.setGlColor(color);
        UITexture icon = sort ? ButtonHandler.BUTTON_SORT : ButtonHandler.BUTTON_SETTINGS;
        icon.draw(context, 0, 0, width, height, theme);
        Color.resetGlColor();
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        if ((mouseButton != 0 && mouseButton != 1) || !BogoSorterConfig.buttonEnabled) return Result.IGNORE;
        if (sort) {
            List<SlotAccessor> slots = group.getSlots();
            if (!slots.isEmpty()) ClientEventHandler.sort(screen, slots.get(0));
        } else {
            BogoSortAPI.INSTANCE.openConfigGui(screen);
            Interactable.playButtonClickSound();
        }
        return Result.SUCCESS;
    }
}
