package com.plainston.gtquality.mixin.generators;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.plainston.gtquality.integration.wdmla.EnergyAverages;
import com.plainston.gtquality.integration.wdmla.EnergyWindow;

import gregapi.code.TagData;
import gregapi.tileentity.behavior.TE_Behavior_Energy_Converter;
import gregapi.tileentity.energy.ITileEntityEnergy;
import gregapi.tileentity.multiblocks.TileEntityBase11MultiBlockConverter;

@Mixin(value = TE_Behavior_Energy_Converter.class, remap = false)
public abstract class ConverterAverageMixin {

    @Redirect(
        method = "doConversion",
        at = @At(
            value = "INVOKE",
            target = "Lgregapi/tileentity/energy/ITileEntityEnergy$Util;emitEnergyToSide(Lgregapi/code/TagData;BJJLnet/minecraft/tileentity/TileEntity;)J"),
        require = 1,
        remap = false)
    private long gtquality$side(TagData type, byte side, long size, long amount, TileEntity emitter) {
        long used = ITileEntityEnergy.Util.emitEnergyToSide(type, side, size, amount, emitter);
        gtquality$generated(size, amount, used);
        return used;
    }

    @Redirect(
        method = "doConversion",
        at = @At(
            value = "INVOKE",
            target = "Lgregapi/tileentity/energy/ITileEntityEnergy$Util;emitEnergyToNetwork(Lgregapi/code/TagData;JJLgregapi/tileentity/ITileEntityEnergy;)J"),
        require = 1,
        remap = false)
    private long gtquality$network(TagData type, long size, long amount, gregapi.tileentity.ITileEntityEnergy emitter) {
        long used = ITileEntityEnergy.Util.emitEnergyToNetwork(type, size, amount, emitter);
        gtquality$generated(size, amount, used);
        return used;
    }

    @Unique
    private void gtquality$generated(long size, long amount, long used) {
        TE_Behavior_Energy_Converter converter = (TE_Behavior_Energy_Converter) (Object) this;
        if (converter.mTileEntity instanceof TileEntityBase11MultiBlockConverter) {
            // Non-wasting converters leave unaccepted input in storage; it has not been converted yet.
            EnergyAverages
                .record(converter.mTileEntity, EnergyWindow.energy(size, converter.mWasteEnergy ? amount : used), 0);
        }
    }
}
