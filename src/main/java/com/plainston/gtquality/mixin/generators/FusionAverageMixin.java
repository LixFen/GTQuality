package com.plainston.gtquality.mixin.generators;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.plainston.gtquality.integration.wdmla.EnergyAverages;

import gregtech.tileentity.multiblocks.MultiTileEntityFusionReactor;

@Mixin(value = MultiTileEntityFusionReactor.class, remap = false)
public abstract class FusionAverageMixin {

    @Inject(method = "doOutputEnergy", at = @At("HEAD"), require = 1, remap = false)
    private void gtquality$generated(CallbackInfo ci) {
        MultiTileEntityFusionReactor reactor = (MultiTileEntityFusionReactor) (Object) this;
        EnergyAverages.record(reactor, reactor.mOutputEnergy, 0);
    }
}
