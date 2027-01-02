package com.plainston.gtquality;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;
import cpw.mods.fml.client.event.ConfigChangedEvent.OnConfigChangedEvent;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class GTQualityGuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft minecraft) {
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @SubscribeEvent
    public void onConfigChanged(OnConfigChangedEvent event) {
        if (GTQuality.MODID.equals(event.modID)) GTQualityConfig.saveChanges();
    }

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return ConfigGui.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public static final class ConfigGui extends GuiConfig {

        public ConfigGui(GuiScreen parent) {
            super(parent, elements(), GTQuality.MODID, false, false, "GTQuality");
        }

        @SuppressWarnings("unchecked")
        private static List<IConfigElement> elements() {
            List<IConfigElement> list = new ArrayList<>();
            list.add(new ConfigElement(GTQualityConfig.config.getCategory("general")));
            list.add(new ConfigElement(GTQualityConfig.config.getCategory("client")));
            return list;
        }
    }
}
