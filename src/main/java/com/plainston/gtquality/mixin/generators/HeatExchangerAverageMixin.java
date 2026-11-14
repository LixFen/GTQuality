package com.plainston.gtquality.mixin.generators;

import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.plainston.gtquality.integration.wdmla.EnergyAverages;

import gregtech.tileentity.multiblocks.MultiTileEntityLargeHeatExchanger;

@Mixin(value = MultiTileEntityLargeHeatExchanger.class, remap = false)
public abstract class HeatExchangerAverageMixin {

    @Redirect(
        method = "onTick2",
        at = @At(
            value = "FIELD",
            target = "Lgregtech/tileentity/multiblocks/MultiTileEntityLargeHeatExchanger;mEnergy:J",
            opcode = Opcodes.PUTFIELD),
        require = 1,
        remap = false)
    private void gtquality$generated(MultiTileEntityLargeHeatExchanger machine, long energy) {
        if (energy > machine.mEnergy) EnergyAverages.record(machine, (double) energy - machine.mEnergy, 0);
        machine.mEnergy = energy;
    }
}
