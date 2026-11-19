package com.plainston.gtquality.integration.nei;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import com.github.bsideup.jabel.Desugar;

import gregapi.oredict.OreDictMaterial;
import gregapi.oredict.OreDictPrefix;
import gregapi.recipes.Recipe;
import gregapi.util.OM;
import gregapi.util.ST;

/** GTQualityNeo's complete-product grouping, adapted to GT6's item metadata and NBT. Display copies only. */
final class RecipeVariants {

    // Added after GT6 6.17.06; the user's production snapshot has this field, the stable dev JAR does not.
    private static final Field NBT_CHECKS = nbtChecksField();

    private static Field nbtChecksField() {
        try {
            return Recipe.class.getField("mNoNBTChecks");
        } catch (NoSuchFieldException absentInStableGt6) {
            return null;
        }
    }

    private static boolean noNbtChecks(Recipe recipe) {
        try {
            return NBT_CHECKS != null && NBT_CHECKS.getBoolean(recipe);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @Desugar
    record Mode(boolean fluids, boolean oreDict) {}

    private final Mode mode;
    private final Map<OreDictMaterial, Object> families = new IdentityHashMap<>();

    private RecipeVariants(Mode mode) {
        this.mode = mode;
    }

    static List<Recipe> group(List<Recipe> recipes, Mode mode) {
        RecipeVariants grouping = new RecipeVariants(mode);
        Map<Object, List<Recipe>> buckets = new LinkedHashMap<>();
        for (Recipe recipe : recipes) {
            // TemplateRecipeHandler's string query can dispatch through the item overload first.
            List<Recipe> members = recipe instanceof Grouped grouped ? grouped.members
                : Collections.singletonList(recipe);
            for (Recipe member : members) {
                Object key = grouping.key(member);
                buckets.computeIfAbsent(key == null ? new Object() : key, unused -> new ArrayList<>())
                    .add(member);
            }
        }
        List<Recipe> result = new ArrayList<>();
        for (List<Recipe> bucket : buckets.values()) {
            for (List<Recipe> block : blocks(bucket, bucket.get(0).mInputs.length + 1)) {
                result.add(block.size() == 1 ? block.get(0) : new Grouped(block));
            }
        }
        return result;
    }

    private Object key(Recipe recipe) {
        if (!mode.fluids && !mode.oreDict) return null;
        if (recipe.mSpecialItems != null && !(recipe.mSpecialItems instanceof ItemStack)) return null;
        boolean openFluid = mode.fluids && singleFluid(recipe);
        boolean openItem = false;
        List<Object> inputs = new ArrayList<>();
        for (ItemStack stack : recipe.mInputs) {
            Ore ore = mode.oreDict ? ore(stack) : null;
            if (ore == null) inputs.add(ItemKey.of(stack));
            else {
                openItem = true;
                inputs.add(Arrays.asList(ore.prefix, ore.count, family(ore.material)));
            }
        }
        if (!openFluid && !openItem) return null;
        List<Object> fluids = new ArrayList<>();
        if (openFluid) fluids.add(recipe.mFluidInputs[0].amount);
        else for (FluidStack fluid : recipe.mFluidInputs) fluids.add(FluidKey.of(fluid));
        int flags = (recipe.mFakeRecipe ? 1 : 0) | (recipe.mCanBeBuffered ? 2 : 0)
            | (recipe.mNeedsEmptyOutput ? 4 : 0)
            | (noNbtChecks(recipe) ? 8 : 0)
            | (recipe.mEnabled ? 16 : 0)
            | (recipe.mHidden ? 32 : 0);
        return new Signature(
            inputs,
            items(recipe.mOutputs),
            fluids,
            fluidKeys(recipe.mFluidOutputs),
            recipe.mSpecialItems instanceof ItemStack special ? ItemKey.of(special) : null,
            longs(recipe.mChances),
            longs(recipe.mMaxChances),
            recipe.mDuration,
            recipe.mEUt,
            recipe.mSpecialValue,
            flags);
    }

    private static boolean singleFluid(Recipe recipe) {
        return recipe.mFluidInputs.length == 1 && recipe.mFluidInputs[0] != null
            && recipe.mFluidInputs[0].getFluid() != null
            && recipe.mFluidInputs[0].amount > 0;
    }

    /** Split rows recursively so independently cycling slots never suggest a missing combination. */
    private static List<List<Recipe>> blocks(List<Recipe> members, int slots) {
        if (slots <= 1 || members.size() == 1) return Collections.singletonList(members);
        int last = slots - 1;
        Map<List<Object>, List<Recipe>> rows = new LinkedHashMap<>();
        for (Recipe member : members) {
            List<Object> rest = new ArrayList<>();
            for (int i = 0; i < last; i++) rest.add(value(member, i));
            rows.computeIfAbsent(rest, unused -> new ArrayList<>())
                .add(member);
        }
        Map<Set<Object>, List<List<Recipe>>> byOptions = new LinkedHashMap<>();
        for (List<Recipe> row : rows.values()) {
            Set<Object> options = new LinkedHashSet<>();
            for (Recipe member : row) options.add(value(member, last));
            byOptions.computeIfAbsent(options, unused -> new ArrayList<>())
                .add(row);
        }
        List<List<Recipe>> result = new ArrayList<>();
        for (List<List<Recipe>> sameOptions : byOptions.values()) {
            List<Recipe> heads = new ArrayList<>();
            Map<Recipe, List<Recipe>> rowOf = new IdentityHashMap<>();
            for (List<Recipe> row : sameOptions) {
                heads.add(row.get(0));
                rowOf.put(row.get(0), row);
            }
            for (List<Recipe> block : blocks(heads, last)) {
                List<Recipe> merged = new ArrayList<>();
                for (Recipe head : block) merged.addAll(rowOf.get(head));
                result.add(merged);
            }
        }
        return result;
    }

    private static Object value(Recipe recipe, int slot) {
        if (slot < recipe.mInputs.length) return ItemKey.of(recipe.mInputs[slot]);
        return singleFluid(recipe) ? FluidKey.of(recipe.mFluidInputs[0]) : null;
    }

    private static Ore ore(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        var data = OM.anydata_(stack);
        if (data == null || !data.validData()) return null;
        OreDictMaterial material = data.mMaterial.mMaterial;
        ItemStack canonical = data.mPrefix.mat(material, 1);
        if (ST.invalid(canonical) || canonical.getItem() != stack.getItem()
            || canonical.getItemDamage() != stack.getItemDamage()
            || !ItemStack.areItemStackTagsEqual(canonical, stack)) return null;
        return new Ore(data.mPrefix, stack.stackSize, material);
    }

    private Object family(OreDictMaterial material) {
        Object known = families.get(material);
        if (known != null) return known;
        Object token = new Object();
        ArrayDeque<OreDictMaterial> queue = new ArrayDeque<>();
        queue.add(material);
        families.put(material, token);
        while (!queue.isEmpty()) {
            OreDictMaterial next = queue.remove();
            for (Set<OreDictMaterial> linked : Arrays.asList(next.mReRegistrations, next.mToThis)) {
                for (OreDictMaterial other : linked) {
                    if (!families.containsKey(other)) {
                        families.put(other, token);
                        queue.add(other);
                    }
                }
            }
        }
        return token;
    }

    static List<ItemStack> itemOptions(Recipe recipe, int slot) {
        Map<ItemKey, ItemStack> options = new LinkedHashMap<>();
        for (Recipe member : members(recipe)) {
            ItemStack stack = member.getRepresentativeInput(slot);
            if (stack != null) options.putIfAbsent(ItemKey.of(stack), stack);
        }
        return new ArrayList<>(options.values());
    }

    static List<FluidStack> inputOptions(Recipe recipe, int slot) {
        Map<FluidKey, FluidStack> options = new LinkedHashMap<>();
        for (Recipe member : members(recipe)) {
            FluidStack stack = member.getRepresentativeFluidInput(slot);
            if (stack != null) options.putIfAbsent(FluidKey.of(stack), stack);
        }
        return new ArrayList<>(options.values());
    }

    static List<Recipe> members(Recipe recipe) {
        return recipe instanceof Grouped grouped ? grouped.members : Collections.singletonList(recipe);
    }

    private static List<ItemKey> items(ItemStack[] stacks) {
        List<ItemKey> keys = new ArrayList<>();
        for (ItemStack stack : stacks) keys.add(ItemKey.of(stack));
        return keys;
    }

    private static List<FluidKey> fluidKeys(FluidStack[] stacks) {
        List<FluidKey> keys = new ArrayList<>();
        for (FluidStack stack : stacks) keys.add(FluidKey.of(stack));
        return keys;
    }

    private static List<Long> longs(long[] values) {
        List<Long> keys = new ArrayList<>();
        for (long value : values) keys.add(value);
        return keys;
    }

    private static NBTTagCompound tag(NBTTagCompound value) {
        return value == null ? null : (NBTTagCompound) value.copy();
    }

    @Desugar
    private record Ore(OreDictPrefix prefix, int count, OreDictMaterial material) {}

    @Desugar
    private record ItemKey(Item item, int meta, int count, NBTTagCompound nbt) {

        static ItemKey of(ItemStack stack) {
            return stack == null ? null
                : new ItemKey(stack.getItem(), stack.getItemDamage(), stack.stackSize, tag(stack.getTagCompound()));
        }
    }

    @Desugar
    private record FluidKey(Fluid fluid, int amount, NBTTagCompound nbt) {

        static FluidKey of(FluidStack stack) {
            return stack == null ? null : new FluidKey(stack.getFluid(), stack.amount, tag(stack.tag));
        }
    }

    @Desugar
    private record Signature(List<Object> inputs, List<ItemKey> outputs, List<Object> fluidInputs,
        List<FluidKey> fluidOutputs, ItemKey special, List<Long> chances, List<Long> maximums, long duration,
        long energy, long specialValue, int flags) {}

    private static final class Grouped extends Recipe {

        private final List<Recipe> members;

        Grouped(List<Recipe> members) {
            super(false, false, null, null, null, null, null, null, 1, 0, 0);
            Recipe source = members.get(0)
                .copy();
            mInputs = source.mInputs;
            mOutputs = source.mOutputs;
            mFluidInputs = source.mFluidInputs;
            mFluidOutputs = source.mFluidOutputs;
            mSpecialItems = source.mSpecialItems instanceof ItemStack special ? special.copy() : source.mSpecialItems;
            mChances = source.mChances;
            mMaxChances = source.mMaxChances;
            mDuration = source.mDuration;
            mEUt = source.mEUt;
            mSpecialValue = source.mSpecialValue;
            mEnabled = source.mEnabled;
            mHidden = source.mHidden;
            mFakeRecipe = source.mFakeRecipe;
            mCanBeBuffered = source.mCanBeBuffered;
            mNeedsEmptyOutput = source.mNeedsEmptyOutput;
            if (NBT_CHECKS != null) {
                try {
                    NBT_CHECKS.setBoolean(this, noNbtChecks(members.get(0)));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            }
            this.members = Collections.unmodifiableList(new ArrayList<>(members));
        }
    }
}
