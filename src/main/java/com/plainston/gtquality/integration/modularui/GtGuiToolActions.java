package com.plainston.gtquality.integration.modularui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;

import gregapi.data.CS;
import gregapi.data.LH;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;
import gregapi.tileentity.tools.MultiTileEntityAdvancedCraftingTable;
import gregtech.tileentity.extenders.MultiTileEntityFilter;
import gregtech.tileentity.extenders.MultiTileEntityFilterPrefix;
import gregtech.tileentity.inventories.MultiTileEntityDrawerQuad;
import gregtech.tileentity.inventories.MultiTileEntityHopper;
import gregtech.tileentity.inventories.MultiTileEntityQueueHopper;
import gregtech.tileentity.tools.MultiTileEntityBumbliary;
import gregtech.tileentity.tools.MultiTileEntityBumbliaryAdvanced;

/** Client/server shared list of tool actions advertised by a GT6 GUI tile entity. */
final class GtGuiToolActions {

    private GtGuiToolActions() {}

    static List<GtToolAction> build(TileEntity tile) {
        if (tile instanceof MultiTileEntityBasicMachine machine) return buildBasicMachine(machine);
        List<GtToolAction> actions = new ArrayList<>();
        if (tile instanceof MultiTileEntityHopper) {
            add(actions, "screwdriver", CS.TOOL_screwdriver, LH.get(LH.TOOL_TO_TOGGLE_SCREWDRIVER), false);
            add(actions, "monkeywrench", CS.TOOL_monkeywrench, LH.get(LH.TOOL_TO_TOGGLE_MONKEY_WRENCH), false);
            add(actions, "soft_hammer", CS.TOOL_softhammer, LH.get(LH.TOOL_TO_RESET_SOFT_HAMMER), false);
            add(actions, "magnifier", CS.TOOL_magnifyingglass, LH.get(LH.TOOL_TO_DETAIL_MAGNIFYINGGLASS), false);
        } else if (tile instanceof MultiTileEntityQueueHopper) {
            add(actions, "screwdriver", CS.TOOL_screwdriver, LH.get(LH.TOOL_TO_TOGGLE_SCREWDRIVER), false);
            add(actions, "soft_hammer", CS.TOOL_softhammer, LH.get(LH.TOOL_TO_RESET_SOFT_HAMMER), false);
            add(actions, "magnifier", CS.TOOL_magnifyingglass, LH.get(LH.TOOL_TO_DETAIL_MAGNIFYINGGLASS), false);
        } else if (tile instanceof MultiTileEntityAdvancedCraftingTable) {
            add(actions, "crafting_inputs", CS.TOOL_monkeywrench, LH.get(LH.TOOL_TO_TOGGLE_INPUTS_MONKEY_WRENCH), true);
            add(actions, "crafting_filter", CS.TOOL_screwdriver, LH.get(LH.TOOL_TO_TOGGLE_SCREWDRIVER), true);
        } else if (tile instanceof MultiTileEntityFilter || tile instanceof MultiTileEntityFilterPrefix) {
            add(actions, "screwdriver", CS.TOOL_screwdriver, LH.get(LH.TOOL_TO_TOGGLE_SCREWDRIVER), false);
            add(actions, "soft_hammer", CS.TOOL_softhammer, LH.get(LH.TOOL_TO_RESET_SOFT_HAMMER), false);
            add(actions, "magnifier", CS.TOOL_magnifyingglass, LH.get(LH.TOOL_TO_DETAIL_MAGNIFYINGGLASS), false);
        } else if (tile instanceof MultiTileEntityDrawerQuad) {
            add(actions, "drawer_inputs", CS.TOOL_monkeywrench, LH.get(LH.TOOL_TO_TOGGLE_INPUTS_MONKEY_WRENCH), false);
        } else if (tile instanceof MultiTileEntityBumbliary || tile instanceof MultiTileEntityBumbliaryAdvanced) {
            add(actions, "thermometer", CS.TOOL_thermometer, LH.get(LH.TOOL_TO_MEASURE_THERMOMETER), false);
            add(actions, "bumbliary_scoop", CS.TOOL_scoop, LH.get(LH.TOOL_TO_ACCESS_SCOOP), true);
        }
        return actions;
    }

    private static List<GtToolAction> buildBasicMachine(MultiTileEntityBasicMachine machine) {
        List<GtToolAction> actions = new ArrayList<>();
        String facingTool = machine.getFacingTool();
        if (facingTool != null && !facingTool.isEmpty()) {
            String name = toolName(facingTool);
            actions.add(
                new GtToolAction(
                    "facing",
                    facingTool,
                    name,
                    LH.get(LH.TOOL_TO_SET_FACING_PRE) + name + LH.get(LH.TOOL_TO_SET_FACING_POST),
                    true));
        }
        add(actions, "screwdriver", CS.TOOL_screwdriver, LH.get(LH.TOOL_TO_TOGGLE_SCREWDRIVER), false);
        if (hasAutomation(machine)) add(
            actions,
            "automation",
            CS.TOOL_monkeywrench,
            StatCollector.translateToLocal("gtquality.tool.automation"),
            true);
        add(actions, "soft_hammer", CS.TOOL_softhammer, LH.get(LH.TOOL_TO_RESET_SOFT_HAMMER), false);
        if (hasFluidTanks(machine))
            add(actions, "plunger", CS.TOOL_plunger, StatCollector.translateToLocal("gtquality.tool.plunger"), false);
        add(actions, "magnifier", CS.TOOL_magnifyingglass, LH.get(LH.TOOL_TO_DETAIL_MAGNIFYINGGLASS), false);
        return actions;
    }

    private static void add(List<GtToolAction> actions, String id, String toolType, String description,
        boolean requiresSide) {
        if (actions.size() >= 8) return;
        actions.add(new GtToolAction(id, toolType, toolName(toolType), description, requiresSide));
    }

    private static String toolName(String toolType) {
        return LH.get(CS.TOOL_LOCALISER_PREFIX + toolType, toolType);
    }

    private static boolean hasAutomation(MultiTileEntityBasicMachine machine) {
        for (int flags : GtSideRoles.compute(machine)) {
            if (GtSideRoles.hasAutomation(flags)) return true;
        }
        return false;
    }

    private static boolean hasFluidTanks(MultiTileEntityBasicMachine machine) {
        return machine.mTanksInput != null && machine.mTanksInput.length > 0
            || machine.mTanksOutput != null && machine.mTanksOutput.length > 0;
    }

    static boolean allows(TileEntity tile, String toolType, byte side) {
        if (tile == null || toolType == null) return false;
        for (GtToolAction action : build(tile)) {
            if (!action.toolType()
                .equals(toolType)) continue;
            if (!action.requiresSide()) return side == CS.SIDE_ANY;
            if (side < CS.SIDE_DOWN || side > CS.SIDE_EAST) return false;
            if ("automation".equals(action.id()) && tile instanceof MultiTileEntityBasicMachine machine) {
                return GtSideRoles.hasAutomation(GtSideRoles.compute(machine)[side]);
            }
            return true;
        }
        return false;
    }
}
