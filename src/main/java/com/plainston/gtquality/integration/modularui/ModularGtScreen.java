package com.plainston.gtquality.integration.modularui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;

import com.cleanroommc.modularui.api.IMuiScreen;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.core.mixins.early.minecraft.GuiContainerAccessor;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.widgets.layout.Flow;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.data.LH;
import gregapi.gui.ContainerClient;
import gregapi.gui.ContainerCommon;
import gregapi.gui.ContainerCommonBasicMachine;
import gregapi.gui.ContainerCommonChest;
import gregapi.gui.ContainerCommonDefault;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;

/** Replaces a GT6 container screen with a ModularUI2 panel while keeping GT6's container and slot logic. */
@SideOnly(Side.CLIENT)
public final class ModularGtScreen extends ContainerClient implements IMuiScreen {

    private static final String SCREEN_NAME = "gt6_container";

    private final ModularScreen ui;
    private final Facade facade = new Facade();
    private final GtPanelWidget panelWidget;
    private final ResourceLocation texture;
    private final GtMachineProgress.FrameSupplier progressSupplier;
    private boolean constructed;

    public ModularGtScreen(ContainerClient original) {
        super(original.mContainer, "gregtech:textures/gui/void.png");
        mBackground = original.mBackground;
        mNEI = original.mNEI;
        texture = original.mBackground;
        ContainerCommon container = original.mContainer;
        int slotCount = container.inventorySlots.size();
        int[] originalX = new int[slotCount];
        int[] originalY = new int[slotCount];
        for (int i = 0; i < slotCount; i++) {
            Slot slot = (Slot) container.inventorySlots.get(i);
            originalX[i] = slot.xDisplayPosition;
            originalY[i] = slot.yDisplayPosition;
        }

        List<GtPanelWidget.SlotView> views = new ArrayList<>(slotCount);
        String title;
        int width, height;
        MultiTileEntityBasicMachine machine = null;
        GtMachineLayout machineLayout = null;
        if (container instanceof ContainerCommonBasicMachine
            && container.mTileEntity instanceof MultiTileEntityBasicMachine basicMachine) {
            machine = basicMachine;
            gregapi.recipes.Recipe.RecipeMap recipes = machine.mRecipes;
            boolean special = false;
            for (int i = 0; i < slotCount; i++) {
                Slot slot = (Slot) container.inventorySlots.get(i);
                if (!(slot.inventory instanceof InventoryPlayer)
                    && slot.getSlotIndex() == recipes.mInputItemsCount + recipes.mOutputItemsCount) {
                    special = true;
                    break;
                }
            }
            machineLayout = new GtMachineLayout(
                recipes.mInputItemsCount,
                recipes.mOutputItemsCount,
                recipes.mInputFluidCount,
                recipes.mOutputFluidCount,
                special);
            width = GtMachineLayout.WIDTH;
            height = machineLayout.height();
            for (int i = 0; i < slotCount; i++) {
                Slot slot = (Slot) container.inventorySlots.get(i);
                boolean player = slot.inventory instanceof InventoryPlayer;
                GtMachineLayout.Position position = player
                    ? new GtMachineLayout.Position(
                        machineLayout.playerX(slot.getSlotIndex()),
                        machineLayout.playerY(slot.getSlotIndex()))
                    : machineLayout.position(slot.getSlotIndex());
                slot.xDisplayPosition = position.x() + 1;
                slot.yDisplayPosition = position.y() + 1;
                views.add(new GtPanelWidget.SlotView(slot, position.x(), position.y(), 0, 0, false));
            }
            title = container.mTileEntity.hasCustomInventoryNameGUI() ? container.mTileEntity.getInventoryNameGUI()
                : LH.get(recipes.mNameInternal);
        } else if (container.getClass() == ContainerCommonChest.class
            || container.getClass() == ContainerCommonDefault.class) {
                int storageCount = 0, columns = 0, firstRowY = Integer.MIN_VALUE;
                for (int i = 0; i < slotCount; i++) {
                    Slot slot = (Slot) container.inventorySlots.get(i);
                    if (slot.inventory instanceof InventoryPlayer) continue;
                    storageCount++;
                    if (firstRowY == Integer.MIN_VALUE) firstRowY = originalY[i];
                    if (originalY[i] == firstRowY) columns++;
                }
                GtStorageLayout layout = new GtStorageLayout(storageCount, Math.max(1, columns));
                width = GtStorageLayout.WIDTH;
                height = layout.height();
                int storageIndex = 0;
                for (int i = 0; i < slotCount; i++) {
                    Slot slot = (Slot) container.inventorySlots.get(i);
                    boolean player = slot.inventory instanceof InventoryPlayer;
                    int index = player ? slot.getSlotIndex() : storageIndex++;
                    int x = player ? layout.playerX(index) : layout.storageX(index);
                    int y = player ? layout.playerY(index) : layout.storageY(index);
                    slot.xDisplayPosition = x + 1;
                    slot.yDisplayPosition = y + 1;
                    views.add(new GtPanelWidget.SlotView(slot, x, y, 0, 0, false));
                }
                title = container.mTileEntity.getInventoryNameGUI();
            } else {
                List<GtFixedInventoryLayout.Position> sources = new ArrayList<>(slotCount);
                for (int i = 0; i < slotCount; i++) {
                    sources.add(new GtFixedInventoryLayout.Position(originalX[i] - 1, originalY[i] - 1));
                }
                GtFixedInventoryLayout layout = new GtFixedInventoryLayout(sources);
                width = GtFixedInventoryLayout.WIDTH;
                height = layout.height();
                for (int i = 0; i < slotCount; i++) {
                    Slot slot = (Slot) container.inventorySlots.get(i);
                    GtFixedInventoryLayout.Position position = layout.position(i);
                    slot.xDisplayPosition = position.x() + 1;
                    slot.yDisplayPosition = position.y() + 1;
                    views.add(
                        new GtPanelWidget.SlotView(
                            slot,
                            position.x(),
                            position.y(),
                            originalX[i] - 1,
                            originalY[i] - 1,
                            !(slot.inventory instanceof InventoryPlayer)));
                }
                title = container.mTileEntity.getInventoryNameGUI();
            }
        xSize = width;
        ySize = height;
        MultiTileEntityBasicMachine progressMachine = machine;
        progressSupplier = progressMachine == null || machineLayout == null ? null
            : () -> GtMachineProgress.frame(
                ((ContainerCommonBasicMachine) container).mProgressBar,
                progressMachine.mRecipes.mProgressBarDirection,
                Byte.toUnsignedInt(progressMachine.mRecipes.mProgressBarAmount));
        panelWidget = new GtPanelWidget(this, views, progressSupplier, machineLayout);
        ModularPanel panel = new ModularPanel(SCREEN_NAME).size(width, height)
            .background(Gt5uTextures.BACKGROUND);
        panel.child(
            panelWidget.pos(0, 0)
                .size(width, height));
        if (title != null && !title.isEmpty()) panel.child(createTitleTab(title, width));
        ui = new ModularScreen("gtquality", panel);
        UISettings settings = new UISettings();
        settings.getRecipeViewerSettings()
            .enable();
        ui.getContext()
            .setSettings(settings);
        ui.construct(this);
        constructed = true;
    }

