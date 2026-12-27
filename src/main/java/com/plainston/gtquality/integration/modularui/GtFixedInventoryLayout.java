package com.plainston.gtquality.integration.modularui;

import java.util.List;

import com.github.bsideup.jabel.Desugar;

/** Snapshot by menu order: distinct crafting controls can share the same inventory index. */
@Desugar
public record GtFixedInventoryLayout(List<Position> sources) {

    public static final int WIDTH = 176, MIN_HEIGHT = 166, TITLE_HEIGHT = 0;

    @Desugar
    public record Position(int x, int y) {}

    public Position position(int menuIndex) {
        Position source = sources.get(menuIndex);
        return new Position(source.x(), source.y() + TITLE_HEIGHT);
    }

    public int height() {
        int contentHeight = sources.stream()
            .mapToInt(Position::y)
            .max()
            .orElse(0) + TITLE_HEIGHT
            + 18
            + 7;
        return Math.max(MIN_HEIGHT, contentHeight);
    }
}
