package com.plainston.gtquality.integration.nei;

import com.github.bsideup.jabel.Desugar;

/** Port of GTQualityNeo's independent recipe layout; coordinates refer to 18-pixel slot borders. */
final class MachineRecipeLayout {

    // NEI's 176-pixel page places recipes at x=5: 166 pixels leave equal five-pixel page margins.
    static final int WIDTH = 166, CARD_X = 0, CARD_WIDTH = WIDTH, CARD_Y = 3, MIN_CARD_HEIGHT = 82;
    static final int TOP = CARD_Y + 4, ARROW_X = 78;
    final int inputItems, outputItems, inputFluids, outputFluids;
    final boolean squareInputs;

    @Desugar
    record Position(int x, int y) {}

    @Desugar
    record Progress(int x, int y, int width, int height) {}

    // GT6's direction codes differ from NEI's drawProgressBar direction codes.
    static Progress progress(int value, int direction, int cycles) {
        if (direction < 0 || direction > 7) return new Progress(0, 0, 0, 0);
        boolean horizontal = direction % 4 < 2;
        int size = horizontal ? 20 : 18;
        int scale = size * cycles;
        int scaled = value <= 0 ? 0
            : value >= Short.MAX_VALUE ? scale
                : scale <= 2 ? 1 : 1 + (int) ((long) value * (scale - 1) / Short.MAX_VALUE);
        int progress = scaled % (size + 1);
        if (direction >= 4) progress = size - progress;
        int x = horizontal && direction % 2 == 1 ? 20 - progress : 0;
        int y = !horizontal && direction % 2 == 1 ? 18 - progress : 0;
        return new Progress(x, y, horizontal ? progress : 20, horizontal ? 18 : progress);
    }

    MachineRecipeLayout(int inputItems, int outputItems, int inputFluids, int outputFluids, boolean squareInputs) {
        this.inputItems = inputItems;
        this.outputItems = outputItems;
        this.inputFluids = inputFluids;
        this.outputFluids = outputFluids;
        this.squareInputs = squareInputs;
    }

    private static int rows(int count) {
        return (count + 2) / 3;
    }

    private int itemRows(boolean output) {
        return !output && squareInputs ? (inputItems + 1) / 2 : rows(output ? outputItems : inputItems);
    }

    private int sideHeight(boolean output) {
        int items = output ? outputItems : inputItems;
        int fluids = output ? outputFluids : inputFluids;
        return (itemRows(output) + rows(fluids)) * 18 + (items > 0 && fluids > 0 ? 4 : 0);
    }

    int contentHeight() {
        return Math.max(MIN_CARD_HEIGHT - 8, Math.max(sideHeight(false), sideHeight(true)));
    }

    int arrowY(boolean special) {
        return TOP + (contentHeight() - (special ? 42 : 18)) / 2;
    }

    Position special() {
        return new Position(79, arrowY(true) + 24);
    }

    int cardHeight() {
        return contentHeight() + 8;
    }

    int infoY() {
        return CARD_Y + cardHeight() + 3;
    }

    Position slot(boolean output, boolean fluid, int index) {
        int items = output ? outputItems : inputItems;
        int count = fluid ? output ? outputFluids : inputFluids : items;
        int top = TOP + (contentHeight() - sideHeight(output)) / 2;
        if (fluid) top += itemRows(output) * 18 + (items > 0 ? 4 : 0);
        int columnsPerRow = !output && !fluid && squareInputs ? 2 : 3;
        int columns = Math.min(columnsPerRow, count - index / columnsPerRow * columnsPerRow);
        int x = output ? ARROW_X + 26 : ARROW_X - 6 - columns * 18;
        return new Position(x + index % columnsPerRow * 18, top + index / columnsPerRow * 18);
    }

    static Position fluidTexture(boolean output, int index) {
        return new Position(output ? 106 + index % 3 * 18 : 52 - index % 3 * 18, 62 - index / 3 * 18);
    }

    static Position itemTexture(boolean output, int count, int fluids, int index) {
        int x, y;
        if (count <= 3) {
            x = output ? 107 + index * 18 : 71 - count * 18 + index * 18;
            y = fluids > 6 ? 7 : 25;
        } else if (count == 4) {
            x = (output ? 107 : 35) + index % 2 * 18;
            y = (fluids > 3 ? 7 : 16) + index / 2 * 18;
        } else if (count <= 6) {
            x = (output ? 107 : count == 5 && index >= 3 ? 35 : 17) + index % 3 * 18;
            y = (fluids > 3 ? 7 : 16) + index / 3 * 18;
        } else {
            int inset = count >= 10 && count < 12 && index >= 9 ? (12 - count) * 18 : 0;
            x = (output ? 107 : 17) + inset + index % 3 * 18;
            y = 7 + index / 3 * 18;
        }
        return new Position(x - 1, y - 1);
    }
}
