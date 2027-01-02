package com.plainston.gtquality;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public final class GTQualityConfig {

    public static boolean gtmToolBars;
    private static volatile boolean tankBars;
    public static volatile boolean tankBarBottom;
    private static volatile boolean tankBarShiftOnly;
    public static volatile boolean alwaysShowContainedMaterials;
    public static boolean modularMachineUi;
    public static boolean sensorWireConnections;
    public static boolean allowObstructedInteraction;
    public static volatile boolean guiFluidInteraction;
    public static boolean oneWayFluidPipes;
    public static volatile boolean allowSapBagHopperExtraction;
    public static volatile boolean heatHazmatFireImmunity;
    public static boolean circuitSelectorGui;
    public static boolean universalHazmatEnhancement;
    public static boolean wdmlaIntegration;
    public static boolean wailaIntegration;
    public static boolean neiWorldgenDisplay;
    public static boolean neiMultiblockPreview;
    public static boolean neiItemGroups;
    public static boolean neiMachineRecipeLayout;
    public static boolean neiFluidVariants;
    public static boolean neiOreDictVariants;
    public static boolean fixAngelicaUnicodeFont;
    public static volatile boolean fixGt6HardcodedStrings;
    public static volatile float scaffoldClimbUpSpeed;
    public static volatile float scaffoldClimbDownSpeed;

    private static float defaultClimbUpSpeed;
    public static Configuration config;

    private GTQualityConfig() {}

    static void load(File file, float defaultClimbUpSpeed) {
        GTQualityConfig.defaultClimbUpSpeed = defaultClimbUpSpeed;
        config = new Configuration(file);
        config.load();
        gtmToolBars = restartBoolean(
            "gtmToolBars",
            "client",
            true,
            "Show GTM-style tool bars, fluid-colored battery bars and fluid-textured tank bars in GUIs.");
        modularMachineUi = restartBoolean(
            "modularMachineUi",
            "client",
            true,
            "Replace GT6 container GUIs with ModularUI2 interfaces when ModularUI2 is installed. Requires a game restart.");
        sensorWireConnections = restartBoolean(
            "sensorWireConnections",
            "client",
            false,
            "Draw bent redstone wire connections to the sides of GT6 sensors. Requires a game restart.");
        allowObstructedInteraction = restartBoolean(
            "allowObstructedInteraction",
            "general",
            true,
            "Disable GT6 obstruction checks, allowing interaction with machine faces blocked by adjacent blocks.");
        oneWayFluidPipes = restartBoolean(
            "oneWayFluidPipes",
            "general",
            true,
            "Allow sneak-wrenching a GT6 fluid pipe side to toggle output-only flow. Existing settings are preserved "
                + "while disabled. Requires a game restart.");
        circuitSelectorGui = restartBoolean(
            "circuitSelectorGui",
            "general",
            true,
            "Allow sneak-right-clicking held selector circuits to choose their number in a GUI. Requires a game restart.");
        universalHazmatEnhancement = restartBoolean(
            "universalHazmatEnhancement",
            "general",
            true,
            "Grant 20 armor points for a full universal hazmat set and quadruple its durability. "
                + "Preserves existing item damage. Disabling restores original durability; heavily worn items may break. "
                + "Requires a game restart. Use the same setting on client and server.");
        wdmlaIntegration = restartBoolean(
            "wdmlaIntegration",
            "client",
            true,
            "Enable GTQuality's WDMla HUD, storage, and harvest integrations. Requires a game restart.");
        wailaIntegration = restartBoolean(
            "wailaIntegration",
            "client",
            true,
            "Enable GTQuality's Waila HUD, storage, and harvest integrations. Requires a game restart.");
        neiWorldgenDisplay = restartBoolean(
            "neiWorldgenDisplay",
            "client",
            true,
            "Show GT6 resource generation pages in NEI. Requires a game restart.");
        neiMultiblockPreview = restartBoolean(
            "neiMultiblockPreview",
            "client",
            true,
            "Show GT6 multiblock structures in NEI when BlockRenderer6343 is installed. Requires a game restart.");
        neiItemGroups = restartBoolean(
            "neiItemGroups",
            "client",
            true,
            "Group GT6 machines, building blocks, components, food, books and fluid displays in NEI. "
                + "Requires a game restart.");
        neiMachineRecipeLayout = restartBoolean(
            "neiMachineRecipeLayout",
            "client",
            true,
            "Show GT6 machine recipes with independent JEI-style slot layouts in GTNH NEI. Requires a game restart.");
        neiFluidVariants = restartBoolean(
            "neiFluidVariants",
            "client",
            true,
            "Combine displayed machine recipes differing only in one fluid input of the same amount. "
                + "Requires neiMachineRecipeLayout and a game restart.");
        neiOreDictVariants = restartBoolean(
            "neiOreDictVariants",
            "client",
            true,
            "Combine displayed machine recipes using equivalent GT6 Any-material inputs with identical results and costs. "
                + "Requires neiMachineRecipeLayout and a game restart.");
        fixAngelicaUnicodeFont = restartBoolean(
            "fixAngelicaUnicodeFont",
            "client",
            false,
            "Render the vanilla non-Unicode font correctly when Angelica's font renderer is enabled.");
        applyLiveSettings();
        if (config.hasChanged()) config.save();
    }

    private static boolean restartBoolean(String name, String category, boolean defaultValue, String comment) {
        boolean value = config.getBoolean(name, category, defaultValue, comment);
        config.getCategory(category)
            .get(name)
            .setRequiresMcRestart(true);
        return value;
    }

    static void saveChanges() {
        applyLiveSettings();
        config.save();
    }

    public static boolean showTankBar(boolean shiftDown) {
        return tankBars && (!tankBarShiftOnly || shiftDown);
    }

    private static void applyLiveSettings() {
        tankBars = config.getBoolean(
            "tankBars",
            "client",
            true,
            "Show capacity bars on non-empty GT6 tanks. Requires gtmToolBars.",
            "gtquality.config.tankBars");
        tankBarBottom = "BOTTOM".equalsIgnoreCase(
            config.getString(
                "tankBarPosition",
                "client",
                "RIGHT",
                "Tank bar position: RIGHT (vertical) or BOTTOM (horizontal).",
                new String[] { "RIGHT", "BOTTOM" },
                "gtquality.config.tankBarPosition"));
        tankBarShiftOnly = "SHIFT".equalsIgnoreCase(
            config.getString(
                "tankBarDisplay",
                "client",
                "ALWAYS",
                "Show tank bars ALWAYS or only while holding SHIFT.",
                new String[] { "ALWAYS", "SHIFT" },
                "gtquality.config.tankBarDisplay"));
        alwaysShowContainedMaterials = config.getBoolean(
            "alwaysShowContainedMaterials",
            "client",
            false,
            "Show GT6 contained materials in item tooltips even when advanced tooltips (F3+H) are disabled.");
        guiFluidInteraction = config.getBoolean(
            "guiFluidInteraction",
            "general",
            true,
            "Allow fluid containers on the cursor to fill and drain GT6 machine tanks through their GUI slots.");
        allowSapBagHopperExtraction = config.getBoolean(
            "allowSapBagHopperExtraction",
            "general",
            true,
            "Allow hoppers and other sided inventory automation to extract resin items from GT6 Resin/Sap Bags.");
        heatHazmatFireImmunity = config.getBoolean(
            "heatHazmatFireImmunity",
            "general",
            true,
            "Grant fire damage immunity while wearing a full heat-protective hazmat set recognized by GT6.");
        fixGt6HardcodedStrings = config.getBoolean(
            "fixGt6HardcodedStrings",
            "client",
            true,
            "Localize GT6's hard-coded English tooltips and UI strings through GTQuality's language files.");
        scaffoldClimbUpSpeed = config.getFloat(
            "scaffoldClimbUpSpeed",
            "general",
            defaultClimbUpSpeed,
            0.0F,
            2.0F,
            "Extra upward movement on GT6 scaffolds at maximum upward pitch, in blocks per tick. "
                + "Defaults to 0 when GaiaTweaks is installed. Set to 0 to disable.");
        scaffoldClimbDownSpeed = config.getFloat(
            "scaffoldClimbDownSpeed",
            "general",
            0.15F,
            0.0F,
            2.0F,
            "Extra downward movement on GT6 scaffolds at maximum downward pitch, in blocks per tick. Set to 0 to disable.");
    }
}
