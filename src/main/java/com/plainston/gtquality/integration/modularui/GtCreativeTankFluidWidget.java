package com.plainston.gtquality.integration.modularui;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.IThemeApi;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.integration.recipeviewer.RecipeViewerGhostIngredientSlot;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.Widget;
import com.plainston.gtquality.GTQuality;
import com.plainston.gtquality.fluid.CreativeTankContainer;
import com.plainston.gtquality.fluid.CreativeTankPackets;
import com.plainston.gtquality.fluid.CreativeTankScreen;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fluid selector for the creative tank's ModularUI screen. */
@SideOnly(Side.CLIENT)
final class GtCreativeTankFluidWidget extends Widget<GtCreativeTankFluidWidget>
    implements Interactable, RecipeViewerGhostIngredientSlot<ItemStack> {

    private final CreativeTankContainer container;
    private FluidStack lastFluid;

    GtCreativeTankFluidWidget(CreativeTankContainer container) {
        this.container = container;
        background(Gt5uTextures.SLOT_FLUID);
        disableHoverBackground();
        disableHoverOverlay();
        tooltipBuilder(tooltip -> {
            tooltip.addLine(IKey.dynamic(() -> {
                FluidStack fluid = container.fluid;
                return fluid == null ? text("empty") : fluid.getLocalizedName();
            }));
            tooltip.add(IKey.str(text("fluid_tip")));
        });
    }

    private static String text(String key) {
        return StatCollector.translateToLocal("gtquality.creative_tank." + key);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (lastFluid == null ? container.fluid != null
            : container.fluid == null || !lastFluid.isFluidEqual(container.fluid)) {
            lastFluid = container.fluid == null ? null : container.fluid.copy();
            markTooltipDirty();
        }
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        FluidStack fluid = container.fluid;
        if (fluid != null) {
            GuiDraw.drawFluidTexture(fluid, 1, 1, 16, 16, context.getCurrentDrawingZ());
        }
        if (context.getTopHovered() == this) {
            int color = getPanel().getTheme()
                .getWidgetTheme(IThemeApi.FLUID_SLOT)
                .getTheme()
                .getSlotHoverColor();
            GuiDraw.drawRect(1, 1, 16, 16, color);
        }
    }

    private void send(int action, int value, FluidStack fluid) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        GTQuality.NETWORK.sendToServer(new CreativeTankPackets.Configure(container.windowId, action, value, fluid));
    }

    private boolean selectFluid(ItemStack stack) {
        FluidStack fluid = CreativeTankScreen.fluidFromStack(stack);
        if (fluid == null) return false;
        send(0, 0, fluid);
        return true;
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        if (mouseButton != 0 && mouseButton != 1) return Result.IGNORE;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        ItemStack held = player == null ? null : player.inventory.getItemStack();
        if (mouseButton == 1 && held == null) {
            send(3, 0, null);
        } else {
            selectFluid(held);
        }
        return Result.SUCCESS;
    }

    @Override
    public boolean handleDragAndDrop(@NotNull ItemStack draggedStack, int button) {
        return selectFluid(draggedStack);
    }

}
