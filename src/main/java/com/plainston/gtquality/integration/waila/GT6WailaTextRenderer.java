package com.plainston.gtquality.integration.waila;

import java.awt.Dimension;

import net.minecraft.client.Minecraft;

import org.lwjgl.opengl.GL11;

import mcp.mobius.waila.api.IWailaCommonAccessor;
import mcp.mobius.waila.api.IWailaVariableWidthTooltipRenderer;
import mcp.mobius.waila.api.SpecialChars;

/** Renders a scaled text line in a Waila tooltip. */
public final class GT6WailaTextRenderer implements IWailaVariableWidthTooltipRenderer {

    public static final String NAME = "gtquality.text";

    private int maxLineWidth;

    public static String create(String text, float scale) {
        return SpecialChars.getRenderString(NAME, sanitize(text), Float.toString(scale));
    }

    private static String sanitize(String text) {
        if (text == null) return "";
        return text.replace("}", "")
            .replace("\u0082", "");
    }

    @Override
    public Dimension getSize(String[] params, IWailaCommonAccessor accessor) {
        float scale = scale(params);
        int width = Minecraft.getMinecraft().fontRenderer.getStringWidth(text(params));
        return new Dimension(
            Math.max(1, (int) Math.ceil(width * scale)),
            Math.max(1, (int) Math.ceil(Minecraft.getMinecraft().fontRenderer.FONT_HEIGHT * scale)));
    }

    @Override
    public void draw(String[] params, IWailaCommonAccessor accessor) {
        float scale = scale(params);
        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, 1.0F);
        Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(text(params), 0, 0, 0xFFFFFFFF);
        GL11.glPopMatrix();
    }

    @Override
    public void setMaxLineWidth(int width) {
        maxLineWidth = width;
    }

    @Override
    public int getMaxLineWidth() {
        return maxLineWidth;
    }

    private static String text(String[] params) {
        return params.length > 0 ? params[0] : "";
    }

    private static float scale(String[] params) {
        if (params.length <= 1) return 1.0F;
        try {
            return Float.parseFloat(params[1]);
        } catch (NumberFormatException ignored) {
            return 1.0F;
        }
    }
}
