package com.plainston.gtquality.integration.modularui;

import com.cleanroommc.modularui.drawable.UITexture;
import com.plainston.gtquality.GTQuality;

/** Textures copied from GT5-Unofficial's ModularUI2 GT style. */
final class Gt5uTextures {

    static final UITexture BACKGROUND = UITexture.builder()
        .location(GTQuality.MODID, "gui/gt5u/background")
        .imageSize(176, 166)
        .adaptable(4)
        .build();

    static final UITexture TITLE_TAB = UITexture.builder()
        .location(GTQuality.MODID, "gui/gt5u/title_tab")
        .imageSize(28, 28)
        .adaptable(4)
        .build();

    static final UITexture SLOT_ITEM = UITexture.fullImage(GTQuality.MODID, "gui/gt5u/slot_item");

    static final UITexture SLOT_FLUID = UITexture.fullImage(GTQuality.MODID, "gui/gt5u/slot_fluid");

    private Gt5uTextures() {}
}
