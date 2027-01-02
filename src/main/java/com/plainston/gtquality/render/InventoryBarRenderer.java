package com.plainston.gtquality.render;

import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.fluids.FluidStack;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.plainston.gtquality.GTQualityConfig;

import gregapi.block.multitileentity.MultiTileEntityClassContainer;
import gregapi.block.multitileentity.MultiTileEntityItemInternal;
import gregapi.block.multitileentity.MultiTileEntityRegistry;
import gregapi.data.CS;
import gregapi.data.FL;
import gregapi.data.TD;
import gregapi.fluid.FluidTankGT;
import gregapi.item.IItemEnergy;
import gregapi.item.multiitem.MultiItemTool;
import gregapi.render.RendererBlockTextured;
import gregapi.tileentity.energy.TileEntityBase08Battery;
import gregapi.tileentity.tank.TileEntityBase08Barrel;
import gregtech.tileentity.multiblocks.MultiTileEntityTank;

public final class InventoryBarRenderer implements IItemRenderer {

    private static final InventoryBarRenderer INSTANCE = new InventoryBarRenderer();
    private static final RenderItem ICON_RENDERER = new RenderItem();
    private static final FloatBuffer RENDER_COLOR = BufferUtils.createFloatBuffer(4);

    private InventoryBarRenderer() {}

    public static void install() {
        MinecraftForgeClient.registerItemRenderer(CS.ToolsGT.sMetaTool, INSTANCE);
        MultiTileEntityRegistry registry = MultiTileEntityRegistry.getRegistry("gt.multitileentity");
        if (registry != null)
            MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(registry.mBlock), INSTANCE);
    }

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        boolean inventory = GTQualityConfig.gtmToolBars && type == ItemRenderType.INVENTORY;
        if (stack.getItem() == CS.ToolsGT.sMetaTool) return inventory;
        // GT6 records the stack NBT even when it delegates rendering to Minecraft.
        RendererBlockTextured.INSTANCE.handleRenderType(stack, type);
        if (!inventory) return false;
        MultiTileEntityClassContainer registration = registry(stack).getClassContainer(stack);
        if (registration == null) return false;
        Class<?> typeClass = registration.mClass;
        if (TileEntityBase08Battery.class.isAssignableFrom(typeClass)) return true;
        return stack.hasTagCompound() && stack.getTagCompound()
            .hasKey(CS.NBT_TANK)
            && (TileEntityBase08Barrel.class.isAssignableFrom(typeClass)
                || MultiTileEntityTank.class.isAssignableFrom(typeClass))
            && GTQualityConfig.showTankBar(GuiScreen.isShiftKeyDown());
    }

    private static MultiTileEntityRegistry registry(ItemStack stack) {
        return ((MultiTileEntityItemInternal) stack.getItem()).mBlock.mMultiTileEntityRegistry;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        if (stack.getItem() != CS.ToolsGT.sMetaTool) {
            renderMultiTile(stack);
            return;
        }
        MultiItemTool tool = (MultiItemTool) stack.getItem();
        int passes = tool.getRenderPasses(stack.getItemDamage()) - 2;
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean alphaTest = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        ItemBarRenderer.saveColor(RENDER_COLOR);
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            for (int pass = 0; pass < passes; pass++) {
                IIcon icon = tool.getIcon(stack, pass);
                int color = tool.getColorFromItemStack(stack, pass);
                GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
                ICON_RENDERER.renderIcon(0, 0, icon, 16, 16);
            }
            GL11.glColor4f(1, 1, 1, 1);
            if (!stack.hasTagCompound() || !stack.getTagCompound()
                .getBoolean("gtquality.hideHarvestIconDurability")) {
                renderToolBars(tool, stack, 0, 0);
            }
        } finally {
            ItemBarRenderer.restoreColor(RENDER_COLOR);
            ItemBarRenderer.setEnabled(GL11.GL_LIGHTING, lighting);
            ItemBarRenderer.setEnabled(GL11.GL_ALPHA_TEST, alphaTest);
        }
    }

    private static void renderMultiTile(ItemStack stack) {
        Minecraft mc = Minecraft.getMinecraft();
        // Undo Forge's flat item offset before the vanilla block renderer applies its own.
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(0, 0, 3);
            GL11.glEnable(GL11.GL_LIGHTING);
            ICON_RENDERER.renderItemIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, 0, 0, true);
            MultiTileEntityRegistry registry = registry(stack);
            TileEntity tile = registry.getNewTileEntity(stack);
            if (tile instanceof TileEntityBase08Battery) {
                BatteryBars.draw(stack, registry.getClassContainer(stack), (TileEntityBase08Battery) tile);
            } else if (tile instanceof TileEntityBase08Barrel) {
                renderTankBar(((TileEntityBase08Barrel) tile).mTank);
            } else if (tile instanceof MultiTileEntityTank) {
                renderTankBar(((MultiTileEntityTank) tile).mTank);
            }
        } finally {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glPopMatrix();
        }
    }

    private static void renderTankBar(FluidTankGT tank) {
        int width = ItemBarRenderer.tankWidth(tank.amount(), tank.capacity());
        if (width == 0) return;
        FluidStack fluid = tank.getFluid();
        IIcon icon = fluid.getFluid()
            .getIcon(fluid);
        int tint = fluid.getFluid()
            .getColor(fluid);
        ItemBarRenderer.Edge edge = GTQualityConfig.tankBarBottom ? ItemBarRenderer.Edge.BOTTOM
            : ItemBarRenderer.Edge.RIGHT;
        boolean reverse = edge == ItemBarRenderer.Edge.RIGHT && FL.gas(fluid);
        ItemBarRenderer.drawTextureBar(0, 0, edge, 0, width, icon, tint, reverse);
    }

    private static void renderToolBars(MultiItemTool tool, ItemStack stack, int x, int y) {
        long maxDamage = MultiItemTool.getToolMaxDamage(stack);
        boolean durability = maxDamage > 0;
        if (durability) {
            long remaining = maxDamage - MultiItemTool.getToolDamage(stack);
            int width = ItemBarRenderer.width(remaining, maxDamage);
            drawBar(x, y, 0, width, 0x147c00, 0x73ff59);
        }

        IItemEnergy energy = tool.getEnergyStats(stack);
        if (energy != null) {
            long capacity = energy.getEnergyCapacity(TD.Energy.EU, stack);
            long charge = energy.getEnergyStored(TD.Energy.EU, stack);
            if (capacity > 0 && charge > 0) {
                int width = ItemBarRenderer.width(charge, capacity);
                drawBar(x, y, durability ? 2 : 0, width, 0x0065b2, 0xd9eeff);
            }
        }
    }

    private static void drawBar(int x, int y, int inset, int width, int left, int right) {
        if (width <= 3) {
            left = 0x7a0000;
            right = 0xff1b1b;
        }
        ItemBarRenderer.drawGradientBar(x, y, ItemBarRenderer.Edge.BOTTOM, inset, width, left, right);
    }
}
