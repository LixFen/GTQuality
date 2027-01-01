package com.plainston.gtquality.integration.wdmla;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

import com.gtnewhorizons.wdmla.api.accessor.BlockAccessor;
import com.gtnewhorizons.wdmla.api.provider.IBlockComponentProvider;
import com.gtnewhorizons.wdmla.api.provider.IServerDataProvider;
import com.gtnewhorizons.wdmla.api.ui.IComponent;
import com.gtnewhorizons.wdmla.api.ui.ITooltip;
import com.gtnewhorizons.wdmla.api.ui.MessageType;
import com.gtnewhorizons.wdmla.config.General;
import com.gtnewhorizons.wdmla.impl.ui.ThemeHelper;
import com.gtnewhorizons.wdmla.impl.ui.component.FluidComponent;
import com.gtnewhorizons.wdmla.impl.ui.component.HPanelComponent;
import com.gtnewhorizons.wdmla.impl.ui.component.ProgressComponent;
import com.gtnewhorizons.wdmla.impl.ui.component.TextComponent;
import com.gtnewhorizons.wdmla.impl.ui.component.VPanelComponent;
import com.gtnewhorizons.wdmla.impl.ui.drawable.FluidDrawable;
import com.gtnewhorizons.wdmla.impl.ui.sizer.Padding;
import com.gtnewhorizons.wdmla.impl.ui.style.ProgressStyle;
import com.gtnewhorizons.wdmla.impl.ui.style.TextStyle;

import gregapi.block.multitileentity.IMultiTileEntity;
import gregapi.block.multitileentity.MultiTileEntityRegistry;
import gregapi.code.TagData;
import gregapi.data.CS;
import gregapi.data.FM;
import gregapi.data.IL;
import gregapi.data.MT;
import gregapi.oredict.OreDictMaterial;
import gregapi.oredict.OreDictPrefix;
import gregapi.recipes.Recipe;
import gregapi.tileentity.base.TileEntityBase09FacingSingle;
import gregapi.tileentity.connectors.MultiTileEntityAxle;
import gregapi.tileentity.connectors.MultiTileEntityPipeFluid;
import gregapi.tileentity.connectors.MultiTileEntityWireElectric;
import gregapi.tileentity.machines.ITileEntityRunningActively;
import gregapi.tileentity.machines.ITileEntityRunningPassively;
import gregapi.tileentity.machines.ITileEntitySwitchableOnOff;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;
import gregapi.tileentity.multiblocks.IMultiBlockEnergy;
import gregapi.tileentity.multiblocks.IMultiBlockFluidHandler;
import gregapi.tileentity.multiblocks.IMultiBlockInventory;
import gregapi.tileentity.multiblocks.ITileEntityMultiBlockController;
import gregapi.tileentity.multiblocks.MultiTileEntityMultiBlockPart;
import gregapi.tileentity.multiblocks.TileEntityBase11MultiBlockConverter;
import gregapi.tileentity.tank.TileEntityBase08Barrel;
import gregapi.tileentity.tank.TileEntityBase08FluidContainer;
import gregtech.tileentity.energy.converters.MultiTileEntityBoilerTank;
import gregtech.tileentity.energy.converters.MultiTileEntityEngineSteam;
import gregtech.tileentity.energy.converters.MultiTileEntityTurbineSteam;
import gregtech.tileentity.energy.generators.MultiTileEntityGeneratorFluidBed;
import gregtech.tileentity.energy.generators.MultiTileEntityGeneratorLiquid;
import gregtech.tileentity.energy.generators.MultiTileEntityGeneratorSolid;
import gregtech.tileentity.energy.generators.MultiTileEntityMotorLiquid;
import gregtech.tileentity.energy.reactors.MultiTileEntityReactorCore;
import gregtech.tileentity.misc.MultiTileEntityFluidSpring;
import gregtech.tileentity.misc.MultiTileEntityRock;
import gregtech.tileentity.multiblocks.MultiTileEntityBedrockDrill;
import gregtech.tileentity.multiblocks.MultiTileEntityCokeOven;
import gregtech.tileentity.multiblocks.MultiTileEntityCrucible;
import gregtech.tileentity.multiblocks.MultiTileEntityCryoDistillationTower;
import gregtech.tileentity.multiblocks.MultiTileEntityDistillationTower;
import gregtech.tileentity.multiblocks.MultiTileEntityFermenter;
import gregtech.tileentity.multiblocks.MultiTileEntityFusionReactor;
import gregtech.tileentity.multiblocks.MultiTileEntityLargeBoiler;
import gregtech.tileentity.multiblocks.MultiTileEntityLargeHeatExchanger;
import gregtech.tileentity.multiblocks.MultiTileEntityLargeTurbineGas;
import gregtech.tileentity.multiblocks.MultiTileEntityLargeTurbineSteam;
import gregtech.tileentity.multiblocks.MultiTileEntityTank;
import gregtech.tileentity.plants.MultiTileEntityBush;
import gregtech.tileentity.tools.MultiTileEntityAnvil;
import gregtech.tileentity.tools.MultiTileEntityMixingBowl;
import gregtech.tileentity.tools.MultiTileEntityMold;
import gregtech.tileentity.tools.MultiTileEntitySiftingTable;
import gregtech.tileentity.tools.MultiTileEntitySmeltery;
import mcp.mobius.waila.overlay.DisplayUtil;

