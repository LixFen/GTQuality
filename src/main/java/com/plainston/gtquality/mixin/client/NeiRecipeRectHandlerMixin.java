package com.plainston.gtquality.mixin.client;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.plainston.gtquality.i18n.GT6HardcodedLocalizer;

import gregapi.NEI_RecipeMap;

@Mixin(value = NEI_RecipeMap.GT_RectHandler.class, remap = false)
public abstract class NeiRecipeRectHandlerMixin {

    @Inject(method = "handleTooltip", at = @At("RETURN"), remap = false)
    private void gtquality$localizeRecipesTooltip(GuiContainer gui, int mousex, int mousey, List<String> currenttip,
        CallbackInfoReturnable<List<String>> cir) {
        GT6HardcodedLocalizer.localizeAll(cir.getReturnValue());
    }
}
