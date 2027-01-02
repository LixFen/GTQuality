package com.plainston.gtquality.render;

import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class ItemBarRenderer {

    private static final int WIDTH = 13;
    private static final FloatBuffer BAR_COLOR = BufferUtils.createFloatBuffer(4);

    /** Horizontal bars fill to the right, vertical bars fill upwards. Insets move towards the item center. */
    public enum Edge {

        TOP,
        BOTTOM,
        LEFT,
        RIGHT;

        int x(int inset) {
            if (this == LEFT) return 1 + inset;
            if (this == RIGHT) return 13 - inset;
            return 2;
        }

        int y(int inset) {
            if (this == TOP) return 1 + inset;
            if (this == BOTTOM) return 13 - inset;
            return 15;
        }

        int dx(int length) {
            return vertical() ? 0 : length;
        }

        int dy(int length) {
            return vertical() ? -length : 0;
        }

        private boolean vertical() {
            return this == LEFT || this == RIGHT;
        }
    }

    private ItemBarRenderer() {}

    public static int width(long value, long capacity) {
        if (capacity <= 0 || value <= 0) return 0;
        return (int) Math.round((double) WIDTH * Math.min(value, capacity) / capacity);
    }

    static int tankWidth(long amount, long capacity) {
        if (amount <= 0 || capacity <= 0) return 0;
        return Math.max(1, width(amount, capacity));
    }

    /** Draw at the item's x origin and the requested row, using a filled width in pixels. */
    public static void drawGradientBar(int x, int y, int width, int left, int right) {
        drawBar(x + 2, y, Edge.BOTTOM, width, left, right, null, false);
    }

    public static void drawTextureBar(int x, int y, int width, IIcon icon, int tint) {
        // A fluid without a registered sprite still has a usable tint.
        drawBar(x + 2, y, Edge.BOTTOM, width, tint, tint, icon, false);
    }

    /** Coordinates are the top-left of the 16x16 item. Inset and fill are in GUI pixels. */
    public static void drawGradientBar(int x, int y, Edge edge, int inset, int fill, int start, int end) {
        drawBar(x + edge.x(inset), y + edge.y(inset), edge, fill, start, end, null, false);
    }

    /** Uses the same placement as the gradient bar, with the texture clipped along the fill direction. */
    public static void drawTextureBar(int x, int y, Edge edge, int inset, int fill, IIcon icon, int tint) {
        drawTextureBar(x, y, edge, inset, fill, icon, tint, false);
    }

    /** Reverse fills from the top or right, keeping the texture fixed against the background. */
    public static void drawTextureBar(int x, int y, Edge edge, int inset, int fill, IIcon icon, int tint,
        boolean reverse) {
        drawBar(x + edge.x(inset), y + edge.y(inset), edge, fill, tint, tint, icon, reverse);
    }

    static int fillOffset(int fill, boolean reverse) {
        return reverse ? WIDTH - fill : 0;
    }

    private static void drawBar(int x, int y, Edge edge, int fill, int start, int end, IIcon icon, boolean reverse) {
        boolean texture2d = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        int blendSrc = GL11.glGetInteger(GL11.GL_BLEND_SRC);
        int blendDst = GL11.glGetInteger(GL11.GL_BLEND_DST);
        int shadeModel = GL11.glGetInteger(GL11.GL_SHADE_MODEL);
        saveColor(BAR_COLOR);
        try {
            GL11.glShadeModel(GL11.GL_SMOOTH);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            quad(x, y, edge, 0, WIDTH, 2, 190, 0, 0, null);
            if (fill > 0) {
                int length = Math.min(fill, WIDTH);
                quad(x, y, edge, fillOffset(length, reverse), length, 1, 191, start, end, icon);
            }
        } finally {
            GL11.glShadeModel(shadeModel);
            setEnabled(GL11.GL_TEXTURE_2D, texture2d);
            setEnabled(GL11.GL_LIGHTING, lighting);
            GL11.glBlendFunc(blendSrc, blendDst);
            setEnabled(GL11.GL_BLEND, blend);
            restoreColor(BAR_COLOR);
        }
    }

    static void setEnabled(int cap, boolean enabled) {
        if (enabled) GL11.glEnable(cap);
        else GL11.glDisable(cap);
    }

    static void saveColor(FloatBuffer buffer) {
        buffer.clear();
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, buffer);
    }

    static void restoreColor(FloatBuffer buffer) {
        GL11.glColor4f(buffer.get(0), buffer.get(1), buffer.get(2), buffer.get(3));
    }

    static double rowCenter(int height) {
        return (height / 2 + 0.5) * 16.0 / height;
    }

    static double textureEnd(int width) {
        return 16.0 * width / WIDTH;
    }

    private static void quad(int x, int y, Edge edge, int offset, int length, int thickness, int z, int start, int end,
        IIcon icon) {
        x += edge.dx(offset);
        y += edge.dy(offset);
        // Rotate both axes together so the vertex winding and texture direction stay consistent.
        int dx = edge.dx(length);
        int dy = edge.dy(length);
        int tx = -edge.dy(thickness);
        int ty = edge.dx(thickness);
        int texture = 0;
        float u = 0;
        float v = 0;
        float uEnd = 0;
        if (icon != null) {
            u = icon.getInterpolatedU(textureEnd(offset));
            v = icon.getInterpolatedV(rowCenter(icon.getIconHeight()));
            uEnd = icon.getInterpolatedU(textureEnd(offset + length));
            texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        }
        try {
            if (icon != null) {
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(TextureMap.locationBlocksTexture);
            }
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.setColorOpaque_I(start);
            if (icon != null) tessellator.setTextureUV(u, v);
            tessellator.addVertex(x + tx, y + ty, z);
            tessellator.setColorOpaque_I(end);
            if (icon != null) tessellator.setTextureUV(uEnd, v);
            tessellator.addVertex(x + dx + tx, y + dy + ty, z);
            tessellator.addVertex(x + dx, y + dy, z);
            tessellator.setColorOpaque_I(start);
            if (icon != null) tessellator.setTextureUV(u, v);
            tessellator.addVertex(x, y, z);
            tessellator.draw();
        } finally {
            if (icon != null) GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        }
    }
}
