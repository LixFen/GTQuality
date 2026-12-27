package com.plainston.gtquality.integration.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidStack;

import org.lwjgl.opengl.GL11;

import com.plainston.gtquality.GTQualityConfig;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.PositionedStack;
import codechicken.nei.drawable.DrawableBuilder;
import codechicken.nei.drawable.DrawableResource;
import codechicken.nei.event.NEIRegisterHandlerInfosEvent;
import codechicken.nei.recipe.GuiCraftingRecipe;
import codechicken.nei.recipe.GuiUsageRecipe;
import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import gregapi.NEI_RecipeMap;
import gregapi.data.FL;
import gregapi.data.RM;
import gregapi.recipes.Recipe;
import gregapi.recipes.Recipe.RecipeMap;
import gregapi.util.UT;

/** Retains GT6's recipe queries and tooltips while presenting standalone recipe cards. */
public final class MachineNEIHandler extends NEI_RecipeMap {

    private static final DrawableResource CARD_BACKGROUND = new DrawableBuilder(
        "gtquality:textures/gui/nei_single_recipe.png",
        0,
        0,
        64,
        64).setTextureSize(64, 64)
            .setSlices(2, 2, 2, 2)
            .build();

    private final MachineRecipeLayout layout;

    private MachineNEIHandler(RecipeMap map) {
        super(map);
        layout = new MachineRecipeLayout(
            map.mInputItemsCount,
            map.mOutputItemsCount,
            map.mInputFluidCount,
            map.mOutputFluidCount,
            map == RM.ToolHeads);
        transferRects.clear();
        // Include both arrow positions (recipes with and without a special item).
        transferRects.add(
            new RecipeTransferRect(
                new Rectangle(
                    MachineRecipeLayout.ARROW_X,
                    layout.arrowY(true),
                    20,
                    layout.arrowY(false) - layout.arrowY(true) + 18),
                getOverlayIdentifier()));
    }

    static void register() {
        List<RecipeMap> maps = new ArrayList<>();
        replace(GuiCraftingRecipe.craftinghandlers, maps);
        replace(GuiCraftingRecipe.serialCraftingHandlers, maps);
        replace(GuiUsageRecipe.usagehandlers, maps);
        replace(GuiUsageRecipe.serialUsageHandlers, maps);
        Metadata metadata = new Metadata(maps);
        MinecraftForge.EVENT_BUS.register(metadata);
        metadata.register(new NEIRegisterHandlerInfosEvent());
    }

    private static <T extends IRecipeHandler> void replace(List<T> handlers, List<RecipeMap> maps) {
        for (RecipeMap map : RecipeMap.RECIPE_MAP_LIST) {
            if (!map.mNEIAllowed) continue;
            for (int i = 0; i < handlers.size(); i++) {
                T handler = handlers.get(i);
                // Leave other addons' specialized handlers intact.
                if (handler.getClass() == NEI_RecipeMap.class && map.mNameNEI.equals(handler.getHandlerId())) {
                    @SuppressWarnings("unchecked")
                    T replacement = (T) new MachineNEIHandler(map);
                    handlers.set(i, replacement);
                    if (!maps.contains(map)) maps.add(map);
                }
            }
        }
    }

    public static final class Metadata {

        private final List<RecipeMap> maps;

        private Metadata(List<RecipeMap> maps) {
            this.maps = maps;
        }

        @SubscribeEvent
        public void register(NEIRegisterHandlerInfosEvent event) {
            for (RecipeMap map : maps) {
                MachineNEIHandler handler = new MachineNEIHandler(map);
                event.registerHandlerInfo(map.mNameNEI, "GregTech", "gregtech", builder -> {
                    builder.setWidth(MachineRecipeLayout.WIDTH)
                        .setHeight(handler.layout.infoY() + handler.infoLines() * 10 + 4)
                        .setMultipleWidgetsAllowed(true);
                    if (!map.mRecipeMachineList.isEmpty()) builder.setDisplayStack(map.mRecipeMachineList.get(0));
                });
            }
        }
    }

