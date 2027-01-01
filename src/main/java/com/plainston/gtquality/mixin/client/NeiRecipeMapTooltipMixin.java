package com.plainston.gtquality.mixin.client;

import java.util.List;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.plainston.gtquality.i18n.GT6HardcodedLocalizer;

import codechicken.nei.recipe.GuiRecipe;
import gregapi.NEI_RecipeMap;

@Mixin(value = NEI_RecipeMap.class, remap = false)
public abstract class NeiRecipeMapTooltipMixin {

    @Inject(method = "handleItemTooltip", at = @At("RETURN"), remap = false)
    private void gtquality$localizeRecipeTooltip(GuiRecipe gui, ItemStack stack, List<String> currenttip,
        int recipeIndex, CallbackInfoReturnable<List<String>> cir) {
        GT6HardcodedLocalizer.localizeAll(cir.getReturnValue());
    }
}
