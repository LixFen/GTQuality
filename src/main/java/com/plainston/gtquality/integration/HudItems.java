package com.plainston.gtquality.integration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public final class HudItems {

    private HudItems() {}

    /** Preserve first-slot order and copy only the first stack of each item, damage and NBT combination. */
    public static void merge(List<ItemStack> items, ItemStack stack) {
        for (ItemStack existing : items) {
            if (existing.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(existing, stack)) {
                existing.stackSize += stack.stackSize;
                return;
            }
        }
        items.add(stack.copy());
    }

    static NBTTagCompound write(ItemStack stack) {
        NBTTagCompound tag = stack.writeToNBT(new NBTTagCompound());
        // Vanilla narrows Count to a byte. Grouped stacks and large batches can exceed 127.
        if (stack.stackSize > Byte.MAX_VALUE) tag.setInteger("Count", stack.stackSize);
        return tag;
    }

    public static ItemStack read(NBTTagCompound tag) {
        ItemStack stack = ItemStack.loadItemStackFromNBT(tag);
        if (stack != null) stack.stackSize = tag.getInteger("Count");
        return stack;
    }

    public static Map<Integer, ItemStack> getInventory(NBTTagCompound data) {
        Map<Integer, ItemStack> items = new HashMap<>();
        NBTTagList inventory = data.getTagList("gt.invlist", 10);
        for (int i = 0; i < inventory.tagCount(); i++) {
            NBTTagCompound itemTag = inventory.getCompoundTagAt(i);
            ItemStack stack = read(itemTag);
            if (stack != null) items.put(itemTag.getInteger("s"), stack);
        }
        return items;
    }

    public static List<ItemStack> readList(NBTTagList list) {
        List<ItemStack> items = new ArrayList<>(list.tagCount());
        for (int i = 0; i < list.tagCount(); i++) {
            ItemStack stack = read(list.getCompoundTagAt(i));
            if (stack != null && stack.stackSize > 0) items.add(stack);
        }
        return items;
    }
}