    private int infoLines() {
        return 2 + (mRecipeMap.mShowVoltageAmperageInNEI ? 2 : 0)
            + (mRecipeMap.mCombinePower ? 0 : 1)
            + (hasSpecialValue() ? 1 : 0);
    }

    private boolean hasSpecialValue() {
        return UT.Code.stringValid(mRecipeMap.mNEISpecialValuePre)
            || UT.Code.stringValid(mRecipeMap.mNEISpecialValuePost);
    }

    @Override
    public TemplateRecipeHandler newInstance() {
        return new MachineNEIHandler(mRecipeMap);
    }

    @Override
    public void loadCraftingRecipes(String id, Object... results) {
        super.loadCraftingRecipes(id, results);
        arrangeRecipes();
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        super.loadCraftingRecipes(result);
        arrangeRecipes();
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        super.loadUsageRecipes(ingredient);
        arrangeRecipes();
    }

    private void arrangeRecipes() {
        if (GTQualityConfig.neiFluidVariants || GTQualityConfig.neiOreDictVariants) {
            List<Recipe> recipes = new ArrayList<>();
            for (CachedRecipe cached : arecipes) recipes.add(((CachedDefaultRecipe) cached).mRecipe);
            List<Recipe> cards = RecipeVariants.group(
                recipes,
                new RecipeVariants.Mode(GTQualityConfig.neiFluidVariants, GTQualityConfig.neiOreDictVariants));
            arecipes.clear();
            for (Recipe card : cards) arecipes.add(new CachedDefaultRecipe(card));
        }
        for (CachedRecipe cached : arecipes) {
            CachedDefaultRecipe page = (CachedDefaultRecipe) cached;
            Recipe recipe = page.mRecipe;
            page.mInputs.clear();
            page.mOutputs.clear();
            for (int i = 0; i < layout.inputItems; i++) {
                List<ItemStack> options = RecipeVariants.itemOptions(recipe, i);
                if (!options.isEmpty())
                    page.mInputs.add(stack(options.toArray(new ItemStack[0]), layout.slot(false, false, i), 0, 0));
            }
            if (recipe.mSpecialItems != null) page.mInputs.add(stack(recipe.mSpecialItems, layout.special(), 0, 0));
            for (int i = 0; i < layout.outputItems; i++) {
                ItemStack output = recipe.getOutput(i);
                if (output != null) page.mOutputs
                    .add(stack(output, layout.slot(true, false, i), recipe.getOutputChance(i), recipe.getMaxChance(i)));
            }
            fluids(page.mInputs, recipe, false, mRecipeMap.mUseBucketSizeIn);
            fluids(page.mOutputs, recipe, true, mRecipeMap.mUseBucketSizeOut);
        }
    }

    private PositionedStack stack(Object ingredient, MachineRecipeLayout.Position position, int chance, int maximum) {
        // FixedPositionedStack applies GT6's GUI offset; cancel it for our independent coordinates.
        return new FixedPositionedStack(
            ingredient,
            position.x() + 1 + sOffsetX,
            position.y() + 1 + sOffsetY,
            chance,
            maximum);
    }

    private void fluids(List<PositionedStack> stacks, Recipe recipe, boolean output, boolean bucketScale) {
        FluidStack[] fluids = output ? recipe.mFluidOutputs : recipe.mFluidInputs;
        int count = output ? layout.outputFluids : layout.inputFluids;
        for (int i = 0; i < fluids.length && i < count; i++) {
            List<ItemStack> options = new ArrayList<>();
            List<FluidStack> choices = output ? java.util.Collections.singletonList(fluids[i])
                : RecipeVariants.inputOptions(recipe, i);
            for (FluidStack fluid : choices) {
                if (fluid == null || fluid.getFluid() == null) continue;
                ItemStack display = FL.display(fluid, true, false, bucketScale);
                if (display != null) options.add(display);
            }
            if (!options.isEmpty())
                stacks.add(stack(options.toArray(new ItemStack[0]), layout.slot(output, true, i), 0, 0));
        }
    }

