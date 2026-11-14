package com.plainston.gtquality.integration.wdmla;

import net.minecraft.tileentity.TileEntity;

import gregapi.code.TagData;
import gregapi.tileentity.multiblocks.MultiTileEntityMultiBlockPart;
import gregapi.tileentity.multiblocks.TileEntityBase11MultiBlockConverter;
import gregtech.tileentity.multiblocks.MultiTileEntityFusionReactor;
import gregtech.tileentity.multiblocks.MultiTileEntityLargeHeatExchanger;
import gregtech.tileentity.multiblocks.MultiTileEntityLightningRod;

/** Sampling helpers shared by GT6 hooks, without loading any optional WDMla classes. */
public final class EnergyAverages {

    private EnergyAverages() {}

    public static TagData type(TileEntity tile) {
        if (tile instanceof TileEntityBase11MultiBlockConverter) {
            TileEntityBase11MultiBlockConverter converter = (TileEntityBase11MultiBlockConverter) tile;
            return converter.mEnergyOUT == null ? null : converter.mEnergyOUT.mType;
        }
        if (tile instanceof MultiTileEntityFusionReactor)
            return ((MultiTileEntityFusionReactor) tile).mEnergyTypeEmitted;
        if (tile instanceof MultiTileEntityLargeHeatExchanger)
            return ((MultiTileEntityLargeHeatExchanger) tile).mEnergyTypeEmitted;
        if (tile instanceof MultiTileEntityLightningRod) return ((MultiTileEntityLightningRod) tile).mEnergyTypeEmitted;
        return null;
    }

    public static void record(TileEntity tile, double generated, double output) {
        if (!(tile instanceof EnergyWindow.Access) || tile.getWorldObj() == null || tile.getWorldObj().isRemote) return;
        ((EnergyWindow.Access) tile).gtquality$getEnergyWindow()
            .record(
                tile.getWorldObj()
                    .getTotalWorldTime(),
                generated,
                output);
    }

    public static void emitted(Object emitter, TagData type, long size, long packets) {
        if (packets <= 0) return;
        if (emitter instanceof MultiTileEntityMultiBlockPart) {
            emitter = ((MultiTileEntityMultiBlockPart) emitter).getTarget(false);
        }
        if (emitter instanceof TileEntity && type((TileEntity) emitter) == type) {
            record((TileEntity) emitter, 0, EnergyWindow.energy(size, packets));
        }
    }
}
