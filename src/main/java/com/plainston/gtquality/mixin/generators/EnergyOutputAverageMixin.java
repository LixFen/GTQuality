package com.plainston.gtquality.mixin.generators;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.plainston.gtquality.integration.wdmla.EnergyAverages;

import gregapi.code.TagData;
import gregapi.tileentity.energy.ITileEntityEnergy;

@Mixin(value = ITileEntityEnergy.Util.class, remap = false)
public abstract class EnergyOutputAverageMixin {

    // Observe only the final insertion, so side/network/delegator wrappers cannot double-count it.
    @Inject(
        method = "insertEnergyInto(Lgregapi/code/TagData;BJJLjava/lang/Object;Lnet/minecraft/tileentity/TileEntity;)J",
        at = @At("RETURN"),
        require = 1,
        remap = false)
    private static void gtquality$recordOutput(TagData type, byte side, long size, long amount, Object emitter,
        TileEntity receiver, CallbackInfoReturnable<Long> cir) {
        EnergyAverages.emitted(emitter, type, size, cir.getReturnValue());
    }
}
