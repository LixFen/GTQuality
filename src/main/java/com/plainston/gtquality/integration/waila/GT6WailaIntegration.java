package com.plainston.gtquality.integration.waila;

import com.plainston.gtquality.GTQualityConfig;
import com.plainston.gtquality.integration.wdmla.EnergyAverages;

import cpw.mods.fml.common.FMLCommonHandler;
import mcp.mobius.waila.api.IWailaRegistrar;

/** Waila IMC callback. All Waila classes are referenced only from this optional entry point. */
public final class GT6WailaIntegration {

    private GT6WailaIntegration() {}

    public static void callbackRegister(IWailaRegistrar registrar) {
        if (!GTQualityConfig.wailaIntegration) return;

        GT6WailaProvider provider = GT6WailaProvider.INSTANCE;
        registrar.registerBodyProvider(provider, net.minecraft.block.Block.class);
        registrar.registerNBTProvider(provider, net.minecraft.block.Block.class);
        EnergyAverages.enable();

        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) {
            registrar.registerTooltipRenderer(GT6WailaItemRenderer.NAME, new GT6WailaItemRenderer());
            registrar.registerTooltipRenderer(GT6WailaFluidRenderer.NAME, new GT6WailaFluidRenderer());
            registrar.registerTooltipRenderer(GT6WailaTextRenderer.NAME, new GT6WailaTextRenderer());
        }
    }
}