/** Modern WDMla presentation for the GT6WailaCompact machine details. */
public enum GT6WDMlaProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    INSTANCE;

    private static final ResourceLocation UID = new ResourceLocation("gtquality", "gt6_details");
    private static final String PARAMS = "gtquality.parameters";
    private static final String TARGET = "gtquality.target";
    private static final String READY = "gtquality.ready";
    private static final String RECIPE_ACTIVE = "gtquality.recipe.active";
    private static final String RECIPE_COMPLETED = "gtquality.recipe.completed";
    private static final String RECIPE_ITEM_OUTPUTS = "gtquality.recipe.item_outputs";
    private static final String RECIPE_FLUID_OUTPUTS = "gtquality.recipe.fluid_outputs";
    private static final String STATE_SUPPORTED = "gtquality.state.supported";
    private static final String STATE_ON = "gtquality.state.on";
    private static final String STATE_PASSIVE = "gtquality.state.passive";
    private static final String STATE_ACTIVE = "gtquality.state.active";
    private static final String PART_ITEM_INPUT_SIDES = "gtquality.part.item_input_sides";
    private static final String PART_ITEM_OUTPUT_SIDES = "gtquality.part.item_output_sides";
    private static final String PART_FLUID_INPUT_SIDES = "gtquality.part.fluid_input_sides";
    private static final String PART_FLUID_OUTPUT_SIDES = "gtquality.part.fluid_output_sides";
    private static final String PART_ENERGY_INPUT_TYPES = "gtquality.part.energy_input_types";
    private static final String PART_ENERGY_OUTPUT_TYPES = "gtquality.part.energy_output_types";
    private static final String PART_ITEM_AUTO_OUTPUT_SIDES = "gtquality.part.item_auto_output_sides";
    private static final String PART_ITEM_AUTO_OUTPUT_DISABLED_SIDES = "gtquality.part.item_auto_output_disabled_sides";
    private static final String PART_FLUID_AUTO_OUTPUT_SIDES = "gtquality.part.fluid_auto_output_sides";
    private static final String PART_FLUID_AUTO_OUTPUT_DISABLED_SIDES = "gtquality.part.fluid_auto_output_disabled_sides";
    private static final String PART_ENERGY_AUTO_OUTPUT_SIDES = "gtquality.part.energy_auto_output_sides";

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public boolean shouldRequestData(BlockAccessor accessor) {
        return hasDirectDetails(accessor.getTileEntity());
    }

    @Override
    public void appendServerData(NBTTagCompound data, BlockAccessor accessor) {
        TileEntity tile = accessor.getTileEntity();
        if (!hasDirectDetails(tile)) return;

        writeMachineData(tile, data);

        if (tile instanceof MultiTileEntityMultiBlockPart && data.hasKey("gt.target")) {
            int x = data.getInteger("gt.target.x");
            int y = data.getInteger("gt.target.y");
            int z = data.getInteger("gt.target.z");
            TileEntity target = accessor.getWorld()
                .getTileEntity(x, y, z);
            if (target != null && !(target instanceof MultiTileEntityMultiBlockPart) && isSupported(target)) {
                NBTTagCompound targetData = new NBTTagCompound();
                writeMachineData(target, targetData);
                data.setTag(TARGET, targetData);
            }
        }
    }

    private static void writeMachineData(TileEntity tile, NBTTagCompound data) {
        if (tile instanceof MultiTileEntityBasicMachine) {
            writeBasicMachineData((MultiTileEntityBasicMachine) tile, data);
        } else {
            writeLegacyHudData(tile, data);
        }
        writeHudParameters(data);

        if (tile instanceof MultiTileEntityBoilerTank) {
            data.setInteger("gt.boiler.pressure", ((MultiTileEntityBoilerTank) tile).getVisualData() & 31);
        }
        if (tile instanceof MultiTileEntityAxle) {
            data.setLong("gt.transfer.ru", ((MultiTileEntityAxle) tile).mTransferredLast);
        } else if (tile instanceof MultiTileEntityWireElectric) {
            data.setLong("gt.transfer.eu", ((MultiTileEntityWireElectric) tile).mWattageLast);
        } else if (tile instanceof TileEntityBase08FluidContainer) {
            data.setInteger("gtquality.capacity", ((TileEntityBase08FluidContainer) tile).mTank.getCapacity());
        } else if (tile instanceof TileEntityBase08Barrel) {
            data.setInteger("gtquality.capacity", ((TileEntityBase08Barrel) tile).mTank.getCapacity());
        } else if (tile instanceof MultiTileEntityTank) {
            data.setInteger("gtquality.capacity", ((MultiTileEntityTank) tile).mTank.getCapacity());
        }

        if (tile instanceof MultiTileEntitySmeltery) {
            data.setLong("gtquality.max_temperature", ((MultiTileEntitySmeltery) tile).getTemperatureMax((byte) 0));
        } else if (tile instanceof MultiTileEntityCrucible) {
            data.setLong("gtquality.max_temperature", ((MultiTileEntityCrucible) tile).getTemperatureMax((byte) 0));
        } else if (tile instanceof MultiTileEntityMold) {
            data.setLong("gtquality.max_temperature", ((MultiTileEntityMold) tile).getMoldMaxTemperature());
        }

        if (tile instanceof MultiTileEntityBasicMachine) {
            writeRecipeOutputs((MultiTileEntityBasicMachine) tile, data);
        }
        writeMachineState(tile, data);
        writeEnergyAverages(tile, data);
        if (tile instanceof MultiTileEntityMultiBlockPart) {
            writeMultiblockPartData((MultiTileEntityMultiBlockPart) tile, data);
        }
        data.setBoolean(READY, true);
    }

    private static void writeMultiblockPartData(MultiTileEntityMultiBlockPart part, NBTTagCompound data) {
        int mode = part.mMode;
        ITileEntityMultiBlockController target = part.getTarget(CS.T);
        if (target == null) return;
        TileEntity targetTile = (TileEntity) target;
        MultiTileEntityBasicMachine machine = targetTile instanceof MultiTileEntityBasicMachine
            ? (MultiTileEntityBasicMachine) targetTile
            : null;
        byte facing = CS.SIDE_ANY;
        if (targetTile instanceof TileEntityBase09FacingSingle) {
            // Multiblock controllers use bit 3 of direction data for the formed state.
            facing = (byte) (((TileEntityBase09FacingSingle) targetTile).getDirectionData() & 7);
        }

        int itemInputSides = 0;
        int itemOutputSides = 0;
        int fluidInputSides = 0;
        int fluidOutputSides = 0;
        int itemAutoOutputSides = 0;
        int itemAutoOutputDisabledSides = 0;
        int fluidAutoOutputSides = 0;
        int fluidAutoOutputDisabledSides = 0;

        if (target instanceof IMultiBlockInventory) {
            IMultiBlockInventory inventory = (IMultiBlockInventory) target;
            for (byte side = 0; side < 6; side++) {
                int[] slots = inventory.getAccessibleSlotsFromSide(part, side);
                if (slots == null || slots.length == 0) continue;
                boolean input = false;
                boolean output = false;
                for (int slot : slots) {
                    if (machine != null) {
                        int firstOutputSlot = machine.mRecipes.mInputItemsCount;
                        int afterOutputSlots = firstOutputSlot + machine.mRecipes.mOutputItemsCount;
                        if (slot >= 0 && slot < firstOutputSlot) input = true;
                        else if (slot >= firstOutputSlot && slot < afterOutputSlots) output = true;
                    } else {
                        ItemStack stack = inventory.getStackInSlot(part, slot);
                        if (inventory.canExtractItem(part, slot, stack, side)) output = true;
                        else input = true;
                    }
                }
                int bit = 1 << side;
                if (isDistillationTower(targetTile)) {
                    boolean bottomItemPort = part.mDesign == 1 && part.yCoord == targetTile.yCoord
                        && side == CS.OPOS[facing];
                    output &= bottomItemPort;
                } else if (targetTile instanceof MultiTileEntityFermenter) {
                    output &= isFermenterOutputPort(part, targetTile, facing, side, false);
                }
                if ((mode & MultiTileEntityMultiBlockPart.NO_ITEM_IN) == 0 && input) itemInputSides |= bit;
                if ((mode & MultiTileEntityMultiBlockPart.NO_ITEM_OUT) == 0 && output) itemOutputSides |= bit;
            }
        }

        if (target instanceof IMultiBlockFluidHandler) {
            IMultiBlockFluidHandler fluids = (IMultiBlockFluidHandler) target;
            for (byte side = 0; side < 6; side++) {
                boolean input = false;
                boolean output = false;
                if (machine != null) {
                    byte rotatedSide = CS.FACING_ROTATIONS[facing][side];
                    input = CS.FACE_CONNECTED[rotatedSide][machine.mFluidInputs];
                    output = CS.FACE_CONNECTED[rotatedSide][machine.mFluidOutputs];
                } else if (targetTile instanceof MultiTileEntityTank || targetTile instanceof MultiTileEntityCrucible
                    || targetTile instanceof MultiTileEntityLargeBoiler
                    || targetTile instanceof MultiTileEntityLargeHeatExchanger
                    || targetTile instanceof MultiTileEntityLargeTurbineGas
                    || targetTile instanceof MultiTileEntityLargeTurbineSteam
                    || targetTile instanceof MultiTileEntityBedrockDrill) {
                        FluidTankInfo[] tanks = fluids.getTankInfo(part, side);
                        input = tanks != null && tanks.length > 0;
                        output = input;
                    }
                int bit = 1 << side;
                if (machine != null && input
                    && !machine.mDisabledFluidOutput
                    && outputSide(facing, machine.mFluidAutoOutput) == side) input = false;
                if (isDistillationTower(targetTile)) {
                    boolean fluidOutputPort = part.mDesign == 1 && part.yCoord > targetTile.yCoord
                        && side == CS.OPOS[facing];
                    output &= fluidOutputPort;
                } else if (targetTile instanceof MultiTileEntityLargeBoiler) {
                    output &= isLargeBoilerFluidOutputPort(part, targetTile, facing, side);
                } else if (targetTile instanceof MultiTileEntityFermenter) {
                    output &= isFermenterOutputPort(part, targetTile, facing, side, true);
                }
                if ((mode & MultiTileEntityMultiBlockPart.NO_FLUID_IN) == 0 && input) fluidInputSides |= bit;
                if ((mode & MultiTileEntityMultiBlockPart.NO_FLUID_OUT) == 0 && output) fluidOutputSides |= bit;
            }
        }

        NBTTagCompound energyInputTypes = new NBTTagCompound();
        NBTTagCompound energyOutputTypes = new NBTTagCompound();
        int energyOutputSides = writePartEnergyTypes(
            part,
            target,
            targetTile,
            facing,
            mode,
            energyInputTypes,
            energyOutputTypes);

        if (machine != null) {
            boolean distillationTower = isDistillationTower(targetTile);
            int itemAutoOutputSide = -1;
            if (CS.SIDES_VALID[machine.mItemAutoOutput]) {
                if (distillationTower || targetTile instanceof MultiTileEntityFermenter) {
                    itemAutoOutputSide = CS.OPOS[facing];
                }
            }
            if (hasSide(itemOutputSides, itemAutoOutputSide)) {
                int bit = 1 << itemAutoOutputSide;
                if (machine.mDisabledItemOutput) itemAutoOutputDisabledSides |= bit;
                else itemAutoOutputSides |= bit;
            }
            int fluidAutoSide = outputSide(facing, machine.mFluidAutoOutput);
            int fluidAutoOutputSide = -1;
            if (CS.SIDES_VALID[machine.mFluidAutoOutput]) {
                if (distillationTower || targetTile instanceof MultiTileEntityFermenter) {
                    fluidAutoOutputSide = CS.OPOS[facing];
                }
            }
            if (fluidAutoSide >= 0 && !machine.mDisabledFluidOutput) {
                fluidInputSides &= ~(1 << fluidAutoSide);
            }
            if (hasSide(fluidOutputSides, fluidAutoOutputSide)) {
                int bit = 1 << fluidAutoOutputSide;
                if (machine.mDisabledFluidOutput) fluidAutoOutputDisabledSides |= bit;
                else fluidAutoOutputSides |= bit;
            }
            int energyAutoSide = outputSide(facing, machine.mEnergyOutput);
            if (energyAutoSide >= 0) {
                int energyAutoOutputSide = adjacentPartSide(
                    part,
                    targetTile.xCoord + CS.OFFX[energyAutoSide],
                    targetTile.yCoord + CS.OFFY[energyAutoSide],
                    targetTile.zCoord + CS.OFFZ[energyAutoSide]);
                if (hasSide(energyOutputSides, energyAutoOutputSide)) {
                    data.setInteger(PART_ENERGY_AUTO_OUTPUT_SIDES, 1 << energyAutoOutputSide);
                }
            }
        } else if (target instanceof TileEntityBase11MultiBlockConverter) {
            TileEntityBase11MultiBlockConverter converter = (TileEntityBase11MultiBlockConverter) target;
            if (converter.getEmittingTileEntity() == part && hasSide(energyOutputSides, converter.getEmittingSide())) {
                data.setInteger(PART_ENERGY_AUTO_OUTPUT_SIDES, 1 << converter.getEmittingSide());
            }
        }
        if (targetTile instanceof MultiTileEntityFusionReactor) {
            data.setInteger(PART_ENERGY_AUTO_OUTPUT_SIDES, energyOutputSides);
        }

        data.setInteger(PART_ITEM_INPUT_SIDES, itemInputSides);
        data.setInteger(PART_ITEM_OUTPUT_SIDES, itemOutputSides);
        data.setInteger(PART_FLUID_INPUT_SIDES, fluidInputSides);
        data.setInteger(PART_FLUID_OUTPUT_SIDES, fluidOutputSides);
        data.setInteger(PART_ITEM_AUTO_OUTPUT_SIDES, itemAutoOutputSides);
        data.setInteger(PART_ITEM_AUTO_OUTPUT_DISABLED_SIDES, itemAutoOutputDisabledSides);
        data.setInteger(PART_FLUID_AUTO_OUTPUT_SIDES, fluidAutoOutputSides);
        data.setInteger(PART_FLUID_AUTO_OUTPUT_DISABLED_SIDES, fluidAutoOutputDisabledSides);
        data.setTag(PART_ENERGY_INPUT_TYPES, energyInputTypes);
        data.setTag(PART_ENERGY_OUTPUT_TYPES, energyOutputTypes);
    }

    private static int writePartEnergyTypes(MultiTileEntityMultiBlockPart part, ITileEntityMultiBlockController target,
        TileEntity targetTile, byte facing, int mode, NBTTagCompound inputTypes, NBTTagCompound outputTypes) {
        if (!(target instanceof IMultiBlockEnergy)) return 0;
        IMultiBlockEnergy energy = (IMultiBlockEnergy) target;
        int inputForbidden = MultiTileEntityMultiBlockPart.NO_ENERGY_IN;
        int outputForbidden = MultiTileEntityMultiBlockPart.NO_ENERGY_OUT;
        int outputSides = 0;
        for (byte side = 0; side < 6; side++) {
            NBTTagList inputs = new NBTTagList();
            NBTTagList outputs = new NBTTagList();
            for (TagData type : energy.getEnergyTypes(part, side)) {
                if ((mode & inputForbidden) == 0 && energy.isEnergyAcceptingFrom(part, type, side, true)) {
                    inputs.appendTag(new NBTTagString(type.getTranslatableNameShort()));
                }
                boolean fusionOutputPort = !(targetTile instanceof MultiTileEntityFusionReactor)
                    || isFusionEnergyOutputPort(part, targetTile, facing, side);
                if ((mode & outputForbidden) == 0 && fusionOutputPort
                    && energy.isEnergyEmittingTo(part, type, side, true)) {
                    outputs.appendTag(new NBTTagString(type.getTranslatableNameShort()));
                }
            }
            String sideKey = Integer.toString(side);
            if (inputs.tagCount() > 0) inputTypes.setTag(sideKey, inputs);
            if (outputs.tagCount() > 0) {
                outputTypes.setTag(sideKey, outputs);
                outputSides |= 1 << side;
            }
        }
        return outputSides;
    }

    private static int outputSide(byte facing, byte localSide) {
        return CS.SIDES_VALID[localSide] ? CS.FACING_TO_SIDE[facing][localSide] : -1;
    }

    private static int adjacentPartSide(MultiTileEntityMultiBlockPart part, int x, int y, int z) {
        for (byte side = 0; side < 6; side++) {
            if (part.xCoord + CS.OFFX[side] == x && part.yCoord + CS.OFFY[side] == y
                && part.zCoord + CS.OFFZ[side] == z) return side;
        }
        return -1;
    }

    private static boolean isLargeBoilerFluidOutputPort(MultiTileEntityMultiBlockPart part, TileEntity boiler,
        byte facing, byte side) {
        if (part.mDesign != 1) return false;
        int centerX = boiler.xCoord - CS.OFFX[facing];
        int centerZ = boiler.zCoord - CS.OFFZ[facing];
        int dx = part.xCoord - centerX;
        int dz = part.zCoord - centerZ;
        if (part.yCoord == boiler.yCoord + 2) {
            return dx == 0 && dz == 0 && side == CS.SIDE_TOP;
        }
        if (part.yCoord != boiler.yCoord + 1) return false;
        return dx == -1 && dz == 0 && side == CS.SIDE_X_NEG || dx == 1 && dz == 0 && side == CS.SIDE_X_POS
            || dx == 0 && dz == -1 && side == CS.SIDE_Z_NEG
            || dx == 0 && dz == 1 && side == CS.SIDE_Z_POS;
    }

    private static boolean isFermenterOutputPort(MultiTileEntityMultiBlockPart part, TileEntity fermenter, byte facing,
        byte side, boolean fluid) {
        int outputY = fermenter.yCoord + (fluid ? 0 : 1);
        return part.mDesign == 7 && part.yCoord == outputY && side == CS.OPOS[facing];
    }

    private static boolean isFusionEnergyOutputPort(MultiTileEntityMultiBlockPart part, TileEntity reactor, byte facing,
        byte side) {
        if (part.mDesign != 2 || part.yCoord != reactor.yCoord) return false;
        int centerX = reactor.xCoord - CS.OFFX[facing] * 2;
        int centerZ = reactor.zCoord - CS.OFFZ[facing] * 2;
        int dx = part.xCoord - centerX;
        int dz = part.zCoord - centerZ;
        return dx == -9 && dz == 0 && side == CS.SIDE_X_NEG || dx == 9 && dz == 0 && side == CS.SIDE_X_POS
            || dx == 0 && dz == -9 && side == CS.SIDE_Z_NEG
            || dx == 0 && dz == 9 && side == CS.SIDE_Z_POS;
    }

    private static boolean isDistillationTower(TileEntity target) {
        return target instanceof MultiTileEntityDistillationTower
            || target instanceof MultiTileEntityCryoDistillationTower;
    }

    private static boolean hasSide(int sideMask, int side) {
        return side >= 0 && (sideMask & (1 << side)) != 0;
    }

    private static void writeBasicMachineData(MultiTileEntityBasicMachine machine, NBTTagCompound data) {
        data.setLong("gt.progress", machine.mProgress);
        data.setLong("gt.maxprogress", machine.mMaxProgress);
        if (machine instanceof RecipeTiming.Access) {
            RecipeTiming timing = ((RecipeTiming.Access) machine).gtquality$getRecipeTiming();
            boolean running = machine.mRunning && !machine.mStopped
                && !(machine.mSpecialIsStartEnergy && machine.mChargeRequirement > 0)
                && (machine.mMaxProgress <= 0 || machine.mProgress < machine.mMaxProgress);
            long power = timing.getPower(
                machine.getWorldObj()
                    .getTotalWorldTime(),
                running);
            long work = machine.mMaxProgress > 0 ? machine.mMaxProgress : timing.getWork();
            data.setLong("gtquality.recipe.power", power);
            data.setLong(
                "gtquality.recipe.input_power",
                timing.getInputPower(
                    machine.getWorldObj()
                        .getTotalWorldTime()));
            data.setLong("gtquality.recipe.work", work);
            if (timing.getBatchSize() > 0 && timing.getDuration() > 0) {
                data.setDouble("gtquality.recipe.rate", timing.rate(power, work));
                if (machine.mInputMax > 0) {
                    data.setLong("gtquality.recipe.max_power", machine.mInputMax);
                    data.setDouble("gtquality.recipe.max_rate", timing.rate(machine.mInputMax, work));
                }
            }
        }
        if (machine instanceof IMultiTileEntity) {
            data.setInteger("gt.mte.id", ((IMultiTileEntity) machine).getMultiTileEntityID());
        }

        NBTTagList inventory = new NBTTagList();
        IInventory machineInventory = (IInventory) machine;
        for (int slot = 0; slot < machineInventory.getSizeInventory(); slot++) {
            ItemStack stack = machineInventory.getStackInSlot(slot);
            if (stack == null || stack.stackSize <= 0 || IL.Display_Fluid.equal(stack, true, true)) continue;
            NBTTagCompound itemData = new NBTTagCompound();
            stack.writeToNBT(itemData);
            itemData.setInteger("s", slot);
            inventory.appendTag(itemData);
        }
        data.setTag("gt.invlist", inventory);
    }

    private static void writeLegacyHudData(TileEntity tile, NBTTagCompound data) {
        if (tile instanceof MultiTileEntityMultiBlockPart || tile instanceof MultiTileEntityAxle
            || tile instanceof MultiTileEntityWireElectric
            || EnergyAverages.type(tile) != null) {
            data.setInteger("gt.mte.id", ((IMultiTileEntity) tile).getMultiTileEntityID());
            if (tile instanceof MultiTileEntityMultiBlockPart) {
                ChunkCoordinates pos = ((MultiTileEntityMultiBlockPart) tile).mTargetPos;
                if (pos != null) {
                    data.setBoolean("gt.target", true);
                    data.setInteger("gt.target.x", pos.posX);
                    data.setInteger("gt.target.y", pos.posY);
                    data.setInteger("gt.target.z", pos.posZ);
                }
            }
            return;
        }
        NBTTagCompound serialized = new NBTTagCompound();
        tile.writeToNBT(serialized);
        copyHudTags(tile, serialized, data);
    }

    private static void copyHudTags(TileEntity tile, NBTTagCompound source, NBTTagCompound target) {
        copyTags(source, target, "gt.mte.id");
        if (tile instanceof MultiTileEntityMold) {
            copyTags(source, target, "gt.temperature", "gt.mold", "gt.connection", "gt.mode");
        } else if (tile instanceof MultiTileEntitySmeltery || tile instanceof MultiTileEntityCrucible) {
            copyTags(source, target, "gt.temperature", "gt.materials");
        } else if (tile instanceof MultiTileEntityBoilerTank) {
            copyTags(source, target, "gt.energy", "gt.tank.0", "gt.tank.1", "gt.eff");
        } else if (tile instanceof MultiTileEntityGeneratorSolid) {
            copyTags(source, target, "gt.energy", "gt.active", "gt.invlist");
        } else if (tile instanceof MultiTileEntityGeneratorFluidBed) {
            copyTags(source, target, "gt.energy", "gt.active", "gt.invlist", "gt.tank");
        } else if (tile instanceof MultiTileEntityGeneratorLiquid) {
            copyTags(source, target, "gt.active", "gt.tank");
        } else if (tile instanceof MultiTileEntityRock) {
            copyTags(source, target, "gt.value");
        } else if (tile instanceof TileEntityBase08FluidContainer || tile instanceof TileEntityBase08Barrel
            || tile instanceof MultiTileEntityTank) {
                copyTags(source, target, "gt.tank");
            } else if (tile instanceof MultiTileEntityAnvil) {
                copyTags(source, target, "gt.durability", "gt.facing");
            } else if (tile instanceof MultiTileEntityEngineSteam) {
                copyTags(
                    source,
                    target,
                    CS.NBT_ENERGY,
                    CS.NBT_VISUAL,
                    CS.NBT_EFFICIENCY,
                    CS.NBT_ACTIVE,
                    CS.NBT_STOPPED);
            } else if (tile instanceof MultiTileEntityTurbineSteam) {
                copyTags(source, target, "gt.output.su", "gt.tank.0");
            } else if (tile instanceof MultiTileEntityFluidSpring) {
                copyTags(source, target, "gt.spring");
            } else if (tile instanceof MultiTileEntityMixingBowl) {
                copyTags(source, target, "gt.invlist");
                for (int i = 0; i < 6; i++) copyTags(source, target, "gt.tank.in." + i);
                for (int i = 0; i < 2; i++) copyTags(source, target, "gt.tank.out." + i);
            } else if (tile instanceof MultiTileEntityPipeFluid) {
                copyTags(source, target, "gt.mlast.8");
                for (int i = 0; i < 9; i++) copyTags(source, target, "gt.tank." + i);
            } else if (tile instanceof MultiTileEntitySiftingTable) {
                copyTags(source, target, "gt.invlist");
            } else if (tile instanceof MultiTileEntityMotorLiquid) {
                copyTags(source, target, "gt.energy", "gt.tank.0", "gt.tank.1");
            } else if (tile instanceof MultiTileEntityReactorCore) {
                copyTags(source, target, "gt.tank.0", "gt.tank.1", "gt.stopped", "gt.invlist");
                for (int i = 0; i < 4; i++) copyTags(source, target, "gt.value.o." + i);
            } else if (tile instanceof MultiTileEntityBush) {
                copyTags(source, target, "gt.state", "gt.progress", "gt.value");
            }
    }

    private static void copyTags(NBTTagCompound source, NBTTagCompound target, String... keys) {
        for (String key : keys) {
            if (source.hasKey(key)) target.setTag(
                key,
                source.getTag(key)
                    .copy());
        }
    }

    private static void writeHudParameters(NBTTagCompound data) {
        int mteId = data.getInteger("gt.mte.id");
        if (mteId <= 0) return;
        try {
            MultiTileEntityRegistry registry = MultiTileEntityRegistry.getRegistry("gt.multitileentity");
            gregapi.block.multitileentity.MultiTileEntityClassContainer container = registry == null ? null
                : registry.getClassContainer(mteId);
            if (container == null || container.mParameters == null) return;
            NBTTagCompound parameters = new NBTTagCompound();
            copyTags(
                container.mParameters,
                parameters,
                "gt.capacity.su",
                "gt.capacity",
                "gt.output.su",
                "gt.output",
                "gt.input");
            data.setTag(PARAMS, parameters);
        } catch (RuntimeException ignored) {
            // Keep the live HUD fields useful if a registry entry is unavailable.
        }
    }

    private static void writeMachineState(TileEntity tile, NBTTagCompound data) {
        if (!(tile instanceof ITileEntityRunningActively) && !(tile instanceof ITileEntityRunningPassively)
            && !(tile instanceof ITileEntitySwitchableOnOff)) return;

        data.setBoolean(STATE_SUPPORTED, true);
        if (tile instanceof ITileEntitySwitchableOnOff) {
            data.setBoolean(STATE_ON, ((ITileEntitySwitchableOnOff) tile).getStateOnOff());
        } else {
            data.setBoolean(STATE_ON, !data.hasKey(CS.NBT_STOPPED));
        }
        data.setBoolean(
            STATE_PASSIVE,
            tile instanceof ITileEntityRunningPassively
                ? ((ITileEntityRunningPassively) tile).getStateRunningPassively()
                : data.getBoolean(STATE_ON));
        if (tile instanceof ITileEntityRunningActively) {
            data.setBoolean(STATE_ACTIVE, ((ITileEntityRunningActively) tile).getStateRunningActively());
        }
    }

    private static void writeRecipeOutputs(MultiTileEntityBasicMachine machine, NBTTagCompound data) {
        boolean completed = machine.mSuccessful && machine.mCurrentRecipe != null;
        data.setBoolean(RECIPE_COMPLETED, completed);
        // GT6 persists progress and output buffers, but not mCurrentRecipe.
        boolean active = machine.mMaxProgress > 0;
        data.setBoolean(RECIPE_ACTIVE, active);
        if (!active && !completed) return;

        NBTTagList itemOutputs = new NBTTagList();
        ItemStack[] itemStacks = active ? machine.mOutputItems : machine.mCurrentRecipe.mOutputs;
        if (itemStacks != null) {
            for (ItemStack stack : itemStacks) {
                if (stack == null || stack.stackSize <= 0) continue;
                NBTTagCompound itemData = new NBTTagCompound();
                stack.writeToNBT(itemData);
                itemOutputs.appendTag(itemData);
            }
        }
        data.setTag(RECIPE_ITEM_OUTPUTS, itemOutputs);

        NBTTagList fluidOutputs = new NBTTagList();
        FluidStack[] fluidStacks = active ? machine.mOutputFluids : machine.mCurrentRecipe.mFluidOutputs;
        if (fluidStacks != null) {
            for (FluidStack fluid : fluidStacks) {
                if (fluid == null || fluid.amount <= 0) continue;
                NBTTagCompound fluidData = new NBTTagCompound();
                fluid.writeToNBT(fluidData);
                fluidOutputs.appendTag(fluidData);
            }
        }
        data.setTag(RECIPE_FLUID_OUTPUTS, fluidOutputs);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor) {
        TileEntity tile = accessor.getTileEntity();
        NBTTagCompound data = accessor.getServerData();
        if (tile instanceof MultiTileEntityMultiBlockPart) {
            if (accessor.showDetails() && data.getBoolean(READY)) {
                int side = accessor.getHitResult() == null ? -1 : accessor.getHitResult().sideHit;
                appendMultiblockPartDetails(tooltip, data, side);
            }
            if (!data.hasKey(TARGET)) {
                if (data.getBoolean(READY)) appendMachineInfo(tooltip, tile, data, accessor, false);
                return;
            }
            int x = data.getInteger("gt.target.x");
            int y = data.getInteger("gt.target.y");
            int z = data.getInteger("gt.target.z");
            TileEntity target = accessor.getWorld()
                .getTileEntity(x, y, z);
            NBTTagCompound targetData = data.getCompoundTag(TARGET);
            if (target != null && targetData.getBoolean(READY)) {
                appendMachineInfo(tooltip, target, targetData, accessor, true);
            }
            return;
        }
        if (tile != null && data.getBoolean(READY)) appendMachineInfo(tooltip, tile, data, accessor, false);
    }

    private static void appendMultiblockPartDetails(ITooltip tooltip, NBTTagCompound data, int side) {
        if (side < 0 || side >= 6) return;
        int bit = 1 << side;
        NBTTagCompound inputTypes = data.getCompoundTag(PART_ENERGY_INPUT_TYPES);
        NBTTagCompound outputTypes = data.getCompoundTag(PART_ENERGY_OUTPUT_TYPES);
        appendPartEnergyTypes(tooltip, inputTypes.getTagList(Integer.toString(side), 8), "part_energy_input");
        NBTTagList energyOutput = outputTypes.getTagList(Integer.toString(side), 8);
        appendPartEnergyTypes(tooltip, energyOutput, "part_energy_output");
        if (energyOutput.tagCount() > 0 && hasSide(data.getInteger(PART_ENERGY_AUTO_OUTPUT_SIDES), side)) {
            tooltip
                .text(String.format(Locale.ROOT, tr("part_energy_active_output"), partEnergyTypeNames(energyOutput)));
        }
        if (hasSide(data.getInteger(PART_FLUID_INPUT_SIDES), side)) tooltip.text(tr("part_fluid_input"));
        if (hasSide(data.getInteger(PART_FLUID_OUTPUT_SIDES), side)) {
            tooltip.text(tr("part_fluid_output"));
            appendPartAutoOutput(
                tooltip,
                data,
                side,
                PART_FLUID_AUTO_OUTPUT_SIDES,
                PART_FLUID_AUTO_OUTPUT_DISABLED_SIDES,
                "part_fluid_active_output",
                "part_fluid_auto_output_disabled");
        }
        if (hasSide(data.getInteger(PART_ITEM_INPUT_SIDES), side)) tooltip.text(tr("part_item_input"));
        if (hasSide(data.getInteger(PART_ITEM_OUTPUT_SIDES), side)) {
            tooltip.text(tr("part_item_output"));
            appendPartAutoOutput(
                tooltip,
                data,
                side,
                PART_ITEM_AUTO_OUTPUT_SIDES,
                PART_ITEM_AUTO_OUTPUT_DISABLED_SIDES,
                "part_item_active_output",
                "part_item_auto_output_disabled");
        }
    }

    private static void appendPartAutoOutput(ITooltip tooltip, NBTTagCompound data, int side, String enabledSidesKey,
        String disabledSidesKey, String enabledLabelKey, String disabledLabelKey) {
        String labelKey;
        if (hasSide(data.getInteger(enabledSidesKey), side)) labelKey = enabledLabelKey;
        else if (hasSide(data.getInteger(disabledSidesKey), side)) labelKey = disabledLabelKey;
        else return;
        tooltip.text(tr(labelKey));
    }

    private static void appendPartEnergyTypes(ITooltip tooltip, NBTTagList types, String lineKey) {
        if (types.tagCount() == 0) return;
        tooltip.text(String.format(Locale.ROOT, tr(lineKey), partEnergyTypeNames(types)));
    }

    private static String partEnergyTypeNames(NBTTagList types) {
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < types.tagCount(); i++) {
            if (names.length() > 0) names.append(", ");
            names.append(StatCollector.translateToLocal(types.getStringTagAt(i)));
        }
        return names.toString();
    }

    private static void writeEnergyAverages(TileEntity tile, NBTTagCompound data) {
        TagData type = EnergyAverages.type(tile);
        boolean wire = tile instanceof MultiTileEntityWireElectric;
        if (!(tile instanceof EnergyWindow.Access) || (!wire && type == null)) return;
        EnergyWindow window = ((EnergyWindow.Access) tile).gtquality$getEnergyWindow();
        long now = tile.getWorldObj()
            .getTotalWorldTime();
        data.setDouble("gtquality.energy.output", window.output(now));
        if (!wire) {
            data.setDouble("gtquality.energy.generated", window.generated(now));
            data.setString("gtquality.energy.unit", type.getLocalisedNameShort());
        }
    }

    private static boolean isSupported(TileEntity tile) {
        return tile instanceof MultiTileEntityBasicMachine || tile instanceof MultiTileEntitySmeltery
            || tile instanceof MultiTileEntityCrucible
            || tile instanceof MultiTileEntityBoilerTank
            || tile instanceof MultiTileEntityRock
            || tile instanceof TileEntityBase08FluidContainer
            || tile instanceof MultiTileEntityGeneratorSolid
            || tile instanceof MultiTileEntityGeneratorLiquid
            || tile instanceof MultiTileEntityGeneratorFluidBed
            || tile instanceof MultiTileEntityMultiBlockPart
            || tile instanceof MultiTileEntityAnvil
            || tile instanceof MultiTileEntityEngineSteam
            || tile instanceof MultiTileEntityTurbineSteam
            || tile instanceof MultiTileEntityAxle
            || tile instanceof MultiTileEntityWireElectric
            || tile instanceof MultiTileEntityFluidSpring
            || tile instanceof MultiTileEntityMixingBowl
            || tile instanceof TileEntityBase08Barrel
            || tile instanceof MultiTileEntityPipeFluid
            || tile instanceof MultiTileEntitySiftingTable
            || tile instanceof MultiTileEntityMotorLiquid
            || tile instanceof MultiTileEntityReactorCore
            || tile instanceof MultiTileEntityBush
            || tile instanceof MultiTileEntityMold
            || tile instanceof MultiTileEntityCokeOven
            || tile instanceof MultiTileEntityTank
            || EnergyAverages.type(tile) != null;
    }

    private static boolean hasDirectDetails(TileEntity tile) {
        return isSupported(tile) && !(tile instanceof TileEntityBase08FluidContainer)
            && !(tile instanceof TileEntityBase08Barrel)
            && !(tile instanceof MultiTileEntityTank)
            && !(tile instanceof MultiTileEntityPipeFluid);
    }

    private static void appendMachineInfo(ITooltip tooltip, TileEntity tile, NBTTagCompound data,
        BlockAccessor accessor, boolean throughMultiblockPart) {
        if (data.getBoolean(STATE_SUPPORTED)) {
            if (tile instanceof MultiTileEntityBasicMachine) appendBasicMachineState(tooltip, data);
            else appendInterfaceMachineState(tooltip, data);
        }
        if (tile instanceof MultiTileEntityBasicMachine) appendBasicMachineInfo(tooltip, data);
        appendEnergyAverages(tooltip, data);

        if (tile instanceof MultiTileEntitySmeltery || tile instanceof MultiTileEntityCrucible) {
            addLine(
                tooltip,
                "temperature",
                data.getShort("gt.temperature") + " / " + data.getLong("gtquality.max_temperature") + " K");
            appendMaterials(tooltip, data.getCompoundTag("gt.materials"));
        } else if (tile instanceof MultiTileEntityMold) {
            appendMoldInfo(tooltip, (MultiTileEntityMold) tile, data);
        } else if (tile instanceof MultiTileEntityBoilerTank) {
            appendBoiler(tooltip, data, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityGeneratorSolid) {
            appendSolidGenerator(tooltip, data);
        } else if (tile instanceof MultiTileEntityGeneratorFluidBed) {
            appendFluidBed(tooltip, data, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityGeneratorLiquid) {
            appendLiquidGenerator(tooltip, data, FM.Burn.mRecipeFluidMap, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityRock) {
            addItem(tooltip, "rock_content", getItem(data, "gt.value"));
        } else if (tile instanceof TileEntityBase08FluidContainer) {
            if (throughMultiblockPart) {
                addFluidGauge(tooltip, "tank", getFluid(data, "gt.tank"), data.getInteger("gtquality.capacity"));
            }
        } else if (tile instanceof MultiTileEntityMultiBlockPart) {
            return;
        } else if (tile instanceof MultiTileEntityAnvil) {
            appendAnvil(tooltip, data, accessor);
        } else if (tile instanceof MultiTileEntityEngineSteam) {
            appendSteamEngine(tooltip, data);
        } else if (tile instanceof MultiTileEntityTurbineSteam) {
            appendSteamTurbine(tooltip, data);
        } else if (tile instanceof MultiTileEntityAxle) {
            addLine(tooltip, "transfer_ru", data.getLong("gt.transfer.ru") + " RU/t");
        } else if (tile instanceof MultiTileEntityWireElectric) {
            addLine(tooltip, "transfer_eu", data.getLong("gt.transfer.eu") + " EU/t");
            if (data.hasKey("gtquality.energy.output")) {
                addLine(tooltip, "current", averageText(data.getDouble("gtquality.energy.output"), "A"));
            }
        } else if (tile instanceof MultiTileEntityFluidSpring) {
            FluidStack fluid = getFluid(data, "gt.spring");
            if (fluid != null) {
                addLine(tooltip, "spring_fluid", fluid.getLocalizedName());
                addLine(tooltip, "spring_rate", formatTime(fluid.amount) + " / bucket");
            }
        } else if (tile instanceof MultiTileEntityMixingBowl) {
            appendMixingBowl(tooltip, data, throughMultiblockPart);
        } else if (tile instanceof TileEntityBase08Barrel || tile instanceof MultiTileEntityTank) {
            if (throughMultiblockPart) {
                addFluidGauge(tooltip, "tank", getFluid(data, "gt.tank"), data.getInteger("gtquality.capacity"));
            }
        } else if (tile instanceof MultiTileEntityPipeFluid) {
            if (throughMultiblockPart) appendPipe(tooltip, data);
        } else if (tile instanceof MultiTileEntitySiftingTable) {
            appendSifter(tooltip, data);
        } else if (tile instanceof MultiTileEntityMotorLiquid) {
            appendLiquidMotor(tooltip, data, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityReactorCore) {
            appendReactor(tooltip, data, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityBush) {
            appendBush(tooltip, data);
        }
    }

    private static void appendMoldInfo(ITooltip tooltip, MultiTileEntityMold mold, NBTTagCompound data) {
        addLine(
            tooltip,
            "temperature",
            data.getLong("gt.temperature") + "K/" + data.getLong("gtquality.max_temperature") + "K");

        OreDictPrefix prefix = mold.getMoldRecipe(data.getInteger("gt.mold"));
        addLine(tooltip, "mold_produces", prefix == null ? tr("mold_unselected") : prefix.mNameLocal);

        byte directions = data.getByte("gt.connection");
        StringBuilder autoInputDirections = new StringBuilder();
        for (byte side : CS.COMPASS_DIRECTIONS) {
            if (!CS.SIDES_HORIZONTAL[side] || (directions & CS.SBIT[side]) == 0) continue;
            if (autoInputDirections.length() > 0) autoInputDirections.append('&');
            autoInputDirections.append(tr(cardinalDirectionKey(side)));
        }
        addLine(
            tooltip,
            "mold_auto_input_directions",
            autoInputDirections.length() == 0 ? tr("mold_no_directions") : autoInputDirections.toString());
        addLine(
            tooltip,
            "mold_redstone_mode",
            data.getBoolean("gt.mode") ? tr("mold_redstone_requires_signal") : tr("mold_redstone_uncontrolled"));
    }

    private static String cardinalDirectionKey(byte side) {
        if (side == CS.SIDE_NORTH) return "direction.north";
        if (side == CS.SIDE_EAST) return "direction.east";
        if (side == CS.SIDE_SOUTH) return "direction.south";
        return "direction.west";
    }

    private static void appendBoiler(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        NBTTagCompound params = data.getCompoundTag(PARAMS);
        FluidStack fuel = getFluid(data, "gt.tank.0");
        FluidStack steam = getFluid(data, "gt.tank.1");
        long steamCapacity = Math.max(1, params.getLong("gt.capacity.su"));
        if (throughMultiblockPart) {
            addFluidGauge(tooltip, "fuel", fuel, 4000);
            addProgressGauge(tooltip, "steam", steam == null ? 0 : steam.amount, steamCapacity, steam);
        }
        addLine(tooltip, "heat", data.getLong("gt.energy") + " HU");

        long steamAmount = steam == null ? 0 : steam.amount;
        long outFactor = Math.max(0, Math.min(3, 4 * steamAmount / steamCapacity - 1));
        int pressure = Math.max(0, Math.min(31, data.getInteger("gt.boiler.pressure")));
        addLine(tooltip, "boiler_pressure", pressure + " / 31 (" + formatPercent(pressure * 100.0 / 31) + ")");
        long efficiency = data.hasKey("gt.eff") ? data.getLong("gt.eff") : 10000;
        addLine(tooltip, "efficiency", formatPercent(efficiency / 100.0));
        addLine(tooltip, "steam_output", params.getLong("gt.output.su") * outFactor + " L/t");
    }

    private static void appendSolidGenerator(ITooltip tooltip, NBTTagCompound data) {
        ItemStack fuel = getInventory(data).get(0);
        ItemStack ash = getInventory(data).get(1);
        if (ash == null && fuel != null && FM.Furnace.mRecipeItemMap.get(fuel) == null) {
            ash = fuel;
            fuel = null;
        }
        addItem(tooltip, "fuel", fuel);
        addItem(tooltip, "ash", ash);
        if (data.hasKey("gt.active")) {
            long output = data.getCompoundTag(PARAMS)
                .getLong("gt.output");
            long ticks = output <= 0 ? data.getLong("gt.energy") : data.getLong("gt.energy") / output;
            addLine(tooltip, "burn_time", formatTime(ticks));
            addLine(tooltip, "heat_output", output + " HU/t");
        }
    }

    private static void appendFluidBed(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        ItemStack fuel = getInventory(data).get(0);
        ItemStack ash = getInventory(data).get(1);
        if (ash == null && fuel != null && FM.FluidBed.mRecipeItemMap.get(fuel) == null) {
            ash = fuel;
            fuel = null;
        }
        if (throughMultiblockPart) addFluidGauge(tooltip, "calcite", getFluid(data, "gt.tank"), 1000);
        addItem(tooltip, "fuel", fuel);
        addItem(tooltip, "ash", ash);
        if (data.hasKey("gt.active")) {
            long output = data.getCompoundTag(PARAMS)
                .getLong("gt.output");
            long ticks = output <= 0 ? data.getLong("gt.energy") : data.getLong("gt.energy") / output;
            addLine(tooltip, "burn_time", formatTime(ticks));
            addLine(tooltip, "heat_output", output + " HU/t");
        }
    }

    private static void appendLiquidGenerator(ITooltip tooltip, NBTTagCompound data, Map<String, ?> recipeMap,
        boolean throughMultiblockPart) {
        FluidStack fuel = getFluid(data, "gt.tank");
        long output = Math.max(
            1,
            data.getCompoundTag(PARAMS)
                .getLong("gt.output"));
        if (throughMultiblockPart) addFluidGauge(tooltip, "fuel", fuel, output * 10);
        if (data.hasKey("gt.active")) {
            double rate = getFuelConsumption(recipeMap, fuel, output);
            addLine(tooltip, "fuel_rate", String.format(Locale.ROOT, "%.2f L/t", rate));
            addLine(tooltip, "heat_output", output + " HU/t");
        }
    }

    private static double getFuelConsumption(Map<String, ?> recipeMap, FluidStack fuel, long output) {
        if (fuel == null) return 0;
        Object recipesObject = recipeMap.get(
            fuel.getFluid()
                .getName());
        if (!(recipesObject instanceof Iterable<?>recipes)) return 0;
        for (Object entry : recipes) {
            if (!(entry instanceof Recipe recipe)) continue;
            long fuelHeat = -recipe.mEUt * recipe.mDuration;
            if (fuelHeat <= 0) return 0;
            if (recipe.mFluidInputs != null) {
                for (FluidStack input : recipe.mFluidInputs) {
                    if (input != null && input.isFluidEqual(fuel) && input.amount > 0) {
                        fuelHeat /= input.amount;
                        break;
                    }
                }
            }
            return fuelHeat <= 0 ? 0 : output / (double) fuelHeat;
        }
        return 0;
    }

    private static void appendAnvil(ITooltip tooltip, NBTTagCompound data, BlockAccessor accessor) {
        long durability = data.getLong("gt.durability") / 1000;
        addLine(tooltip, "anvil_durability", (durability / 10) + "." + (durability % 10));
        int side = accessor.getHitResult() == null ? -1 : accessor.getHitResult().sideHit;
        int facing = data.getInteger("gt.facing");
        boolean endFace = side >= 0
            && ((facing == 2 || facing == 3) ? side >= 4 : (facing == 4 || facing == 5) && side > 1 && side < 4);
        if (endFace) {
            boolean bigEnd = facing == 2 || facing == 3 ? (side - facing) % 2 == 1 : (facing - side) % 2 == 1;
            addLine(tooltip, "anvil_end", tr(bigEnd ? "anvil_big" : "anvil_small"));
        }
    }

    private static void appendSteamEngine(ITooltip tooltip, NBTTagCompound data) {
        NBTTagCompound params = data.getCompoundTag(PARAMS);
        long capacity = Math.max(1, params.getLong(CS.NBT_CAPACITY));
        long energy = data.getLong(CS.NBT_ENERGY);
        addProgressGauge(tooltip, "stored_ku", energy, capacity, null);
        long output = params.getLong("gt.output");
        long state = data.getLong(CS.NBT_VISUAL);
        long efficiency = data.getLong(CS.NBT_EFFICIENCY);
        long ku = output * (state + 1) / 16;
        long steam = efficiency <= 0 ? 0 : ku * 2 * 10000 / efficiency;
        if (!data.hasKey(CS.NBT_ACTIVE)) {
            ku = 0;
            steam = 0;
        }
        addLine(tooltip, "energy_output", ku + " KU/t");
        addLine(tooltip, "steam_input", steam + " L/t");
    }

    private static void appendSteamTurbine(ITooltip tooltip, NBTTagCompound data) {
        long output = data.hasKey("gt.output.su") ? data.getLong("gt.output.su") : amount(getFluid(data, "gt.tank.0"));
        long input = data.getCompoundTag(PARAMS)
            .getLong("gt.input");
        if (output > input * 2) {
            addLine(tooltip, "state", tr("overpowered"));
        } else {
            addLine(tooltip, "steam_input", output + " L/t");
            addLine(tooltip, "energy_output", output / 3 + " RU/t");
        }
    }

    private static void appendMixingBowl(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        Map<Integer, ItemStack> inventory = getInventory(data);
        VPanelComponent inputs = new VPanelComponent();
        for (Map.Entry<Integer, ItemStack> entry : inventory.entrySet()) {
            if (entry.getKey() != 6 && entry.getValue() != null)
                inputs.child(ThemeHelper.INSTANCE.itemStackFullLine(entry.getValue()));
        }
        if (inputs.childrenSize() > 0) {
            tooltip.child(
                new HPanelComponent().text(tr("item_inputs") + ":")
                    .child(inputs));
        }
        addItem(tooltip, "item_output", inventory.get(6));
        if (throughMultiblockPart) {
            for (int i = 0; i < 6; i++) addFluidSlot(tooltip, "fluid_input", i, getFluid(data, "gt.tank.in." + i));
            for (int i = 0; i < 2; i++) addFluidSlot(tooltip, "fluid_output", i, getFluid(data, "gt.tank.out." + i));
        }
    }

    private static void appendPipe(ITooltip tooltip, NBTTagCompound data) {
        boolean wide = data.hasKey("gt.mlast.8");
        int columns = wide ? 3 : 2;
        int count = columns * columns;
        HPanelComponent row = new HPanelComponent();
        for (int i = 0; i < count; i++) {
            FluidStack fluid = getFluid(data, "gt.tank." + i);
            HPanelComponent cell = new HPanelComponent();
            if (fluid != null) cell.child(new FluidComponent(fluid));
            cell.child(
                ThemeHelper.INSTANCE
                    .info(fluid == null ? tr("empty") : fluid.amount + " mB " + fluid.getLocalizedName()));
            row.child(cell);
            if (i % columns == columns - 1) {
                tooltip.child(row);
                row = new HPanelComponent();
            }
        }
    }

    private static void appendSifter(ITooltip tooltip, NBTTagCompound data) {
        Map<Integer, ItemStack> inventory = getInventory(data);
        addItem(tooltip, "item_input", inventory.get(0));
        int lastSlot = inventory.keySet()
            .stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0);
        addItems(tooltip, "item_output", inventory, 1, lastSlot + 1);
    }

    private static void appendLiquidMotor(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        long output = data.getCompoundTag(PARAMS)
            .getLong("gt.output");
        FluidStack fuel = getFluid(data, "gt.tank.0");
        if (throughMultiblockPart) {
            long capacity = Math.max(1, output * 10);
            addFluidGauge(tooltip, "fuel", fuel, capacity);
            addFluidGauge(tooltip, "exhaust", getFluid(data, "gt.tank.1"), capacity);
        }
        if (data.hasKey("gt.energy")) {
            addLine(
                tooltip,
                "fuel_rate",
                String.format(Locale.ROOT, "%.2f L/t", getFuelConsumption(FM.Engine.mRecipeFluidMap, fuel, output)));
            addLine(tooltip, "energy_output", output + " RU/t");
        }
    }

    private static void appendReactor(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        FluidStack coolant = getFluid(data, "gt.tank.0");
        if (throughMultiblockPart) {
            addFluidGauge(tooltip, "coolant", coolant, 64000);
            addFluidGauge(tooltip, "hot_fluid", getFluid(data, "gt.tank.1"), 64000);
        }
        Map<Integer, ItemStack> rods = getInventory(data);
        long heat = 0;
        for (Map.Entry<Integer, ItemStack> entry : rods.entrySet()) {
            ItemStack rod = entry.getValue();
            if (rod == null) continue;
            long neutron = data.getLong("gt.value.o." + entry.getKey());
            switch (getRodType(rod.getItemDamage())) {
                case 1 -> heat += neutron * 2;
                case 2 -> heat += neutron / 2;
                case 3 -> heat += neutron;
                default -> {}
            }
            String durability = rod.hasTagCompound() ? " · " + formatTime(
                rod.getTagCompound()
                    .getLong(CS.NBT_DURABILITY) / 100)
                : "";
            addLine(tooltip, "reactor_rod", entry.getKey() + ": " + rod.getDisplayName() + durability);
        }
        if (coolant != null && MT.Sn.mLiquid.isFluidEqual(coolant)) heat = (long) Math.ceil(heat / 3.0);
        else if (coolant != null && MT.Na.mLiquid.isFluidEqual(coolant)) heat = (long) Math.ceil(heat / 6.0);
        if (heat != 0) addLine(tooltip, "heat_output", heat + " HU/t");

        StringBuilder neutrons = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            if (!data.hasKey("gt.value.o." + i)) continue;
            if (neutrons.length() != 0) neutrons.append(" | ");
            neutrons.append(i)
                .append(": ")
                .append(data.getLong("gt.value.o." + i));
        }
        if (neutrons.length() != 0) addLine(tooltip, "neutron_count", neutrons.toString());
    }

    private static void appendBush(ITooltip tooltip, NBTTagCompound data) {
        long state = data.getLong("gt.state");
        long progress = data.getLong("gt.progress");
        if (state == 3) {
            addProgressGauge(tooltip, "growth", 1, 1, null, tr("mature"));
        } else {
            long current = state * 256 + progress + (progress < 0 ? 256 : 0);
            addProgressGauge(tooltip, "growth", Math.max(0, current), 768, null);
        }
        addItem(tooltip, "crop_output", getItem(data, "gt.value"));
    }

    private static void appendEnergyAverages(ITooltip tooltip, NBTTagCompound data) {
        if (!data.hasKey("gtquality.energy.unit")) return;
        double generated = data.getDouble("gtquality.energy.generated");
        double output = data.getDouble("gtquality.energy.output");
        String unit = data.getString("gtquality.energy.unit") + "/t";
        EnergyWindow.Lines lines = EnergyWindow.lines(generated, output);
        if (lines == EnergyWindow.Lines.MERGED) {
            tooltip.child(ThemeHelper.INSTANCE.info(averageText(generated, unit)));
        } else {
            if (lines == EnergyWindow.Lines.GENERATED || lines == EnergyWindow.Lines.BOTH) {
                addLine(tooltip, "energy_generated", averageText(generated, unit));
            }
            if (lines == EnergyWindow.Lines.OUTPUT || lines == EnergyWindow.Lines.BOTH) {
                addLine(tooltip, "energy_output", averageText(output, unit));
            }
        }
    }

    private static String averageText(double value, String unit) {
        return RecipeTiming.number(value) + unit + " (" + tr("average_1s") + ")";
    }

    private static void appendBasicMachineInfo(ITooltip tooltip, NBTTagCompound data) {
        boolean active = data.getBoolean(RECIPE_ACTIVE);
        boolean completed = data.getBoolean(RECIPE_COMPLETED);
        if (active || completed) {
            long maxProgress = Math
                .max(1, active ? data.getLong("gt.maxprogress") : data.getLong("gtquality.recipe.work"));
            long progress = completed && !active ? maxProgress : data.getLong("gt.progress");
            addRecipeProgress(tooltip, progress, maxProgress, data.getLong("gtquality.recipe.power"));
            if (data.hasKey("gtquality.recipe.rate")) {
                double rate = data.getDouble("gtquality.recipe.rate");
                int normal = General.currentTheme.get()
                    .textColor(MessageType.INFO);
                int color = RecipeTiming.rateColor(rate, normal);
                long maxPower = data.getLong("gtquality.recipe.max_power");
                boolean hasMaximum = maxPower > 0 && data.hasKey("gtquality.recipe.max_rate");
                HPanelComponent row = new HPanelComponent();
                row.text(tr("effective_rate") + ": ");
                row.child(new TextComponent(RecipeTiming.number(rate) + "x").style(new TextStyle().color(color)));
                String maximumRate = hasMaximum
                    ? "/" + RecipeTiming.number(data.getDouble("gtquality.recipe.max_rate")) + "x"
                    : "";
                row.child(new TextComponent(maximumRate + " (").style(new TextStyle().color(normal)));
                row.child(
                    new TextComponent(data.getLong("gtquality.recipe.input_power") + "GUt")
                        .style(new TextStyle().color(color)));
                String maximumPower = hasMaximum ? "/" + maxPower + "GUt" : "";
                row.child(new TextComponent(maximumPower + ")").style(new TextStyle().color(normal)));
                tooltip.child(row);
            }

            Map<Integer, ItemStack> itemOutputs = getItemList(data.getTagList(RECIPE_ITEM_OUTPUTS, 10));
            addRecipeItems(tooltip, "recipe_item_outputs", itemOutputs);

            NBTTagList fluidOutputs = data.getTagList(RECIPE_FLUID_OUTPUTS, 10);
            if (fluidOutputs.tagCount() > 0) tooltip.text(tr("recipe_fluid_outputs") + ":");
            for (int i = 0; i < fluidOutputs.tagCount(); i++) {
                FluidStack fluid = FluidStack.loadFluidStackFromNBT(fluidOutputs.getCompoundTagAt(i));
                addNamedFluid(tooltip, fluid);
            }
        }

        Map<Integer, ItemStack> inventory = getInventory(data);
        int lastSlot = inventory.keySet()
            .stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(-1);
        addItems(tooltip, "machine_items", inventory, 0, lastSlot + 1);
    }

    private static void appendBasicMachineState(ITooltip tooltip, NBTTagCompound data) {
        String state;
        if (!data.getBoolean(STATE_ON) || !data.getBoolean(STATE_PASSIVE)) {
            state = "state.stopped";
        } else
            if (data.getBoolean(STATE_ACTIVE) && ((data.getBoolean(RECIPE_ACTIVE) && data.getLong("gt.maxprogress") > 0)
                || data.getBoolean(RECIPE_COMPLETED))) {
                    state = "state.running";
                } else if (!data.getBoolean(RECIPE_ACTIVE) && data.getLong("gt.maxprogress") <= 0) {
                    state = "state.idle";
                } else {
                    state = "state.stopped";
                }
        addStateLine(tooltip, state);
    }

    private static void appendInterfaceMachineState(ITooltip tooltip, NBTTagCompound data) {
        String state = !data.getBoolean(STATE_ON) || !data.getBoolean(STATE_PASSIVE) ? "state.stopped"
            : data.getBoolean(STATE_ACTIVE) ? "state.running" : "state.idle";
        addStateLine(tooltip, state);
    }

    private static void addStateLine(ITooltip tooltip, String stateKey) {
        IComponent state = "state.running".equals(stateKey) ? ThemeHelper.INSTANCE.success(tr(stateKey))
            : "state.idle".equals(stateKey) ? ThemeHelper.INSTANCE.color(tr(stateKey), MessageType.MOD_NAME)
                : ThemeHelper.INSTANCE.failure(tr("state.stopped"));
        tooltip.child(
            new HPanelComponent().text(tr("state") + ": ")
                .child(state));
    }

    private static void appendMaterials(ITooltip tooltip, NBTTagCompound materials) {
        VPanelComponent rows = new VPanelComponent();
        HPanelComponent row = new HPanelComponent();
        int rowStart = 0;
        int rowCount = 0;
        for (int i = 0; i < 32; i++) {
            String slot = Integer.toString(i);
            if (!materials.hasKey(slot)) break;
            NBTTagCompound materialTag = materials.getCompoundTag(slot);
            OreDictMaterial material = OreDictMaterial.get(materialTag.getShort("i"));
            if (material == null) continue;
            long amount = materialTag.getLong("a") / 648648;
            if (rowCount == 0) rowStart = i;
            else row.child(new TextComponent(" | ").style(new TextStyle().color(0xFFFF55)));
            row.child(
                new TextComponent(
                    String.format(
                        Locale.ROOT,
                        "%.3f %s",
                        amount / 1000.0,
                        StatCollector.translateToLocal("gt.material." + material.mNameInternal)))
                            .style(new TextStyle().color(0xFFFFFF)));
            rowCount++;
            if (i % 4 == 3 || i == 31 || !materials.hasKey(Integer.toString(i + 1))) {
                HPanelComponent line = new HPanelComponent();
                line.child(
                    new TextComponent(String.format("%s %d–%d: ", tr("materials"), rowStart + 1, i + 1))
                        .style(new TextStyle().color(0xFFFFFF)));
                line.child(row);
                rows.child(line);
                row = new HPanelComponent();
                rowCount = 0;
            }
        }
        if (rows.childrenSize() > 0) tooltip.child(rows);
    }

    private static void addFluidSlot(ITooltip tooltip, String key, int slot, FluidStack fluid) {
        if (fluid == null) return;
        tooltip.text(tr(key) + " " + (slot + 1) + ":");
        HPanelComponent row = new HPanelComponent();
        row.child(new FluidComponent(fluid));
        row.child(ThemeHelper.INSTANCE.info(fluid.amount + " mB " + fluid.getLocalizedName()));
        tooltip.child(row);
    }

    private static void addNamedFluid(ITooltip tooltip, FluidStack fluid) {
        if (fluid == null || fluid.amount <= 0) return;
        HPanelComponent row = new HPanelComponent();
        row.child(new FluidComponent(fluid));
        row.child(ThemeHelper.INSTANCE.info(fluid.amount + " mB " + fluid.getLocalizedName()));
        tooltip.child(row);
    }

    private static void addFluidGauge(ITooltip tooltip, String key, FluidStack fluid, long capacity) {
        addProgressGauge(tooltip, key, amount(fluid), capacity, fluid);
    }

    private static void addRecipeProgress(ITooltip tooltip, long current, long max, long power) {
        long safeMax = Math.max(1, max);
        long safeCurrent = Math.max(0, Math.min(current, safeMax));
        long percentage = Math.round(safeCurrent * 100.0 / safeMax);
        String description = tr("progress_short") + ": "
            + percentage
            + "% "
            + RecipeTiming.times(safeCurrent, safeMax, power);
        tooltip.child(
            new ProgressComponent(safeCurrent, safeMax).style(new ProgressStyle())
                .child(new TextComponent(description).padding(new Padding(2, 1, 2, 3))));
    }

    private static void addProgressGauge(ITooltip tooltip, String key, long current, long max, FluidStack overlay) {
        addProgressGauge(tooltip, key, current, max, overlay, null);
    }

    private static void addProgressGauge(ITooltip tooltip, String key, long current, long max, FluidStack overlay,
        String valueOverride) {
        long safeMax = Math.max(1, max);
        long safeCurrent = Math.max(0, Math.min(current, safeMax));
        String text = tr(key) + ": "
            + (valueOverride == null
                ? Math.max(0, current) + " / "
                    + Math.max(0, max)
                    + " ("
                    + formatPercent(current * 100.0 / safeMax)
                    + ")"
                : valueOverride);
        ProgressStyle style = new ProgressStyle();
        if (overlay != null) style.overlay(new FluidDrawable(overlay));
        tooltip.child(
            new ProgressComponent(safeCurrent, safeMax).style(style)
                .child(new TextComponent(text).padding(new Padding(2, 1, 2, 3))));
    }

    private static void addLine(ITooltip tooltip, String key, String value) {
        tooltip.child(
            new HPanelComponent().text(tr(key) + ": ")
                .child(ThemeHelper.INSTANCE.info(value)));
    }

    private static void addItem(ITooltip tooltip, String key, ItemStack stack) {
        if (stack != null) {
            tooltip.text(tr(key) + ":");
            tooltip.child(ThemeHelper.INSTANCE.itemStackFullLine(stack));
        }
    }

    private static void addItems(ITooltip tooltip, String key, Map<Integer, ItemStack> inventory, int from, int to) {
        VPanelComponent list = new VPanelComponent();
        for (int i = from; i < to; i++) {
            ItemStack stack = inventory.get(i);
            if (stack != null) list.child(ThemeHelper.INSTANCE.itemStackFullLine(stack));
        }
        if (list.childrenSize() > 0) {
            tooltip.text(tr(key) + ":");
            tooltip.child(list);
        }
    }

    private static void addRecipeItems(ITooltip tooltip, String key, Map<Integer, ItemStack> items) {
        if (items.isEmpty()) return;
        tooltip.text(tr(key) + ":");
        VPanelComponent list = new VPanelComponent();
        for (ItemStack stack : items.values()) {
            HPanelComponent row = new HPanelComponent();
            row.child(ThemeHelper.INSTANCE.smallItem(stack));
            row.text(String.valueOf(stack.stackSize));
            row.text(StatCollector.translateToLocal("hud.msg.wdmla.item.count"));
            row.child(ThemeHelper.INSTANCE.info(DisplayUtil.stripSymbols(DisplayUtil.itemDisplayNameShort(stack))));
            list.child(row);
        }
        tooltip.child(list);
    }

    private static Map<Integer, ItemStack> getInventory(NBTTagCompound data) {
        Map<Integer, ItemStack> items = new HashMap<>();
        NBTTagList inventory = data.getTagList("gt.invlist", 10);
        for (int i = 0; i < inventory.tagCount(); i++) {
            NBTTagCompound itemTag = inventory.getCompoundTagAt(i);
            ItemStack stack = ItemStack.loadItemStackFromNBT(itemTag);
            if (stack != null) items.put(itemTag.getInteger("s"), stack);
        }
        return items;
    }

    private static Map<Integer, ItemStack> getItemList(NBTTagList itemList) {
        Map<Integer, ItemStack> items = new HashMap<>();
        for (int i = 0; i < itemList.tagCount(); i++) {
            ItemStack stack = ItemStack.loadItemStackFromNBT(itemList.getCompoundTagAt(i));
            if (stack != null && stack.stackSize > 0) items.put(i, stack);
        }
        return items;
    }

    private static ItemStack getItem(NBTTagCompound data, String key) {
        return data.hasKey(key, 10) ? ItemStack.loadItemStackFromNBT(data.getCompoundTag(key)) : null;
    }

    private static FluidStack getFluid(NBTTagCompound data, String key) {
        return data.hasKey(key, 10) ? FluidStack.loadFluidStackFromNBT(data.getCompoundTag(key)) : null;
    }

    private static long amount(FluidStack fluid) {
        return fluid == null ? 0 : Math.max(0, fluid.amount);
    }

    private static int getRodType(int meta) {
        if (meta > 9400) return 1;
        if (meta > 9300) return 0;
        if (meta > 9209) return 3;
        if (meta == 9202) return 2;
        return 0;
    }

    private static String formatTime(long ticks) {
        if (ticks < 20) return ticks + " t";
        if (ticks < 1200) return (ticks / 20) + " s";
        if (ticks < 72000) return (ticks / 1200) + " min " + ((ticks % 1200) / 20) + " s";
        if (ticks < 1728000) return (ticks / 72000) + " h " + ((ticks % 72000) / 1200) + " min";
        return (ticks / 1728000) + " d " + ((ticks % 1728000) / 72000) + " h";
    }

    private static String formatPercent(double percent) {
        return String.format(Locale.ROOT, "%.1f%%", percent);
    }

    private static String tr(String key) {
        return StatCollector.translateToLocal("gtquality.wdmla." + key);
    }
}
