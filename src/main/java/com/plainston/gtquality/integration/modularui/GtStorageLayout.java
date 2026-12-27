package com.plainston.gtquality.integration.modularui;

import com.github.bsideup.jabel.Desugar;

/** Coordinates are slot borders; vanilla Slot coordinates refer to the item one pixel inside. */
@Desugar
public record GtStorageLayout(int slots, int columns) {

    public static final int WIDTH = 176, MIN_HEIGHT = 166, PITCH = 18, PANEL_Y = 0, STORAGE_Y = PANEL_Y + 7;

    private static final int INVENTORY_BLOCK_HEIGHT = 3 * PITCH + 4 + PITCH;
    private static final int INVENTORY_GAP = 4;
    private static final int BOTTOM_MARGIN = 7;

    int rows() {
        return (slots + columns - 1) / columns;
    }

    private int rawInventoryY() {
        return STORAGE_Y + rows() * PITCH + INVENTORY_GAP;
    }

    private int rawHeight() {
        return rawInventoryY() + INVENTORY_BLOCK_HEIGHT + BOTTOM_MARGIN;
    }

    int storageTop() {
        if (rawHeight() >= MIN_HEIGHT) return STORAGE_Y;
        int inventoryY = MIN_HEIGHT - BOTTOM_MARGIN - INVENTORY_BLOCK_HEIGHT;
        int available = inventoryY - INVENTORY_GAP - STORAGE_Y;
        return STORAGE_Y + Math.max(0, (available - rows() * PITCH) / 2);
    }

    int inventoryY() {
        if (rawHeight() >= MIN_HEIGHT) return rawInventoryY();
        return MIN_HEIGHT - BOTTOM_MARGIN - INVENTORY_BLOCK_HEIGHT;
    }

    int height() {
        return Math.max(MIN_HEIGHT, rawHeight());
    }

    int storageX(int index) {
        int rowStart = index / columns * columns;
        int rowSlots = Math.min(columns, slots - rowStart);
        return (WIDTH - rowSlots * PITCH) / 2 + (index - rowStart) * PITCH;
    }

    int storageY(int index) {
        return storageTop() + index / columns * PITCH;
    }

    int playerX(int inventoryIndex) {
        return 7 + inventoryIndex % 9 * PITCH;
    }

    int playerY(int inventoryIndex) {
        return inventoryIndex < 9 ? inventoryY() + 3 * PITCH + 4 : inventoryY() + (inventoryIndex / 9 - 1) * PITCH;
    }
}
