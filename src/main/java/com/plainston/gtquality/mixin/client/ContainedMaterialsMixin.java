package com.plainston.gtquality.mixin.client;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.plainston.gtquality.GTQualityConfig;

import gregapi.GT_API_Proxy_Client;

@Mixin(value = GT_API_Proxy_Client.class, remap = false)
public abstract class ContainedMaterialsMixin {

    // The first read passes the original advanced tooltip flag to covers.
    @Redirect(
        method = "onItemTooltip",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;showAdvancedItemTooltips:Z",
            ordinal = 1),
        require = 1)
    private boolean gtquality$showContainedMaterials(ItemTooltipEvent event) {
        return event.showAdvancedItemTooltips || GTQualityConfig.alwaysShowContainedMaterials;
    }
}
