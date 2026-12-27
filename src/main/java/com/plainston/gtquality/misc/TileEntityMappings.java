package com.plainston.gtquality.misc;

import java.lang.reflect.Field;
import java.util.Map;

import net.minecraft.tileentity.TileEntity;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** Registers custom TileEntity subclasses so mods such as Waila can identify their NBT packets. */
public final class TileEntityMappings {

    private static final Field CLASS_TO_NAME_MAP = ReflectionHelper
        .findField(TileEntity.class, "classToNameMap", "field_145853_j");

    private TileEntityMappings() {}

    public static void ensure(Class<? extends TileEntity> clazz, String id) {
        try {
            Map<?, ?> map = (Map<?, ?>) CLASS_TO_NAME_MAP.get(null);
            if (map != null && map.containsKey(clazz)) return;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Fall through and register a fresh unique id.
        }
        TileEntity.addMapping(clazz, id);
    }
}
