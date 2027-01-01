package com.plainston.gtquality.integration.waila;

import java.awt.Dimension;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.common.registry.GameData;
import mcp.mobius.waila.api.IWailaCommonAccessor;
import mcp.mobius.waila.api.IWailaTooltipRenderer;
import mcp.mobius.waila.api.SpecialChars;
import mcp.mobius.waila.overlay.DisplayUtil;

/** Renders an item stack in a Waila tooltip while preserving its NBT. */
public final class GT6WailaItemRenderer implements IWailaTooltipRenderer {

    public static final String NAME = "gtquality.item";
    private static final int CACHE_LIMIT = 512;

    private final Map<String, ItemStack> cache = new HashMap<>();

    public static String create(ItemStack stack) {
        if (stack == null) return "";
        String registryName = GameData.getItemRegistry()
            .getNameForObject(stack.getItem());
        if (registryName == null) registryName = "";
        return SpecialChars.getRenderString(
            NAME,
            registryName,
            Integer.toString(stack.getItemDamage()),
            Integer.toString(stack.stackSize),
            encodeTag(stack.getTagCompound()));
    }

    public static String createLine(ItemStack stack, String text, float scale) {
        if (stack == null) return "";
        String registryName = GameData.getItemRegistry()
            .getNameForObject(stack.getItem());
        if (registryName == null) registryName = "";
        return SpecialChars.getRenderString(
            NAME,
            registryName,
            Integer.toString(stack.getItemDamage()),
            Integer.toString(stack.stackSize),
            encodeTag(stack.getTagCompound()),
            sanitize(text),
            Float.toString(scale));
    }

    private static String sanitize(String text) {
        if (text == null) return "";
        return text.replace("}", "")
            .replace("\u0082", "");
    }

    @Override
    public Dimension getSize(String[] params, IWailaCommonAccessor accessor) {
        if (hasText(params)) {
            float scale = scale(params);
            int textWidth = Minecraft.getMinecraft().fontRenderer.getStringWidth(params[4]);
            return new Dimension(
                Math.max(1, (int) Math.ceil((18 + textWidth) * scale)),
                Math.max(1, (int) Math.ceil(16 * scale)));
        }
        return new Dimension(16, 16);
    }

    @Override
    public void draw(String[] params, IWailaCommonAccessor accessor) {
        if (params.length < 3) return;
        String key = cacheKey(params);
        ItemStack stack = cache.get(key);
        if (stack == null) {
            stack = decode(params);
            if (stack == null) return;
            if (cache.size() >= CACHE_LIMIT) cache.clear();
            cache.put(key, stack);
        }
        boolean withText = hasText(params);
        if (withText) {
            GL11.glPushMatrix();
            float scale = scale(params);
            GL11.glScalef(scale, scale, 1.0F);
        }
        net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
        DisplayUtil.renderStack(0, 0, stack);
        net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
        if (withText) {
            Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(params[4], 18, 4, 0xFFFFFFFF);
            GL11.glPopMatrix();
        }
    }

    private static boolean hasText(String[] params) {
        return params.length > 4 && !params[4].isEmpty();
    }

    private static float scale(String[] params) {
        if (params.length <= 5) return 1.0F;
        try {
            return Float.parseFloat(params[5]);
        } catch (NumberFormatException ignored) {
            return 1.0F;
        }
    }

    private static String cacheKey(String[] params) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < Math.min(4, params.length); i++) builder.append(params[i])
            .append('\u0001');
        return builder.toString();
    }

    private static ItemStack decode(String[] params) {
        String registryName = params[0];
        if (registryName.isEmpty()) return null;
        try {
            Item item = (Item) GameData.getItemRegistry()
                .getObject(registryName);
            if (item == null) return null;
            int meta = Integer.parseInt(params[1]);
            int count = Math.max(1, Integer.parseInt(params[2]));
            ItemStack stack = new ItemStack(item, count, meta);
            if (params.length > 3 && !params[3].isEmpty()) {
                stack.setTagCompound(decodeTag(params[3]));
            }
            return stack;
        } catch (RuntimeException | IOException ignored) {
            return null;
        }
    }

    private static String encodeTag(NBTTagCompound tag) {
        if (tag == null) return "";
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream output = new DataOutputStream(bytes);
            CompressedStreamTools.write(tag, output);
            output.close();
            return toHex(bytes.toByteArray());
        } catch (IOException ignored) {
            return "";
        }
    }

    private static NBTTagCompound decodeTag(String encoded) throws IOException {
        byte[] bytes = fromHex(encoded);
        DataInputStream input = new DataInputStream(new ByteArrayInputStream(bytes));
        NBTTagCompound tag = CompressedStreamTools.read(input);
        input.close();
        return tag;
    }

    private static String toHex(byte[] bytes) {
        char[] hex = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xFF;
            hex[i * 2] = Character.forDigit(value >>> 4, 16);
            hex[i * 2 + 1] = Character.forDigit(value & 0x0F, 16);
        }
        return new String(hex);
    }

    private static byte[] fromHex(String text) {
        if ((text.length() & 1) != 0) return new byte[0];
        byte[] bytes = new byte[text.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int high = Character.digit(text.charAt(i * 2), 16);
            int low = Character.digit(text.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) return new byte[0];
            bytes[i] = (byte) ((high << 4) | low);
        }
        return bytes;
    }
}
