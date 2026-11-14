package com.plainston.gtquality.mixin.pipes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.plainston.gtquality.integration.wdmla.EnergyAverages;

import gregapi.tileentity.connectors.MultiTileEntityWireElectric;

@Mixin(value = MultiTileEntityWireElectric.class, remap = false)
public abstract class WireCurrentAverageMixin {

    @Inject(method = "addToEnergyTransferred", at = @At("HEAD"), require = 1, remap = false)
    private void gtquality$current(long voltage, long amperage, CallbackInfoReturnable<Boolean> cir) {
        EnergyAverages.record((MultiTileEntityWireElectric) (Object) this, 0, amperage);
    }
}
