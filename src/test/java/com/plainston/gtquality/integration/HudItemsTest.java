package com.plainston.gtquality.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.junit.jupiter.api.Test;

class HudItemsTest {

    @Test
    void fuelRateUsesTheEntireBatchAndEffectiveEnergy() {
        assertEquals(0.3, GT6HudData.litersPerTick(10, 3, 100, 10000));
        assertEquals(0.6, GT6HudData.litersPerTick(10, 3, 100, 5000));
        assertEquals(0, GT6HudData.litersPerTick(10, 3, 100, 0));
    }

    @Test
    void distinguishesIdlePausedAndCompletedRecipes() {
        NBTTagCompound data = new NBTTagCompound();
        data.setBoolean(GT6HudData.STATE_ON, true);
        data.setBoolean(GT6HudData.STATE_PASSIVE, true);
        assertEquals("state.idle", GT6HudData.stateKey(data, true));
        data.setBoolean(GT6HudData.RECIPE_ACTIVE, true);
        data.setLong("gt.maxprogress", 100);
        assertEquals("state.stopped", GT6HudData.stateKey(data, true));
        assertEquals("state.idle", GT6HudData.stateKey(data, false));
        data.setBoolean(GT6HudData.STATE_ACTIVE, true);
        assertEquals("state.running", GT6HudData.stateKey(data, true));
        data.setBoolean(GT6HudData.RECIPE_ACTIVE, false);
        data.setLong("gt.maxprogress", 0);
        data.setBoolean(GT6HudData.RECIPE_COMPLETED, true);
        assertEquals("state.running", GT6HudData.stateKey(data, true));
        data.setBoolean(GT6HudData.STATE_ON, false);
        assertEquals("state.stopped", GT6HudData.stateKey(data, true));
    }

    @Test
    void storageLimitsEachDrawerAndKeepsLargeCounts() throws Exception {
        Item item = new Item();
        java.lang.reflect.Method register = Item.itemRegistry.getClass()
            .getDeclaredMethod("addObjectRaw", int.class, String.class, Object.class);
        register.setAccessible(true);
        register.invoke(Item.itemRegistry, 31990, "gtquality_test_hud", item);
        List<ItemStack> stacks = new ArrayList<>();
        for (int count : new int[] { 128, 64, 1000000, 5, 6 }) {
            stacks.add(new ItemStack(item, count, stacks.size()));
        }
        NBTTagCompound storage = new NBTTagCompound();
        GT6HudData.writeItemGroup(storage, 2, stacks);
        GT6HudData.writeItemGroup(storage, 3, stacks.subList(0, 1));
        NBTTagList visible = storage.getTagList("2", 10);
        assertEquals(3, visible.tagCount());
        assertEquals(2, storage.getInteger("2.more"));
        assertEquals(0, storage.getInteger("3.more"));
        List<ItemStack> decoded = HudItems.readList(visible);
        assertEquals(128, decoded.get(0).stackSize);
        assertEquals(64, decoded.get(1).stackSize);
        assertEquals(1000000, decoded.get(2).stackSize);
    }

    @Test
    void mergesOnlyMatchingStacksInSlotOrderWithoutChangingInventory() {
        List<ItemStack> items = new ArrayList<>();
        ItemStack first = new ItemStack(new Item(), 64, 1);
        first.setTagCompound(new NBTTagCompound());
        first.getTagCompound()
            .setInteger("charge", 10);
        ItemStack differentTag = first.copy();
        differentTag.getTagCompound()
            .setInteger("charge", 20);
        ItemStack differentDamage = first.copy();
        differentDamage.setItemDamage(2);
        ItemStack other = new ItemStack(new Item(), 64, 1);
        other.setTagCompound(first.getTagCompound());
        ItemStack extra = first.copy();
        extra.stackSize = 3;

        HudItems.merge(items, first);
        HudItems.merge(items, differentTag);
        HudItems.merge(items, differentDamage);
        HudItems.merge(items, other);
        HudItems.merge(items, extra);

        assertEquals(4, items.size());
        assertEquals(67, items.get(0).stackSize);
        assertEquals(64, first.stackSize);
        assertEquals(3, extra.stackSize);
        assertNotSame(
            first.getTagCompound(),
            items.get(0)
                .getTagCompound());
        assertEquals(
            20,
            items.get(1)
                .getTagCompound()
                .getInteger("charge"));
        assertEquals(
            2,
            items.get(2)
                .getItemDamage());
        assertSame(
            other.getItem(),
            items.get(3)
                .getItem());
    }
}
