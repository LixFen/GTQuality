package com.plainston.gtquality.mixin.generators;

import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.plainston.gtquality.integration.wdmla.EnergyAverages;

import gregtech.tileentity.multiblocks.MultiTileEntityLightningRod;

@Mixin(value = MultiTileEntityLightningRod.class, remap = false)
public abstract class LightningAverageMixin {

    @Redirect(
        method = "onTick2",
        at = @At(
            value = "FIELD",
            target = "Lgregtech/tileentity/multiblocks/MultiTileEntityLightningRod;mEnergy:J",
            opcode = Opcodes.PUTFIELD),
        require = 1,
        remap = false)
    private void gtquality$generated(MultiTileEntityLightningRod machine, long energy) {
        if (energy > machine.mEnergy) EnergyAverages.record(machine, (double) energy - machine.mEnergy, 0);
        machine.mEnergy = energy;
    }
}
