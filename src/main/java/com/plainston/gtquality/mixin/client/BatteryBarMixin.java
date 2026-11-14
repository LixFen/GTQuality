package com.plainston.gtquality.mixin.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.plainston.gtquality.render.BatteryBars;

@Mixin(RenderItem.class)
public abstract class BatteryBarMixin {

    @Inject(
        method = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
        at = @At("RETURN"))
    private void gtquality$batteryBar(FontRenderer font, TextureManager textures, ItemStack stack, int x, int y,
        String label, CallbackInfo ci) {
        BatteryBars.draw(stack, x, y);
    }
}
