package com.plainston.gtquality.integration.nei;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class MachineRecipeLayoutTest {

    @Test
    void slotsNeverOverlapOrEscapeTheRecipeCard() {
        for (int inputs = 0; inputs <= 12; inputs++) {
            for (int outputs = 0; outputs <= 12; outputs++) {
                for (int fluids = 0; fluids <= 9; fluids++) {
                    verify(new MachineRecipeLayout(inputs, outputs, fluids, 9 - fluids, false));
                }
            }
        }
        verify(new MachineRecipeLayout(4, 1, 0, 0, true));
    }

    private static void verify(MachineRecipeLayout layout) {
        List<Rectangle> slots = new ArrayList<>();
        for (boolean output : new boolean[] { false, true }) {
            for (boolean fluid : new boolean[] { false, true }) {
                int count = fluid ? output ? layout.outputFluids : layout.inputFluids
                    : output ? layout.outputItems : layout.inputItems;
                for (int i = 0; i < count; i++) {
                    var position = layout.slot(output, fluid, i);
                    slots.add(new Rectangle(position.x(), position.y(), 18, 18));
                }
            }
        }
        var special = layout.special();
        slots.add(new Rectangle(special.x(), special.y(), 18, 18));
        slots.add(new Rectangle(MachineRecipeLayout.ARROW_X, layout.arrowY(true), 20, 18));
        for (int i = 0; i < slots.size(); i++) {
            Rectangle slot = slots.get(i);
            assertTrue(
                slot.x >= MachineRecipeLayout.CARD_X + 4
                    && slot.x + slot.width <= MachineRecipeLayout.CARD_X + MachineRecipeLayout.CARD_WIDTH - 4);
            assertTrue(
                slot.y >= MachineRecipeLayout.TOP
                    && slot.y + slot.height <= MachineRecipeLayout.CARD_Y + layout.cardHeight() - 4);
            for (int j = 0; j < i; j++) assertTrue(!slot.intersects(slots.get(j)), slot + " overlaps " + slots.get(j));
        }
        assertTrue(layout.infoY() >= MachineRecipeLayout.CARD_Y + layout.cardHeight() + 3);
    }

    @Test
    void cardHasEqualMarginsInsideNeiPageInsteadOfShrinkingToSlots() {
        // GuiRecipe: container starts at x=3; RecipePageManager: recipe widget starts at x=2.
        int pageWidth = 176;
        int recipeOrigin = 3 + 2;
        int left = recipeOrigin + MachineRecipeLayout.CARD_X;
        int right = pageWidth - (left + MachineRecipeLayout.CARD_WIDTH);
        assertEquals(5, left);
        assertEquals(left, right);
        assertEquals(166, MachineRecipeLayout.WIDTH);
    }

    @Test
    void fourToolHeadInputsUseTwoRowsAndTwoColumns() {
        var layout = new MachineRecipeLayout(4, 1, 0, 0, true);
        assertEquals(
            layout.slot(false, false, 0)
                .x(),
            layout.slot(false, false, 2)
                .x());
        assertEquals(
            18,
            layout.slot(false, false, 1)
                .x()
                - layout.slot(false, false, 0)
                    .x());
        assertEquals(
            18,
            layout.slot(false, false, 2)
                .y()
                - layout.slot(false, false, 0)
                    .y());
    }

    @Test
    void sparseLastRowsStayNextToTheArrow() {
        var layout = new MachineRecipeLayout(5, 5, 0, 0, false);
        assertEquals(
            36,
            layout.slot(false, false, 3)
                .x());
        assertEquals(
            104,
            layout.slot(true, false, 3)
                .x());
    }

    @Test
    void textureCoordinatesRetainGt6FluidOrderAndFourSlotAtlas() {
        assertEquals(new MachineRecipeLayout.Position(52, 62), MachineRecipeLayout.fluidTexture(false, 0));
        assertEquals(new MachineRecipeLayout.Position(16, 44), MachineRecipeLayout.fluidTexture(false, 5));
        assertEquals(new MachineRecipeLayout.Position(142, 26), MachineRecipeLayout.fluidTexture(true, 8));
        assertEquals(new MachineRecipeLayout.Position(52, 33), MachineRecipeLayout.itemTexture(false, 4, 0, 3));
    }

    @Test
    void progressUsesGt6DirectionsAndStaysInsideTheArrow() {
        assertEquals(
            new MachineRecipeLayout.Progress(0, 0, 20, 18),
            MachineRecipeLayout.progress(Short.MAX_VALUE, 0, 1));
        assertEquals(new MachineRecipeLayout.Progress(20, 0, 0, 18), MachineRecipeLayout.progress(0, 1, 1));
        assertEquals(
            new MachineRecipeLayout.Progress(0, 0, 20, 18),
            MachineRecipeLayout.progress(Short.MAX_VALUE, 2, 1));
        assertEquals(new MachineRecipeLayout.Progress(0, 18, 20, 0), MachineRecipeLayout.progress(0, 3, 1));
        for (int direction = 0; direction < 8; direction++) {
            for (int value = 0; value <= Short.MAX_VALUE; value += 101) {
                var frame = MachineRecipeLayout.progress(value, direction, 3);
                assertTrue(frame.x() >= 0 && frame.y() >= 0);
                assertTrue(frame.x() + frame.width() <= 20 && frame.y() + frame.height() <= 18);
            }
        }
    }
}
