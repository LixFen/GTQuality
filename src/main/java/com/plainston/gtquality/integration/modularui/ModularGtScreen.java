package com.plainston.gtquality.integration.modularui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;

import com.cleanroommc.modularui.api.IMuiScreen;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.core.mixins.early.minecraft.GuiContainerAccessor;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.StringValue;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;
import com.plainston.gtquality.GTQuality;
import com.plainston.gtquality.fluid.CreativeTank;
import com.plainston.gtquality.fluid.CreativeTankContainer;
import com.plainston.gtquality.fluid.CreativeTankPackets;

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
public final class ModularGtScreen extends ContainerClient implements IMuiScreen {

    private static final String SCREEN_NAME = "gt6_container";
    private static final int TOOL_COLUMN_X = -21;
    private static final int TOOL_COLUMN_Y = 8;
    private static final int TOOL_SPACING = 19;
    private static final int SIDE_POPUP_SIZE = 54;

    private final ModularScreen ui;
    private final Facade facade = new Facade();
    private final GtPanelWidget panelWidget;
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
        panelWidget = new GtPanelWidget(this, views, progressSupplier, machineLayout);
        ModularPanel panel = new ModularPanel(SCREEN_NAME).size(width, height)
            .background(Gt5uTextures.BACKGROUND);
        panel.child(
            panelWidget.pos(0, 0)
                .size(width, height));
        if (title != null && !title.isEmpty()) panel.child(createTitleTab(title, width));
        if (container instanceof CreativeTankContainer creativeContainer
            && creativeContainer.mTileEntity instanceof CreativeTank tank) {
            addCreativeTankWidgets(panel, creativeContainer, tank);
        }
        if (toolTile != null) addToolWidgets(panel, width, height);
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

    private void addCreativeTankWidgets(ModularPanel panel, CreativeTankContainer container, CreativeTank tank) {
        panel.child(
            new GtCreativeTankFluidWidget(container).pos(7, 19)
                .size(18, 18));
        panel.child(IKey.dynamic(() -> {
            FluidStack fluid = container.fluid;
            String name = fluid == null ? StatCollector.translateToLocal("gtquality.creative_tank.empty")
                : fluid.getLocalizedName();
            return Minecraft.getMinecraft().fontRenderer.trimStringToWidth(name, 114);
        })
            .asWidget()
            .pos(29, 25)
            .size(114, 10)
            .color(0x404040)
            .shadow(false));

        ButtonWidget<?> clear = new ButtonWidget<>().overlay(IKey.str("X"))
            .onMousePressed(button -> {
                if (button == 0 || button == 1) {
                    sendCreativeTank(container, 3, 0, null);
                    return true;
                }
                return false;
            });
        panel.child(
            clear.pos(147, 18)
                .size(21, 20));

        ButtonWidget<?> automatic = new ButtonWidget<>()
            .overlay(
                IKey.dynamic(
                    () -> StatCollector.translateToLocal("gtquality.creative_tank.automatic") + ": "
                        + StatCollector.translateToLocal(
                            tank.autoOutput ? "gtquality.creative_tank.on" : "gtquality.creative_tank.off")))
            .onMousePressed(button -> {
                if (button == 0 || button == 1) {
                    sendCreativeTank(container, 2, 0, null);
                    return true;
                }
                return false;
            });
        panel.child(
            automatic.pos(8, 42)
                .size(160, 20));

        TextFieldWidget rate = new TextFieldWidget().pos(8, 65)
            .size(88, 16)
            .setMaxLength(10)
            .setPattern(Pattern.compile("[0-9]*"))
            .acceptsExpressions(false)
            .value(new StringValue.Dynamic(() -> Integer.toString(tank.outputRate), value -> {}));

        ButtonWidget<?> apply = new ButtonWidget<>()
            .overlay(IKey.str(StatCollector.translateToLocal("gtquality.creative_tank.apply")))
            .onMousePressed(button -> {
                if (button != 0 && button != 1) return false;
                try {
                    int value = Integer.parseInt(rate.getText());
                    if (value >= 0) {
                        sendCreativeTank(container, 1, value, null);
                        ui.getContext()
                            .removeFocus();
                    }
                } catch (NumberFormatException ignored) {
                    rate.setText(Integer.toString(tank.outputRate));
                    ui.getContext()
                        .removeFocus();
                }
                return true;
            });
        panel.child(rate);
        panel.child(
            apply.pos(102, 63)
                .size(66, 20));
    }

    private static void sendCreativeTank(CreativeTankContainer container, int action, int value, FluidStack fluid) {
        GTQuality.NETWORK.sendToServer(new CreativeTankPackets.Configure(container.windowId, action, value, fluid));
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
        int flags = sideRoles[worldSide];
        if ("auto_inputs".equals(id)) {
            return (flags & (GtSideRoles.ITEM_AUTO_IN | GtSideRoles.FLUID_AUTO_IN)) != 0;
        }
        if ("auto_outputs".equals(id)) {
            return (flags & (GtSideRoles.ITEM_AUTO_OUT | GtSideRoles.FLUID_AUTO_OUT)) != 0;
        }
        return false;
    }

    String sideActionHint(int relativeSide) {
        if (pendingAction == null) return null;
        if (isSideBlocked(relativeSide)) return StatCollector.translateToLocal("gtquality.tool.side.unavailable");
        if (("auto_inputs".equals(pendingAction.id()) || "auto_outputs".equals(pendingAction.id()))
            && !sideMatchesAction(relativeSide)) {
            return StatCollector.translateToLocal("gtquality.tool.side.no_auto");
        }
        return null;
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
        if (sidePopupOpen) {
            int localX = mouseX - guiLeft, localY = mouseY - guiTop;
            boolean inPopup = localX >= popupX && localX < popupX + SIDE_POPUP_SIZE
                && localY >= popupY
                && localY < popupY + SIDE_POPUP_SIZE;
            if (!inPopup) closeSidePopup();
        }
        if ((button == 0 || button == 1) && panelWidget.isOverProgress(mouseX - guiLeft, mouseY - guiTop)
            && openRecipes(button)) {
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

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (panelWidget != null) {
            ((GuiContainerAccessor) (Object) this).setHoveredSlot(panelWidget.hoveredSlot());
        }
        super.keyTyped(typedChar, keyCode);
    }

    private void updateHoveredSlot(int mouseX, int mouseY) {
        ((GuiContainerAccessor) (Object) this).setHoveredSlot(panelWidget.slotAt(mouseX - guiLeft, mouseY - guiTop));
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
