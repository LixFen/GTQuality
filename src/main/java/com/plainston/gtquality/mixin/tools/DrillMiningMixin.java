package com.plainston.gtquality.mixin.tools;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ItemInWorldManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.plainston.gtquality.tools.DrillMining;

@Mixin(ItemInWorldManager.class)
public abstract class DrillMiningMixin {

    @Shadow
    public EntityPlayerMP thisPlayerMP;

    @Unique
    private DrillMining.Context gtquality$drillContext;

    @Inject(method = "tryHarvestBlock", at = @At("HEAD"))
    private void gtquality$captureDrill(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        gtquality$drillContext = DrillMining.capture(thisPlayerMP, x, y, z);
    }

    @Inject(method = "tryHarvestBlock", at = @At("RETURN"))
    private void gtquality$harvestDrillArea(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        DrillMining.Context context = gtquality$drillContext;
        gtquality$drillContext = null;
        if (cir.getReturnValue()) DrillMining.harvest(thisPlayerMP, x, y, z, context);
    }
}
