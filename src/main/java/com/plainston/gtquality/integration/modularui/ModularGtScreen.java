package com.plainston.gtquality.integration.modularui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.IMuiScreen;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.core.mixins.early.minecraft.GuiContainerAccessor;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.plainston.gtquality.GTQuality;
import com.plainston.gtquality.fluid.CreativeTank;
import com.plainston.gtquality.fluid.CreativeTankContainer;
import com.plainston.gtquality.fluid.GuiFluidInteractionClient;
import com.plainston.gtquality.integration.bogosorter.BogoSorterBridge;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregapi.data.CS;
import gregapi.data.LH;
import gregapi.gui.ContainerClient;
import gregapi.gui.ContainerCommon;
import gregapi.gui.ContainerCommonBasicMachine;
import gregapi.gui.ContainerCommonChest;
import gregapi.gui.ContainerCommonDefault;
import gregapi.tileentity.base.TileEntityBase06Covers;
import gregapi.tileentity.base.TileEntityBase09FacingSingle;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;
import gregapi.tileentity.tools.MultiTileEntityAdvancedCraftingTable;
import gregtech.tileentity.tools.MultiTileEntityBumbliary;
import gregtech.tileentity.tools.MultiTileEntityBumbliaryAdvanced;

/** Replaces a GT6 container screen with a ModularUI2 panel while keeping GT6's container and slot logic. */
@SideOnly(Side.CLIENT)
public class ModularGtScreen extends ContainerClient implements IMuiScreen {

    private static final String SCREEN_NAME = "gt6_container";
    private static final int TOOL_COLUMN_X = -21;
    private static final int TOOL_COLUMN_Y = 8;
    private static final int TOOL_SPACING = 19;
    private static final int SIDE_POPUP_SIZE = 54;

    private final ModularScreen ui;
    private final Facade facade = new Facade();
    private final ResourceLocation texture;
    private final GtMachineProgress.FrameSupplier progressSupplier;
    private final MultiTileEntityBasicMachine basicMachine;
    private final TileEntityBase06Covers toolTile;
    private GtToolResultWidget resultWidget;
    private ParentWidget<?> sidePopup;
    private GtToolAction pendingAction;
    private int[] sideRoles;
    private int validSidesMask;
    private byte facingSide = CS.SIDE_UP;
    private boolean pendingSneaking;
    private boolean sidePopupOpen;
    private int popupX;
    private int popupY;
    private boolean consumedShiftClick;
    private boolean constructed;

    // NEI keys overlay handlers by the exact GUI class.
    public static final class CraftingTable extends ModularGtScreen {

        CraftingTable(ContainerClient original) {
            super(original);
        }
    }

