package com.plainston.gtquality.integration.bogosorter;

import com.github.bsideup.jabel.Desugar;

/** Places BogoSorter's two 10x10 buttons around an anchored point, matching its ButtonPos.applyPos. */
@Desugar
record BogoSortButtonLayout(int sortX, int sortY, int settingsX, int settingsY) {

    static BogoSortButtonLayout compute(int x, int y, int size, boolean horizontal, boolean top, boolean left) {
        int sortX = left ? x : (horizontal ? x - size - size : x - size);
        int sortY = top ? y : (horizontal ? y - size : y - size - size);
        int settingsX = horizontal ? sortX + size : sortX;
        int settingsY = horizontal ? sortY : sortY + size;
        return new BogoSortButtonLayout(sortX, sortY, settingsX, settingsY);
    }
}
