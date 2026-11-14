package com.plainston.gtquality.mixin.machines;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.plainston.gtquality.integration.wdmla.EnergyWindow;

import gregapi.tileentity.connectors.MultiTileEntityWireElectric;
import gregapi.tileentity.multiblocks.TileEntityBase10MultiBlockBase;
import gregtech.tileentity.multiblocks.MultiTileEntityFusionReactor;

@Mixin(
    value = { TileEntityBase10MultiBlockBase.class, MultiTileEntityFusionReactor.class,
        MultiTileEntityWireElectric.class },
    remap = false)
public abstract class EnergyWindowMixin implements EnergyWindow.Access {

    @Unique
    private EnergyWindow gtquality$energyWindow;

    @Override
    public EnergyWindow gtquality$getEnergyWindow() {
        if (gtquality$energyWindow == null) gtquality$energyWindow = new EnergyWindow();
        return gtquality$energyWindow;
    }
}
