package com.plainston.gtquality.integration.modularui;

import cpw.mods.fml.common.Loader;

/** This entry point must remain loadable without any ModularUI2 classes. */
public final class ModularUiAvailability {

    private static final String MODULAR_SCREEN = "com/cleanroommc/modularui/screen/ModularScreen.class";

    private ModularUiAvailability() {}

    public static boolean isAvailable() {
        return Loader.isModLoaded("modularui2") && ModularUiAvailability.class.getClassLoader()
            .getResource(MODULAR_SCREEN) != null;
    }
}
