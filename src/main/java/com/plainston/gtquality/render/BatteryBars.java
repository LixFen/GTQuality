package com.plainston.gtquality.render;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.item.ItemStack;

import gregapi.block.multitileentity.MultiTileEntityClassContainer;
import gregapi.data.FL;
import gregapi.data.IL;
import gregapi.tileentity.energy.TileEntityBase08Battery;
import gregapi.util.ST;

public final class BatteryBars {

    private static final IL[] BATTERIES = { IL.Battery_Lead_Acid_ULV, IL.Battery_Alkaline_ULV, IL.Battery_NiCd_ULV,
        IL.Battery_LiCoO2_ULV, IL.Battery_LiMn_ULV };
    private static final IL[] CELLS = { IL.Battery_Lead_Acid_Cell_Filled, IL.Battery_Alkaline_Cell_Filled,
        IL.Battery_NiCd_Cell_Filled, IL.Battery_LiCoO2_Cell_Filled, IL.Battery_LiMn_Cell_Filled };

    private static final Map<MultiTileEntityClassContainer, Integer> FLUID_COLORS = new IdentityHashMap<>();

    private BatteryBars() {}

    static void draw(ItemStack stack, MultiTileEntityClassContainer registration, TileEntityBase08Battery battery) {
        if (battery.mCapacity <= 0) return;
        Integer fluidColor = FLUID_COLORS.computeIfAbsent(registration, key -> fluidColor(stack));
        int color = fluidColor != null ? fluidColor : battery.getPaint();
        // Batteries have no durability bar: their only bar belongs on the bottom row.
        ItemBarRenderer.drawGradientBar(
            0,
            0,
            ItemBarRenderer.Edge.BOTTOM,
            0,
            ItemBarRenderer.width(battery.mEnergy, battery.mCapacity),
            shade(color, false),
            shade(color, true));
    }

    private static Integer fluidColor(ItemStack stack) {
        for (int i = 0; i < BATTERIES.length; i++) {
            ItemStack base = BATTERIES[i].get(1);
            if (base == null || stack.getItem() != base.getItem()) continue;
            int tier = ST.meta_(stack) - ST.meta_(base);
            // Each chemical battery series registers its five tiers consecutively.
            if (tier < 0 || tier > 4) continue;
            net.minecraftforge.fluids.FluidStack fluid = FL.getFluid(CELLS[i].get(1), false);
            if (fluid == null) return null;
            return fluid.getFluid()
                .getColor(fluid);
        }
        return null;
    }

    public static int shade(int color, boolean light) {
        int result = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int channel = color >> shift & 255;
            result |= (light ? channel + (255 - channel) / 3 : channel / 2) << shift;
        }
        return result;
    }
}
