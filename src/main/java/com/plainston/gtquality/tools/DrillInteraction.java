package com.plainston.gtquality.tools;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.data.CS;
import gregapi.item.IItemGT;
import gregapi.item.multiitem.MultiItem;
import gregapi.item.multiitem.MultiItemTool;
import gregapi.item.multiitem.behaviors.IBehavior.AbstractBehaviorDefault;
import gregapi.util.WD;

public final class DrillInteraction extends AbstractBehaviorDefault {

    private static final String MODE_KEY = "gtquality.drillMode";
    private static boolean installed;

    public static void install() {
        DrillInteraction behavior = new DrillInteraction();
        MultiItemTool tools = CS.ToolsGT.sMetaTool;
        for (int id : new int[] { CS.ToolsGT.MININGDRILL_LV, CS.ToolsGT.MININGDRILL_MV, CS.ToolsGT.MININGDRILL_HV }) {
            tools.mItemBehaviors.get((short) id)
                .add(0, behavior);
        }
        installed = true;
    }

    public static int tier(ItemStack stack) {
        if (!installed || stack == null || stack.getItem() != CS.ToolsGT.sMetaTool) return 0;
        switch (stack.getItemDamage() & ~1) {
            case CS.ToolsGT.MININGDRILL_LV:
                return 1;
            case CS.ToolsGT.MININGDRILL_MV:
                return 2;
            case CS.ToolsGT.MININGDRILL_HV:
                return 3;
            default:
                return 0;
        }
    }

    public static int mode(ItemStack stack) {
        return DrillModes.normalize(
            tier(stack),
            stack.hasTagCompound() ? stack.getTagCompound()
                .getInteger(MODE_KEY) : 0);
    }

    private static String label(ItemStack stack) {
        int depth = DrillModes.depth(tier(stack), mode(stack));
        return depth == 0 ? StatCollector.translateToLocal("gtquality.drill.single") : "3\u00d73\u00d7" + depth;
    }

    public static String displayName(ItemStack stack, String name) {
        return StatCollector.translateToLocalFormatted("gtquality.drill.name", name, label(stack));
    }

    private static void cycle(ItemStack stack, EntityPlayer player, World world) {
        if (world.isRemote) return;
        int next = DrillModes.next(tier(stack), mode(stack));
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setInteger(MODE_KEY, next);
        player.inventory.markDirty();
        player.inventoryContainer.detectAndSendChanges();
    }

    @Override
    public boolean onItemUseFirst(MultiItem item, ItemStack stack, EntityPlayer player, World world, int x, int y,
        int z, byte side, float hitX, float hitY, float hitZ) {
        if (world.isRemote || player == null || !player.isSneaking()) return false;
        // Match GT6's Behavior_Switch_Metadata with mCheckTarget=true (pocket tools and electric wrenches).
        if (!(WD.block(world, x, y, z, true) instanceof IItemGT) && WD.te(world, x, y, z, true) != null) return false;
        cycle(stack, player, world);
        return true;
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        if (tier(event.itemStack) == 0) return;
        event.toolTip.add(StatCollector.translateToLocal("gtquality.drill.tooltip"));
    }
}
