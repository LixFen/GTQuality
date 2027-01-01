package com.plainston.gtquality.mixin.fluid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.plainston.gtquality.i18n.GT6HardcodedLocalizer;

import gregapi.fluid.FluidTankGT;

@Mixin(value = FluidTankGT.class, remap = false)
public abstract class FluidTankGTMixin {

    @Inject(method = "contentcap", at = @At("RETURN"), cancellable = true, remap = false)
    private void gtquality$localizeContentCap(CallbackInfoReturnable<String> cir) {
        String localized = GT6HardcodedLocalizer.localize(cir.getReturnValue());
        if (localized != null) cir.setReturnValue(localized);
    }
}
