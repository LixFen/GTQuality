package com.plainston.gtquality.integration.modularui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.StatCollector;

import gregapi.data.CS;
import gregapi.data.TD;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;

/** Server-computed capability flags for each machine side and their client-side descriptions. */
final class GtSideRoles {

    static final int ITEM_IN = 1;
    static final int ITEM_OUT = 1 << 1;
    static final int ITEM_AUTO_IN = 1 << 2;
    static final int ITEM_AUTO_IN_DISABLED = 1 << 3;
    static final int ITEM_AUTO_OUT = 1 << 4;
    static final int ITEM_AUTO_OUT_DISABLED = 1 << 5;
    static final int FLUID_IN = 1 << 6;
    static final int FLUID_OUT = 1 << 7;
    static final int FLUID_AUTO_IN = 1 << 8;
    static final int FLUID_AUTO_IN_DISABLED = 1 << 9;
    static final int FLUID_AUTO_OUT = 1 << 10;
    static final int FLUID_AUTO_OUT_DISABLED = 1 << 11;
    static final int ENERGY_IN = 1 << 12;
    static final int FACING = 1 << 13;

    static final int REL_DOWN = 0;
    static final int REL_UP = 1;
    static final int REL_LEFT = 2;
    static final int REL_FRONT = 3;
    static final int REL_RIGHT = 4;
    static final int REL_BACK = 5;

    private GtSideRoles() {}

    static int worldSide(byte facing, int relative) {
        if (facing < CS.SIDE_DOWN || facing > CS.SIDE_EAST) return -1;
        if (relative < REL_DOWN || relative > REL_BACK) return -1;
        return CS.FACING_TO_SIDE[facing][relative];
    }

    static int[] compute(MultiTileEntityBasicMachine machine) {
        int[] roles = new int[6];
        if (machine == null || machine.mFacing < CS.SIDE_DOWN || machine.mFacing > CS.SIDE_EAST) return roles;
        byte facing = machine.mFacing;
        gregapi.recipes.Recipe.RecipeMap recipes = machine.mRecipes;
        for (int side = 0; side < 6; side++) {
            int flags = side == facing ? FACING : 0;
            int rel = CS.FACING_ROTATIONS[facing][side];
            if (recipes != null) {
                if (recipes.mInputItemsCount > 0 && connected(rel, machine.mItemInputs)) flags |= ITEM_IN;
                if (recipes.mOutputItemsCount > 0 && connected(rel, machine.mItemOutputs)) flags |= ITEM_OUT;
                if (recipes.mInputFluidCount > 0 && connected(rel, machine.mFluidInputs)) flags |= FLUID_IN;
                if (recipes.mOutputFluidCount > 0 && connected(rel, machine.mFluidOutputs)) flags |= FLUID_OUT;
            }
            if (autoSide(facing, machine.mItemAutoInput) == side) {
                flags |= ITEM_AUTO_IN;
                if (machine.mDisabledItemInput) flags |= ITEM_AUTO_IN_DISABLED;
            }
            if (autoSide(facing, machine.mItemAutoOutput) == side) {
                flags |= ITEM_AUTO_OUT;
                if (machine.mDisabledItemOutput) flags |= ITEM_AUTO_OUT_DISABLED;
            }
            if (autoSide(facing, machine.mFluidAutoInput) == side) {
                flags |= FLUID_AUTO_IN;
                if (machine.mDisabledFluidInput) flags |= FLUID_AUTO_IN_DISABLED;
            }
            if (autoSide(facing, machine.mFluidAutoOutput) == side) {
                flags |= FLUID_AUTO_OUT;
                if (machine.mDisabledFluidOutput) flags |= FLUID_AUTO_OUT_DISABLED;
            }
            if (machine.mEnergyTypeAccepted != null && machine.mEnergyTypeAccepted != TD.Energy.TU
                && connected(rel, machine.mEnergyInputs)) {
                flags |= ENERGY_IN;
            }
            roles[side] = flags;
        }
        return roles;
    }

    static boolean hasAutomation(int flags) {
        return (flags & (ITEM_AUTO_IN | ITEM_AUTO_OUT | FLUID_AUTO_IN | FLUID_AUTO_OUT)) != 0;
    }

    static int validSidesMask(MultiTileEntityBasicMachine machine) {
        if (machine == null) return 0;
        boolean[] valid = machine.getValidSides();
        if (valid == null) return 0;
        int mask = 0;
        for (int side = 0; side < 6 && side < valid.length; side++) {
            if (valid[side]) mask |= 1 << side;
        }
        return mask;
    }

    static List<String> describe(int flags) {
        List<String> lines = new ArrayList<>();
        List<String> accepts = new ArrayList<>();
        if ((flags & FLUID_IN) != 0) accepts.add(translate("gtquality.tool.side.fluid"));
        if ((flags & ITEM_IN) != 0) accepts.add(translate("gtquality.tool.side.item"));
        if ((flags & ENERGY_IN) != 0) accepts.add(translate("gtquality.tool.side.energy"));
        if (!accepts.isEmpty()) {
            lines.add(StatCollector.translateToLocalFormatted("gtquality.tool.side.accepts", join(accepts)));
        }
        List<String> outputs = new ArrayList<>();
        if ((flags & FLUID_OUT) != 0) outputs.add(translate("gtquality.tool.side.fluid"));
        if ((flags & ITEM_OUT) != 0) outputs.add(translate("gtquality.tool.side.item"));
        if (!outputs.isEmpty()) {
            lines.add(StatCollector.translateToLocalFormatted("gtquality.tool.side.outputs", join(outputs)));
        }
        addAuto(lines, flags, ITEM_AUTO_IN, ITEM_AUTO_IN_DISABLED, "gtquality.tool.side.auto_item_in");
        addAuto(lines, flags, FLUID_AUTO_IN, FLUID_AUTO_IN_DISABLED, "gtquality.tool.side.auto_fluid_in");
        addAuto(lines, flags, ITEM_AUTO_OUT, ITEM_AUTO_OUT_DISABLED, "gtquality.tool.side.auto_item_out");
        addAuto(lines, flags, FLUID_AUTO_OUT, FLUID_AUTO_OUT_DISABLED, "gtquality.tool.side.auto_fluid_out");
        if ((flags & FACING) != 0) lines.add(translate("gtquality.tool.side.facing"));
        if (lines.isEmpty()) lines.add(translate("gtquality.tool.side.empty"));
        return lines;
    }

    private static void addAuto(List<String> lines, int flags, int flag, int disabledFlag, String key) {
        if ((flags & flag) == 0) return;
        lines.add(translate((flags & disabledFlag) != 0 ? key + "_disabled" : key));
    }

    private static String translate(String key) {
        return StatCollector.translateToLocal(key);
    }

    private static String join(List<String> parts) {
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (builder.length() > 0) builder.append('|');
            builder.append(part);
        }
        return builder.toString();
    }

    private static boolean connected(int rel, byte mask) {
        int index = mask & 0xFF;
        return rel >= 0 && rel < CS.FACE_CONNECTED.length
            && index < CS.FACE_CONNECTED[rel].length
            && CS.FACE_CONNECTED[rel][index];
    }

    private static int autoSide(byte facing, byte relative) {
        return worldSide(facing, relative);
    }
}
