package com.plainston.gtquality.i18n;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.plainston.gtquality.GTQualityConfig;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class GT6TooltipLocalizer {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onItemTooltip(ItemTooltipEvent event) {
        if (!GTQualityConfig.fixGt6HardcodedStrings) return;
        if (!GT6HardcodedLocalizer.isGt6Stack(event.itemStack)) return;
        GT6HardcodedLocalizer.localizeAll(event.toolTip);
    }
}