    ModularGtScreen(ContainerClient original) {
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
                views.add(GtPanelWidget.SlotView.fromOriginal(slot, position.x(), position.y(), texture));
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
                    views.add(GtPanelWidget.SlotView.fromOriginal(slot, x, y, texture));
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
                    views.add(GtPanelWidget.SlotView.fromOriginal(slot, position.x(), position.y(), texture));
                }
                title = container.mTileEntity.getInventoryNameGUI();
                if (container instanceof CreativeTankContainer) {
                    title = StatCollector.translateToLocal("gtquality.creative_tank.name");
                }
            }
        basicMachine = machine;
        toolTile = container.mTileEntity instanceof TileEntityBase06Covers covers ? covers : null;
        sideRoles = machine == null ? null : GtSideRoles.compute(machine);
        validSidesMask = GtSideRoles.validSidesMask(machine);
        if (machine != null) facingSide = validSide(machine.mFacing);
        else if (toolTile instanceof TileEntityBase09FacingSingle facing) facingSide = validSide(facing.mFacing);
        else facingSide = CS.SIDE_NORTH;
        if ((mNEI == null || mNEI.isEmpty()) && machine != null && machine.mRecipes != null) {
            mNEI = machine.mRecipes.mNameNEI;
        }
        xSize = width;
        ySize = height;
        MultiTileEntityBasicMachine progressMachine = machine;
        progressSupplier = progressMachine == null || machineLayout == null ? null
            : () -> GtMachineProgress.frame(
                ((ContainerCommonBasicMachine) container).mProgressBar,
                progressMachine.mRecipes.mProgressBarDirection,
                Byte.toUnsignedInt(progressMachine.mRecipes.mProgressBarAmount));
        ModularPanel panel = new ModularPanel(SCREEN_NAME).size(width, height)
            .background(Gt5uTextures.BACKGROUND);
        panel.child(
            new GtPanelWidget(this, views, progressSupplier, machineLayout).pos(0, 0)
                .size(width, height));
        for (GtPanelWidget.SlotView view : views) panel.child(new GtSlotWidget(view));
        if (title != null && !title.isEmpty()) panel.child(createTitleTab(title, width));
        if (container instanceof CreativeTankContainer creativeContainer
            && creativeContainer.mTileEntity instanceof CreativeTank tank) {
            GtCreativeTankPanel.addWidgets(panel, creativeContainer, tank);
        }
        if (toolTile != null) addToolWidgets(panel, width, height);
        ui = new ModularScreen("gtquality", panel);
        UISettings settings = new UISettings();
        settings.getRecipeViewerSettings()
            .enable();
        ui.getContext()
            .setSettings(settings);
        GtSlotWidget.constructWithSlotPositions(views, originalX, originalY, () -> {
            BogoSorterBridge.addSortButtons(this, panel, container);
            ui.construct(this);
            constructed = true;
        });
    }

    private static Flow createTitleTab(String title, int panelWidth) {
        Minecraft mc = Minecraft.getMinecraft();
        int borderRadius = 5;
        int maxWidth = Math.max(1, panelWidth - borderRadius * 2);
        int textWidth = Math.min(maxWidth, mc.fontRenderer.getStringWidth(title));
        Flow tab = Flow.row()
            .coverChildren()
            .bottomRel(1)
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .padding(5, 5, 5, 1)
            .background(Gt5uTextures.TITLE_TAB);
        tab.child(
            IKey.str(title)
                .asWidget()
                .width(textWidth)
                .maxWidth(maxWidth)
                .color(0x404040)
                .shadow(false));
        return tab;
    }

    private void addToolWidgets(ModularPanel panel, int panelWidth, int panelHeight) {
        List<GtToolAction> actions = GtGuiToolActions.build(toolTile);
        if (actions.isEmpty()) return;
        int y = TOOL_COLUMN_Y;
        for (GtToolAction action : actions) {
            panel.child(
                new GtToolActionButton(this, action, y).pos(TOOL_COLUMN_X, y)
                    .size(18, 18));
            y += TOOL_SPACING;
        }

        popupX = TOOL_COLUMN_X - 18;
        popupY = TOOL_COLUMN_Y - 18;
        ParentWidget<?> popup = new ParentWidget<>();
        popup.pos(popupX, popupY);
        popup.size(SIDE_POPUP_SIZE, SIDE_POPUP_SIZE);
        addSideChoice(popup, GtSideRoles.REL_BACK, 0, 0);
        addSideChoice(popup, GtSideRoles.REL_UP, 1, 0);
        addSideChoice(popup, GtSideRoles.REL_LEFT, 0, 1);
        addSideChoice(popup, GtSideRoles.REL_RIGHT, 2, 1);
        addSideChoice(popup, GtSideRoles.REL_DOWN, 1, 2);
        addSideChoice(popup, GtSideRoles.REL_FRONT, 2, 2);
        popup.setEnabled(false);
        sidePopup = popup;
        panel.child(popup);

        resultWidget = new GtToolResultWidget();
        resultWidget.pos(0, 0);
        resultWidget.size(panelWidth, panelHeight);
        resultWidget.setEnabled(false);
        panel.child(resultWidget);
    }

    private void addSideChoice(ParentWidget<?> popup, int relativeSide, int col, int row) {
        popup.child(
            new GtSideButtonWidget(this, relativeSide).pos(col * 18, row * 18)
                .size(18, 18));
    }

    private static byte validSide(byte side) {
        return side >= CS.SIDE_DOWN && side <= CS.SIDE_EAST ? side : CS.SIDE_UP;
    }

    private int sideAtRelative(int relative) {
        return GtSideRoles.worldSide(facingSide, relative);
    }

    static String sideName(int side) {
        return side >= 0 && side < LH.FACES.length ? LH.get(LH.FACES[side], "Unknown") : "Unknown";
    }

    static String sideShort(int side) {
        switch (side) {
            case CS.SIDE_DOWN:
                return "D";
            case CS.SIDE_UP:
                return "U";
            case CS.SIDE_NORTH:
                return "N";
            case CS.SIDE_SOUTH:
                return "S";
            case CS.SIDE_WEST:
                return "W";
            case CS.SIDE_EAST:
                return "E";
            default:
                return "?";
        }
    }

    void onToolActionPressed(GtToolAction action, int buttonY) {
        if (action == null || findUsableTool(action.toolType()) == null) return;
        boolean sneaking = GuiScreen.isShiftKeyDown();
        if (sidePopupOpen && action.equals(pendingAction)) {
            closeSidePopup();
            return;
        }
        if (action.requiresSide()) {
            openSidePopup(action, buttonY, sneaking);
            return;
        }
        closeSidePopup();
        invokeTool(action, CS.SIDE_ANY, sneaking);
    }

    private void openSidePopup(GtToolAction action, int buttonY, boolean sneaking) {
        if (sidePopup == null) return;
        pendingAction = action;
        pendingSneaking = sneaking;
        sidePopupOpen = true;
        popupX = TOOL_COLUMN_X - 18;
        popupY = buttonY - 18;
        sidePopup.pos(popupX, popupY);
        sidePopup.scheduleResize();
        sidePopup.setEnabled(true);
        if (basicMachine != null) requestSideInfo();
    }

    private void closeSidePopup() {
        sidePopupOpen = false;
        pendingAction = null;
        pendingSneaking = false;
        if (sidePopup != null) sidePopup.setEnabled(false);
    }

    private void requestSideInfo() {
        if (mContainer == null) return;
        GTQuality.NETWORK.sendToServer(new ModularToolPackets.RequestSideInfo(mContainer.windowId));
    }

    boolean chooseSide(int relativeSide) {
        if (!sidePopupOpen || pendingAction == null || isSideBlocked(relativeSide)) return false;
        int worldSide = sideAtRelative(relativeSide);
        if (worldSide < 0 || worldSide > 5) return false;
        GtToolAction action = pendingAction;
        boolean sneaking = pendingSneaking;
        closeSidePopup();
        if (findUsableTool(action.toolType()) == null) return false;
        invokeTool(action, (byte) worldSide, sneaking);
        return true;
    }

    ItemStack findUsableTool(String toolType) {
        Minecraft mc = Minecraft.getMinecraft();
        return mc == null || mc.thePlayer == null ? null : GtToolSupport.findUsable(mc.thePlayer, toolType);
    }

    private void invokeTool(GtToolAction action, byte side, boolean sneaking) {
        if (mContainer == null || action == null) return;
        if (findUsableTool(action.toolType()) == null) return;
        GTQuality.NETWORK
            .sendToServer(new ModularToolPackets.Invoke(mContainer.windowId, action.toolType(), side, sneaking));
    }

    void updateSideInfo(int window, int[] roles, int validMask) {
        if (mContainer == null || mContainer.windowId != window || roles == null || roles.length < 6) return;
        int[] copy = new int[6];
        System.arraycopy(roles, 0, copy, 0, 6);
        sideRoles = copy;
        validSidesMask = validMask & 0x3F;
        for (int side = 0; side < 6; side++) {
            if ((copy[side] & GtSideRoles.FACING) != 0) {
                facingSide = (byte) side;
                break;
            }
        }
    }

    String sideTitle(int relativeSide) {
        return StatCollector.translateToLocalFormatted(
            "gtquality.tool.side.title",
            relativeName(relativeSide),
            sideName(sideAtRelative(relativeSide)));
    }

    String relativeName(int relativeSide) {
        switch (relativeSide) {
            case GtSideRoles.REL_FRONT:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_front");
            case GtSideRoles.REL_BACK:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_back");
            case GtSideRoles.REL_LEFT:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_left");
            case GtSideRoles.REL_RIGHT:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_right");
            case GtSideRoles.REL_UP:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_up");
            case GtSideRoles.REL_DOWN:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_down");
            default:
                return "?";
        }
    }

    String relativeShort(int relativeSide) {
        switch (relativeSide) {
            case GtSideRoles.REL_FRONT:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_short_front");
            case GtSideRoles.REL_BACK:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_short_back");
            case GtSideRoles.REL_LEFT:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_short_left");
            case GtSideRoles.REL_RIGHT:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_short_right");
            case GtSideRoles.REL_UP:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_short_up");
            case GtSideRoles.REL_DOWN:
                return StatCollector.translateToLocal("gtquality.tool.side.rel_short_down");
            default:
                return "?";
        }
    }

    List<String> sideDescription(int relativeSide) {
        int worldSide = sideAtRelative(relativeSide);
        if (worldSide < 0 || worldSide > 5) {
            return Collections.singletonList(StatCollector.translateToLocal("gtquality.tool.side.empty"));
        }
        int[] roles = sideRoles;
        if (roles != null && worldSide < roles.length) return GtSideRoles.describe(roles[worldSide]);
        if (toolTile instanceof MultiTileEntityAdvancedCraftingTable && pendingAction != null) {
            boolean top = CS.SIDES_TOP[worldSide];
            if ("crafting_inputs".equals(pendingAction.id())) {
                return Collections.singletonList(
                    StatCollector.translateToLocal(
                        top ? "gtquality.tool.side.crafting_inputs_top" : "gtquality.tool.side.crafting_inputs_other"));
            }
            if ("crafting_filter".equals(pendingAction.id())) {
                return Collections.singletonList(
                    StatCollector.translateToLocal(
                        top ? "gtquality.tool.side.crafting_filter_top" : "gtquality.tool.side.crafting_filter_other"));
            }
        }
        if ((toolTile instanceof MultiTileEntityBumbliary || toolTile instanceof MultiTileEntityBumbliaryAdvanced)
            && pendingAction != null
            && "bumbliary_scoop".equals(pendingAction.id())) {
            return Collections.singletonList(
                StatCollector.translateToLocal(
                    CS.SIDES_TOP[worldSide] ? "gtquality.tool.side.bumbliary_scoop_top"
                        : "gtquality.tool.side.bumbliary_scoop_other"));
        }
        return Collections.singletonList(StatCollector.translateToLocal("gtquality.tool.side.empty"));
    }

    boolean isSideBlocked(int relativeSide) {
        if (pendingAction == null) return false;
        int worldSide = sideAtRelative(relativeSide);
        if (worldSide < 0 || worldSide > 5) return true;
        if ("facing".equals(pendingAction.id()) && validSidesMask != 0 && (validSidesMask & (1 << worldSide)) == 0) {
            return true;
        }
        if ("automation".equals(pendingAction.id())) return !sideMatchesAction(relativeSide);
        return "bumbliary_scoop".equals(pendingAction.id()) && !CS.SIDES_TOP[worldSide];
    }

    boolean sideMatchesAction(int relativeSide) {
        if (pendingAction == null) return false;
        int worldSide = sideAtRelative(relativeSide);
        if (worldSide < 0 || worldSide > 5) return false;
        String id = pendingAction.id();
        if ("facing".equals(id)) {
            return validSidesMask == 0 || (validSidesMask & (1 << worldSide)) != 0;
        }
        if ("crafting_inputs".equals(id) || "crafting_filter".equals(id)) return true;
        if ("bumbliary_scoop".equals(id)) return CS.SIDES_TOP[worldSide];
        if (sideRoles == null || worldSide >= sideRoles.length) return false;
        return "automation".equals(id) && GtSideRoles.hasAutomation(sideRoles[worldSide]);
    }

    String sideActionHint(int relativeSide) {
        if (pendingAction == null || !isSideBlocked(relativeSide)) return null;
        return StatCollector.translateToLocal(
            "automation".equals(pendingAction.id()) ? "gtquality.tool.side.no_auto"
                : "gtquality.tool.side.unavailable");
    }

    void showToolResult(int window, List<String> lines) {
        if (mContainer == null || mContainer.windowId != window || resultWidget == null) return;
        if (lines == null || lines.isEmpty()) {
            resultWidget.clear();
            return;
        }
        resultWidget.show(lines);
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
        // construct() casts GuiContainer.inventorySlots to ModularContainer. Expose the real
        // GT6 screen only after construct() returns so vanilla input still reaches it.
        return constructed ? this : facade;
    }

    @Override
    public boolean isGuiContainer() {
        // GT6 owns ContainerCommon. Keep ModularUI client-only and avoid ui.getContainer()/getSyncManager().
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

    // MUI 2.4.9 updates button state on input, but normally picks widgets at 60 Hz using render coordinates.
    @SuppressWarnings("deprecation")
    void refreshMouseTarget(int eventX, int eventY, int button) {
        GuiContainerAccessor gui = (GuiContainerAccessor) this;
        boolean drag = button == -1;
        if (drag && !gui.getDragSplitting() && gui.getClickedSlot() == null) return;
        ModularGuiContext context = ui.getContext();
        if (context.hasDraggable()) return;
        int x = eventX * width / mc.displayWidth;
        int y = height - eventY * height / mc.displayHeight - 1;
        context.updateState(x, y, context.getPartialTicks());
        // Avoid a full panel hit test on every high-polling-rate mouse move within the same slot.
        if (drag && context.getTopHovered() instanceof GtSlotWidget widget
            && widget.containsPointer(x - guiLeft, y - guiTop)) return;
        // MUI leaves the previous vanilla slot set when no widget is under the pointer.
        setHoveredSlot(null);
        ui.onFrameUpdate();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (sidePopupOpen) {
            int localX = mouseX - guiLeft, localY = mouseY - guiTop;
            boolean inPopup = localX >= popupX && localX < popupX + SIDE_POPUP_SIZE
                && localY >= popupY
                && localY < popupY + SIDE_POPUP_SIZE;
            if (!inPopup) closeSidePopup();
        }
        consumedShiftClick = basicMachine != null
            && GuiFluidInteractionClient.shiftClick(inventorySlots, mouseX - guiLeft, mouseY - guiTop, button);
        if (!consumedShiftClick) super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
        if (consumedShiftClick && (state == 0 || state == 1)) {
            consumedShiftClick = false;
            return;
        }
        super.mouseMovedOrUp(mouseX, mouseY, state);
    }

    boolean openRecipes(int button) {
        if ((button != 0 && button != 1) || mNEI == null || mNEI.isEmpty() || !Loader.isModLoaded("NotEnoughItems")) {
            return false;
        }
        try {
            if (button == 0) return codechicken.nei.recipe.GuiCraftingRecipe.openRecipeGui(mNEI);
            return codechicken.nei.recipe.GuiUsageRecipe.openRecipeGui(mNEI);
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
