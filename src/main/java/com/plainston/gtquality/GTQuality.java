package com.plainston.gtquality;

import net.minecraftforge.common.MinecraftForge;

import com.plainston.gtquality.circuit.CircuitInteraction;
import com.plainston.gtquality.circuit.CircuitPackets;
import com.plainston.gtquality.collision.HopperHitbox;
import com.plainston.gtquality.collision.SmallCoverHitbox;
import com.plainston.gtquality.fluid.CreativeTank;
import com.plainston.gtquality.fluid.CreativeTankPackets;
import com.plainston.gtquality.fluid.GuiFluidInteraction;
import com.plainston.gtquality.i18n.GT6TooltipLocalizer;
import com.plainston.gtquality.integration.ae2.AE2Integration;
import com.plainston.gtquality.integration.angelica.AngelicaFontFix;
import com.plainston.gtquality.integration.modularui.ModularToolPackets;
import com.plainston.gtquality.integration.modularui.ModularUiAvailability;
import com.plainston.gtquality.integration.modularui.ModularUiIntegration;
import com.plainston.gtquality.integration.nei.FilterGhostPackets;
import com.plainston.gtquality.misc.HeatHazmatFireImmunity;
import com.plainston.gtquality.misc.UniversalHazmat;
import com.plainston.gtquality.mold.MoldInteraction;
import com.plainston.gtquality.mold.MoldPackets;
import com.plainston.gtquality.mold.MoldTooltip;
import com.plainston.gtquality.movement.ScaffoldClimb;
import com.plainston.gtquality.render.InventoryBarRenderer;
import com.plainston.gtquality.render.PipeFlowTexture;
import com.plainston.gtquality.tools.DrillInteraction;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import gregapi.data.CS;

@Mod(
    modid = GTQuality.MODID,
    version = Tags.VERSION,
    name = "GTQuality",
    acceptedMinecraftVersions = "[1.7.10]",
    guiFactory = "com.plainston.gtquality.GTQualityGuiFactory",
    dependencies = "required-after:gregtech;after:appliedenergistics2;after:NotEnoughItems@[2.8.164-GTNH,)")
public class GTQuality {

    public static final String MODID = "gtquality";

    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CreativeTank.register();
        GTQualityConfig.load(event.getSuggestedConfigurationFile());
        if (event.getSide()
            .isClient()) PipeFlowTexture.init();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        if (GTQualityConfig.wailaIntegration && !Loader.isModLoaded("wdmla")) {
            FMLInterModComms.sendMessage(
                "Waila",
                "register",
                "com.plainston.gtquality.integration.waila.GT6WailaIntegration.callbackRegister");
        }
        AE2Integration.register();
        if (GTQualityConfig.allowObstructedInteraction) CS.OBSTRUCTION_CHECKS = false;
        NETWORK.registerMessage(MoldPackets.OpenHandler.class, MoldPackets.Open.class, 0, Side.CLIENT);
        NETWORK.registerMessage(MoldPackets.SelectHandler.class, MoldPackets.Select.class, 1, Side.SERVER);
        NETWORK.registerMessage(CreativeTankPackets.Handler.class, CreativeTankPackets.Configure.class, 2, Side.SERVER);
        NETWORK.registerMessage(FilterGhostPackets.Handler.class, FilterGhostPackets.Select.class, 4, Side.SERVER);
        NETWORK.registerMessage(CircuitPackets.Handler.class, CircuitPackets.Select.class, 5, Side.SERVER);
        NETWORK
            .registerMessage(ModularToolPackets.InvokeHandler.class, ModularToolPackets.Invoke.class, 6, Side.SERVER);
        NETWORK
            .registerMessage(ModularToolPackets.ResultHandler.class, ModularToolPackets.Result.class, 7, Side.CLIENT);
        NETWORK.registerMessage(
            ModularToolPackets.RequestSideInfoHandler.class,
            ModularToolPackets.RequestSideInfo.class,
            8,
            Side.SERVER);
        NETWORK.registerMessage(
            ModularToolPackets.SideInfoHandler.class,
            ModularToolPackets.SideInfo.class,
            9,
            Side.CLIENT);
        FMLCommonHandler.instance()
            .bus()
            .register(new ModularToolPackets());
        NETWORK.registerMessage(
            CreativeTankPackets.FluidStateHandler.class,
            CreativeTankPackets.FluidState.class,
            3,
            Side.CLIENT);
        FMLCommonHandler.instance()
            .bus()
            .register(new CreativeTankPackets());
        FMLCommonHandler.instance()
            .bus()
            .register(new MoldPackets());
        MoldInteraction.install();
        DrillInteraction.install();
        MinecraftForge.EVENT_BUS.register(new DrillInteraction());
        FMLCommonHandler.instance()
            .bus()
            .register(new CircuitPackets());
        if (GTQualityConfig.circuitSelectorGui) MinecraftForge.EVENT_BUS.register(new CircuitInteraction());
        FMLCommonHandler.instance()
            .bus()
            .register(new FilterGhostPackets());
        MoldTooltip.register();
        MinecraftForge.EVENT_BUS.register(new MoldTooltip());
        MinecraftForge.EVENT_BUS.register(new ScaffoldClimb());
        if (GTQualityConfig.heatHazmatFireImmunity) MinecraftForge.EVENT_BUS.register(new HeatHazmatFireImmunity());
        if (event.getSide()
            .isClient() && GTQualityConfig.gtmToolBars
            && !Loader.isModLoaded("duradisplay")) InventoryBarRenderer.install();
        if (event.getSide()
            .isClient() && GTQualityConfig.fixGt6HardcodedStrings) {
            MinecraftForge.EVENT_BUS.register(new GT6TooltipLocalizer());
        }
        if (event.getSide()
            .isClient() && GTQualityConfig.modularMachineUi
            && ModularUiAvailability.isAvailable()) {
            ModularUiIntegration.register();
        }
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (GTQualityConfig.universalHazmatEnhancement) UniversalHazmat.install();
        HopperHitbox.install();
        SmallCoverHitbox.install();
        GuiFluidInteraction.install();
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient() && GTQualityConfig.fixAngelicaUnicodeFont
            && Loader.isModLoaded("angelica")) {
            AngelicaFontFix.apply();
        }
    }
}
