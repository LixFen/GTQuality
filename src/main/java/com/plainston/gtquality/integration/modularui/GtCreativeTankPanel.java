package com.plainston.gtquality.integration.modularui;

import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;
import org.lwjgl.input.Keyboard;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.BoolValue;
import com.cleanroommc.modularui.value.StringValue;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;
import com.plainston.gtquality.GTQuality;
import com.plainston.gtquality.fluid.CreativeTank;
import com.plainston.gtquality.fluid.CreativeTankContainer;
import com.plainston.gtquality.fluid.CreativeTankPackets;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
final class GtCreativeTankPanel {

    private GtCreativeTankPanel() {}

    static void addWidgets(ModularPanel panel, CreativeTankContainer container, CreativeTank tank) {
        panel.child(
            new GtCreativeTankFluidWidget(container).pos(7, 7)
                .size(18, 18));
        panel.child(IKey.dynamic(() -> {
            FluidStack fluid = container.fluid;
            String name = fluid == null ? StatCollector.translateToLocal("gtquality.creative_tank.empty")
                : fluid.getLocalizedName();
            return Minecraft.getMinecraft().fontRenderer.trimStringToWidth(name, 114);
        })
            .asWidget()
            .pos(29, 12)
            .size(114, 10)
            .color(0x404040)
            .shadow(false));
        panel.child(
            new ButtonWidget<>().pos(149, 7)
                .size(20, 18)
                .overlay(IKey.str("X"))
                .tooltipBuilder(t -> t.addLine(IKey.lang("gtquality.creative_tank.clear")))
                .onMousePressed(button -> {
                    if (button != 0) return false;
                    send(container, 3, 0);
                    return true;
                }));

        panel.child(
            IKey.lang("gtquality.creative_tank.automatic")
                .asWidget()
                .pos(8, 38)
                .size(98, 10)
                .color(0x404040)
                .shadow(false));
        panel.child(new ToggleButton() {

            @Override
            public @NotNull Result onMousePressed(int button) {
                return button == 0 ? super.onMousePressed(button) : Result.IGNORE;
            }
        }.value(new BoolValue.Dynamic(() -> tank.autoOutput, enabled -> send(container, 4, enabled ? 1 : 0)))
            .overlay(false, IKey.lang("gtquality.creative_tank.off"))
            .overlay(true, IKey.lang("gtquality.creative_tank.on"))
            .pos(111, 32)
            .size(58, 18));

        RateField rate = new RateField(container, tank);
        panel.child(
            rate.pos(7, 57)
                .size(94, 18));
        panel.child(
            new ButtonWidget<>().pos(105, 57)
                .size(64, 18)
                .overlay(IKey.lang("gtquality.creative_tank.apply"))
                .onMousePressed(button -> {
                    if (button != 0) return false;
                    rate.submit();
                    return true;
                }));
    }

    private static void send(CreativeTankContainer container, int action, int value) {
        GTQuality.NETWORK.sendToServer(new CreativeTankPackets.Configure(container.windowId, action, value, null));
    }

    private static final class RateField extends TextFieldWidget {

        private final CreativeTankContainer container;
        private final CreativeTank tank;
        private String draft;

        RateField(CreativeTankContainer container, CreativeTank tank) {
            this.container = container;
            this.tank = tank;
            setMaxLength(10);
            setPattern(Pattern.compile("[0-9]*"));
            acceptsExpressions(false);
            // Focus can leave the field before the Apply button receives its press.
            value(
                new StringValue.Dynamic(
                    () -> draft == null ? Integer.toString(tank.outputRate) : draft,
                    text -> draft = text.equals(Integer.toString(tank.outputRate)) ? null : text));
        }

        @Override
        public @NotNull Result onKeyPressed(char character, int keyCode) {
            if (!isFocused()) return Result.IGNORE;
            if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
                submit();
                return Result.SUCCESS;
            }
            if (keyCode == Keyboard.KEY_ESCAPE) {
                reset();
                return Result.SUCCESS;
            }
            return super.onKeyPressed(character, keyCode);
        }

        private void reset() {
            if (isFocused()) getContext().removeFocus();
            draft = null;
            setText(Integer.toString(tank.outputRate));
        }

        void submit() {
            int rate = parseRate(getText());
            reset();
            if (rate >= 0 && rate != tank.outputRate) send(container, 1, rate);
        }
    }

    static int parseRate(String text) {
        try {
            int rate = Integer.parseInt(text);
            return rate >= 0 ? rate : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }
}