    private static Flow createTitleTab(String title, int panelWidth) {
        Minecraft mc = Minecraft.getMinecraft();
        int borderRadius = 5;
        int maxWidth = Math.max(1, panelWidth - borderRadius * 2);
        int titleWidth = mc.fontRenderer.getStringWidth(title);
        int textWidth = Math.min(maxWidth, titleWidth);
        int rows = Math.max(1, (int) Math.ceil((double) titleWidth / maxWidth));
        int textHeight = mc.fontRenderer.FONT_HEIGHT * rows;
        Flow tab = Flow.row()
            .coverChildren()
            .bottomRel(1)
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .padding(5, 5, 5, 1)
            .background(Gt5uTextures.TITLE_TAB);
        tab.child(
            IKey.str(title)
                .asWidget()
                .size(textWidth, textHeight)
                .color(0x404040)
                .shadow(false));
        return tab;
    }

    ResourceLocation texture() {
        return texture;
    }

    @Override
    public ModularScreen getScreen() {
        return ui;
    }

    @Override
    public GuiScreen getGuiScreen() {
        return constructed ? this : facade;
    }

    @Override
    public boolean isGuiContainer() {
        return false;
    }

    @Override
    public void drawWorldBackground(int tint) {
        handleDrawBackground(tint, super::drawWorldBackground);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {}

    @Override
    public void initGui() {
        super.initGui();
        facade.setSize(width, height);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        updateHoveredSlot(mouseX, mouseY);
        if (button == 0 && panelWidget.isOverProgress(mouseX - guiLeft, mouseY - guiTop) && openRecipes()) {
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        updateHoveredSlot(mouseX, mouseY);
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
        updateHoveredSlot(mouseX, mouseY);
        super.mouseMovedOrUp(mouseX, mouseY, state);
    }

    private void updateHoveredSlot(int mouseX, int mouseY) {
        ((GuiContainerAccessor) (Object) this).setHoveredSlot(panelWidget.slotAt(mouseX - guiLeft, mouseY - guiTop));
    }

    private boolean openRecipes() {
        if (mNEI == null || mNEI.isEmpty() || !Loader.isModLoaded("NotEnoughItems")) return false;
        try {
            return codechicken.nei.recipe.GuiCraftingRecipe.openRecipeGui(mNEI);
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SideOnly(Side.CLIENT)
    private static final class Facade extends GuiScreen {

        void setSize(int width, int height) {
            this.mc = net.minecraft.client.Minecraft.getMinecraft();
            this.fontRendererObj = this.mc.fontRenderer;
            this.width = width;
            this.height = height;
        }
    }
}
