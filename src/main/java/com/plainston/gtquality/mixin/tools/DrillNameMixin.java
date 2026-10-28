package com.plainston.gtquality.mixin.tools;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.plainston.gtquality.tools.DrillInteraction;

@Mixin(ItemStack.class)
public abstract class DrillNameMixin {

    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void gtquality$drillModeName(CallbackInfoReturnable<String> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (DrillInteraction.tier(stack) != 0) {
            cir.setReturnValue(DrillInteraction.displayName(stack, cir.getReturnValue()));
        }
    }
}
