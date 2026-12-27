package com.plainston.gtquality.integration.waila;

import java.awt.Dimension;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import org.lwjgl.opengl.GL11;

import mcp.mobius.waila.api.IWailaCommonAccessor;
import mcp.mobius.waila.api.IWailaVariableWidthTooltipRenderer;
import mcp.mobius.waila.api.SpecialChars;

/** Renders a labelled fluid/energy gauge in a Waila tooltip. */
public final class GT6WailaFluidRenderer implements IWailaVariableWidthTooltipRenderer {

    public static final String NAME = "gtquality.fluid";
    private static final int HEIGHT = 12;
    private static final float ICON_SCALE = 0.75F;

    private int maxLineWidth;

    public static String create(String label, String fluidName, String localizedName, long amount, long capacity) {
        return SpecialChars.getRenderString(
            NAME,
            sanitize(label),
            sanitize(fluidName == null ? "EMPTYFLUID" : fluidName),
            sanitize(localizedName),
            Long.toString(Math.max(0, amount)),
            Long.toString(Math.max(0, capacity)));
    }

    public static String createIcon(String fluidName, String localizedName, long amount) {
        return SpecialChars.getRenderString(
            NAME,
            "",
            sanitize(fluidName == null ? "EMPTYFLUID" : fluidName),
            sanitize(localizedName),
            Long.toString(Math.max(0, amount)),
            "0",
            "icon");
    }

    private static String sanitize(String text) {
        if (text == null) return "";
        return text.replace("}", "")
            .replace("\u0082", "");
    }

    @Override
    public Dimension getSize(String[] params, IWailaCommonAccessor accessor) {
        int width = Minecraft.getMinecraft().fontRenderer.getStringWidth(buildText(params)) + (isIcon(params) ? 16 : 4);
        if (isIcon(params)) {
            return new Dimension(
                Math.max(1, (int) Math.ceil(width * ICON_SCALE)),
                Math.max(1, (int) Math.ceil(HEIGHT * ICON_SCALE)));
        }
        return new Dimension(width, HEIGHT);
    }

    @Override
    public void draw(String[] params, IWailaCommonAccessor accessor) {
        String fluidName = params.length > 1 ? params[1] : "EMPTYFLUID";
        boolean empty = "EMPTYFLUID".equals(fluidName);
        long amount = parseLong(params, 3);
        long capacity = parseLong(params, 4);
        Fluid fluid = empty ? null : FluidRegistry.getFluid(fluidName);
        if (isIcon(params)) {
            GL11.glPushMatrix();
            GL11.glScalef(ICON_SCALE, ICON_SCALE, 1.0F);
            drawIcon(params, fluid, empty);
            GL11.glPopMatrix();
            return;
        }
        int width = Math.max(1, maxLineWidth > 0 ? maxLineWidth : getSize(params, accessor).width);
        double ratio = capacity <= 0 ? 1.0
            : Math.max(0.0, Math.min(1.0, (double) amount / Math.max((double) capacity, (double) amount)));

        Gui.drawRect(1, 1, width - 1, HEIGHT - 1, 0xFF222222);
        if (!empty && fluid != null && fluid.getIcon() != null && ratio > 0.0) {
            int fillWidth = Math.max(1, (int) Math.round((width - 3) * ratio));
            drawFluid(fluid, 1, 0, fillWidth, HEIGHT);
        } else if (!empty && fluid != null && ratio > 0.0) {
            int fillWidth = Math.max(1, (int) Math.round((width - 3) * ratio));
            Gui.drawRect(1, 1, 1 + fillWidth, HEIGHT - 1, fluid.getColor() | 0xFF000000);
        }

        Gui.drawRect(0, 0, width, 1, 0xFF505050);
        Gui.drawRect(0, HEIGHT - 1, width, HEIGHT, 0xFF505050);
        Gui.drawRect(0, 0, 1, HEIGHT, 0xFF505050);
        Gui.drawRect(width - 1, 0, width, HEIGHT, 0xFF505050);
        Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(buildText(params), 2, 2, 0xFFFFFFFF);
    }

    private static void drawIcon(String[] params, Fluid fluid, boolean empty) {
        Gui.drawRect(1, 1, 11, 11, 0xFF222222);
        if (!empty && fluid != null) {
            if (fluid.getIcon() != null) drawFluid(fluid, 1, 1, 10, 10);
            else Gui.drawRect(1, 1, 11, 11, fluid.getColor() | 0xFF000000);
        }
        Gui.drawRect(0, 0, 12, 1, 0xFF505050);
        Gui.drawRect(0, 11, 12, 12, 0xFF505050);
        Gui.drawRect(0, 0, 1, 12, 0xFF505050);
        Gui.drawRect(11, 0, 12, 12, 0xFF505050);
        Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(buildText(params), 13, 2, 0xFFFFFFFF);
    }

    private static void drawFluid(Fluid fluid, int x, int y, int width, int height) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        int color = fluid.getColor();
        float red = ((color >>> 16) & 0xFF) / 255.0F;
        float green = ((color >>> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        GL11.glColor4f(red, green, blue, 1.0F);
        IIcon icon = fluid.getIcon();
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0, icon.getMinU(), icon.getMaxV());
        tessellator.addVertexWithUV(x + width, y + height, 0, icon.getMaxU(), icon.getMaxV());
        tessellator.addVertexWithUV(x + width, y, 0, icon.getMaxU(), icon.getMinV());
        tessellator.addVertexWithUV(x, y, 0, icon.getMinU(), icon.getMinV());
        tessellator.draw();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static String buildText(String[] params) {
        String label = params.length > 0 ? params[0] : "";
        String fluidName = params.length > 1 ? params[1] : "EMPTYFLUID";
        String localizedName = params.length > 2 ? params[2] : "";
        long amount = parseLong(params, 3);
        long capacity = parseLong(params, 4);
        boolean empty = "EMPTYFLUID".equals(fluidName);
        String suffix = localizedName.isEmpty() ? (empty ? "" : fluidName) : localizedName;
        String unit = unit();
        if (isIcon(params)) {
            return String.format(Locale.ROOT, "%s %s %s", formatAmount(amount), unit, suffix)
                .trim();
        }
        if (label.isEmpty()) {
            return String.format(Locale.ROOT, "%s: %s %s", suffix, formatAmount(amount), unit)
                .trim();
        }
        if (capacity <= 0) {
            return String.format(Locale.ROOT, "%s: %s %s %s", label, formatAmount(amount), unit, suffix)
                .trim();
        }
        return String
            .format(
                Locale.ROOT,
                "%s: %s %s / %s %s (%.1f%%) %s",
                label,
                formatAmount(amount),
                unit,
                formatAmount(capacity),
                unit,
                (double) amount * 100.0 / capacity,
                suffix)
            .trim();
    }

    private static boolean isIcon(String[] params) {
        return params.length > 5 && "icon".equals(params[5]);
    }

    private static String unit() {
        String key = "hud.wdmla.msg.millibucket";
        String value = StatCollector.translateToLocal(key);
        return value == null || value.isEmpty() || key.equals(value) ? "mB" : value;
    }

    private static String formatAmount(long amount) {
        return String.format(Locale.ROOT, "%,d", amount);
    }

    private static long parseLong(String[] params, int index) {
        if (params.length <= index) return 0L;
        try {
            return Long.parseLong(params[index]);
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    @Override
    public void setMaxLineWidth(int width) {
        maxLineWidth = width;
    }

    @Override
    public int getMaxLineWidth() {
        return maxLineWidth;
    }
}