    @Override
    public void drawBackground(int recipeIndex) {
        GL11.glColor4f(1, 1, 1, 1);
        // Match GT5u's recipe card: keep the two-pixel border fixed as the content grows.
        CARD_BACKGROUND.draw(
            MachineRecipeLayout.CARD_X,
            MachineRecipeLayout.CARD_Y,
            MachineRecipeLayout.CARD_WIDTH,
            layout.cardHeight());
        GuiDraw.changeTexture(getGuiTexture());
        for (boolean output : new boolean[] { false, true }) {
            int items = output ? layout.outputItems : layout.inputItems;
            int fluids = output ? layout.outputFluids : layout.inputFluids;
            for (int i = 0; i < items; i++)
                drawSlot(layout.slot(output, false, i), MachineRecipeLayout.itemTexture(output, items, fluids, i));
            for (int i = 0; i < fluids; i++)
                drawSlot(layout.slot(output, true, i), MachineRecipeLayout.fluidTexture(output, i));
        }
        Recipe recipe = ((CachedDefaultRecipe) arecipes.get(recipeIndex)).mRecipe;
        boolean special = recipe.mSpecialItems != null;
        if (special) drawSlot(layout.special(), new MachineRecipeLayout.Position(79, 42));
        int y = layout.arrowY(special);
        GuiDraw.drawTexturedModalRect(MachineRecipeLayout.ARROW_X, y, 78, 24, 20, 18);
        var frame = MachineRecipeLayout.progress(
            (cycleticks % 40) * Short.MAX_VALUE / 39,
            mRecipeMap.mProgressBarDirection,
            Byte.toUnsignedInt(mRecipeMap.mProgressBarAmount));
        if (frame.width() > 0 && frame.height() > 0) GuiDraw.drawTexturedModalRect(
            MachineRecipeLayout.ARROW_X + frame.x(),
            y + frame.y(),
            176 + frame.x(),
            frame.y(),
            frame.width(),
            frame.height());
    }

    private static void drawSlot(MachineRecipeLayout.Position position, MachineRecipeLayout.Position texture) {
        GuiDraw.drawTexturedModalRect(position.x(), position.y(), texture.x(), texture.y(), 18, 18);
    }

    @Override
    public void drawExtras(int recipeIndex) {
        Recipe recipe = ((CachedDefaultRecipe) arecipes.get(recipeIndex)).mRecipe;
        int y = layout.infoY();
        for (String line : information(recipe)) {
            drawText(5, y, line, 0x404040);
            y += 10;
        }
    }

    private List<String> information(Recipe recipe) {
        List<String> lines = new ArrayList<>();
        long duration = recipe.mDuration, energy = recipe.mEUt;
        if (duration > 0) lines.add(
            "Time: " + (duration < 1200 ? UT.Code.makeString(duration) + " ticks"
                : duration < 36000 ? UT.Code.makeString(duration / 20) + " secs"
                    : UT.Code.makeString(duration / 1200) + " mins"));
        if (energy == 0) {
            if (mRecipeMap.mShowVoltageAmperageInNEI) lines.add("Tier: unspecified");
        } else {
            long amount = Math.abs(energy);
            lines.add((energy > 0 ? "Costs: " : "Gain: ") + UT.Code.makeString(amount * duration) + " GU");
            if (!mRecipeMap.mCombinePower && (mRecipeMap.mShowVoltageAmperageInNEI || amount != 1))
                lines.add((energy > 0 ? "Usage: " : "Output: ") + UT.Code.makeString(amount) + " GU/t");
            if (mRecipeMap.mShowVoltageAmperageInNEI) {
                lines.add("Tier: " + UT.Code.makeString(amount / mRecipeMap.mPower) + " GU");
                lines.add("Power: " + UT.Code.makeString(mRecipeMap.mPower));
            }
        }
        if (hasSpecialValue()) lines.add(
            mRecipeMap.mNEISpecialValuePre
                + UT.Code.makeString(recipe.mSpecialValue * mRecipeMap.mNEISpecialValueMultiplier)
                + mRecipeMap.mNEISpecialValuePost);
        return lines;
    }
}
