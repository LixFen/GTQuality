package com.plainston.gtquality.integration.modularui;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import gregapi.data.CS;
import gregapi.data.IL;
import gregapi.data.MT;
import gregapi.item.multiitem.MultiItemTool;
import gregtech.items.tools.electric.GT_Tool_Wrench_LV;
import gregtech.items.tools.pocket.GT_Tool_Pocket_Chisel;
import gregtech.items.tools.pocket.GT_Tool_Pocket_Cutter;
import gregtech.items.tools.pocket.GT_Tool_Pocket_File;
import gregtech.items.tools.pocket.GT_Tool_Pocket_Knife;
import gregtech.items.tools.pocket.GT_Tool_Pocket_Multitool;
import gregtech.items.tools.pocket.GT_Tool_Pocket_Saw;
import gregtech.items.tools.pocket.GT_Tool_Pocket_Scissors;
import gregtech.items.tools.pocket.GT_Tool_Pocket_Screwdriver;

/** Shared GT6 tool matching, usability and default icon helpers. */
final class GtToolSupport {

    private static final Map<String, ItemStack> DEFAULT_ICONS = new HashMap<>();

    private GtToolSupport() {}

    static boolean isUsable(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) return false;
        if (stack.getItem() instanceof MultiItemTool tool) return tool.isItemStackUsable(stack);
        return true;
    }

    static ItemStack findUsable(EntityPlayer player, String toolType) {
        if (player == null || player.inventory == null || toolType == null || toolType.isEmpty()) return null;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && matchesToolType(toolType, stack) && isUsable(stack)) return stack;
        }
        return null;
    }

    private static boolean matchesToolType(String toolType, ItemStack stack) {
        if (CS.TOOL_thermometer.equals(toolType)) return IL.Thermometer_Quicksilver.equal(stack);
        if (CS.ToolsGT.contains(toolType, stack)) return true;
        if (!(stack.getItem() instanceof MultiItemTool tool)) return false;
        Object stats = tool.getToolStats(stack);
        if ((CS.TOOL_wrench.equals(toolType) || CS.TOOL_monkeywrench.equals(toolType))
            && (CS.ToolsGT.contains(CS.TOOL_wrench, stack) || CS.ToolsGT.contains(CS.TOOL_monkeywrench, stack))
            && stats instanceof GT_Tool_Wrench_LV) {
            return true;
        }
        if (isPocketVariantToolType(toolType) && isPocketMultitool(stats)) return true;
        return false;
    }

    private static boolean isPocketVariantToolType(String toolType) {
        return CS.TOOL_knife.equals(toolType) || CS.TOOL_saw.equals(toolType)
            || CS.TOOL_file.equals(toolType)
            || CS.TOOL_screwdriver.equals(toolType)
            || CS.TOOL_cutter.equals(toolType)
            || CS.TOOL_scissors.equals(toolType)
            || CS.TOOL_chisel.equals(toolType);
    }

    private static boolean isPocketMultitool(Object stats) {
        return stats instanceof GT_Tool_Pocket_Multitool || stats instanceof GT_Tool_Pocket_Knife
            || stats instanceof GT_Tool_Pocket_Saw
            || stats instanceof GT_Tool_Pocket_File
            || stats instanceof GT_Tool_Pocket_Screwdriver
            || stats instanceof GT_Tool_Pocket_Cutter
            || stats instanceof GT_Tool_Pocket_Scissors
            || stats instanceof GT_Tool_Pocket_Chisel;
    }

    static ItemStack defaultIcon(String toolType) {
        if (toolType == null) return null;
        ItemStack cached = DEFAULT_ICONS.get(toolType);
        if (cached != null) return cached;
        if (CS.TOOL_thermometer.equals(toolType)) {
            ItemStack stack = IL.Thermometer_Quicksilver.get(1);
            if (stack != null) {
                stack.stackSize = 1;
                DEFAULT_ICONS.put(toolType, stack);
            }
            return stack;
        }
        short toolId = toolId(toolType);
        if (toolId < 0 || CS.ToolsGT.sMetaTool == null) return null;
        ItemStack stack = CS.ToolsGT.sMetaTool.getToolWithStats(toolId, MT.Steel, MT.Steel);
        if (stack != null) {
            stack.stackSize = 1;
            DEFAULT_ICONS.put(toolType, stack);
        }
        return stack;
    }

    private static short toolId(String toolType) {
        switch (toolType) {
            case CS.TOOL_wrench:
                return CS.ToolsGT.WRENCH;
            case CS.TOOL_screwdriver:
                return CS.ToolsGT.SCREWDRIVER;
            case CS.TOOL_monkeywrench:
                return CS.ToolsGT.MONKEY_WRENCH;
            case CS.TOOL_softhammer:
                return CS.ToolsGT.SOFTHAMMER;
            case CS.TOOL_magnifyingglass:
                return CS.ToolsGT.MAGNIFYING_GLASS;
            case CS.TOOL_igniter:
                return CS.ToolsGT.FLINT_AND_TINDER;
            case CS.TOOL_plunger:
                return CS.ToolsGT.PLUNGER;
            case CS.TOOL_scoop:
                return CS.ToolsGT.SCOOP;
            case CS.TOOL_crowbar:
                return CS.ToolsGT.CROWBAR;
            case CS.TOOL_cutter:
                return CS.ToolsGT.WIRECUTTER;
            case CS.TOOL_chisel:
                return CS.ToolsGT.CHISEL;
            case CS.TOOL_hammer:
                return CS.ToolsGT.HARDHAMMER;
            case CS.TOOL_builderwand:
                return CS.ToolsGT.BUILDERWAND;
            default:
                return -1;
        }
    }
}
