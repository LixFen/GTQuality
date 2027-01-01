package com.plainston.gtquality.integration;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import com.plainston.gtquality.integration.wdmla.EnergyAverages;
import com.plainston.gtquality.integration.wdmla.RecipeTiming;

import gregapi.block.multitileentity.IMultiTileEntity;
import gregapi.block.multitileentity.MultiTileEntityRegistry;
import gregapi.code.TagData;
import gregapi.data.CS;
import gregapi.data.FM;
import gregapi.data.IL;
import gregapi.recipes.Recipe;
import gregapi.tileentity.base.TileEntityBase01Root;
import gregapi.tileentity.base.TileEntityBase09FacingSingle;
import gregapi.tileentity.connectors.MultiTileEntityAxle;
import gregapi.tileentity.connectors.MultiTileEntityPipeFluid;
import gregapi.tileentity.connectors.MultiTileEntityWireElectric;
import gregapi.tileentity.delegate.ITileEntityCanDelegate;
import gregapi.tileentity.delegate.ITileEntityDelegating;
import gregapi.tileentity.inventories.MultiTileEntityMassStorage;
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
import gregapi.util.UT;
import gregtech.tileentity.energy.converters.MultiTileEntityBoilerTank;
import gregtech.tileentity.energy.converters.MultiTileEntityEngineSteam;
import gregtech.tileentity.energy.converters.MultiTileEntityTurbineSteam;
import gregtech.tileentity.energy.generators.MultiTileEntityGeneratorFluidBed;
import gregtech.tileentity.energy.generators.MultiTileEntityGeneratorLiquid;
import gregtech.tileentity.energy.generators.MultiTileEntityGeneratorSolid;
import gregtech.tileentity.energy.generators.MultiTileEntityMotorLiquid;
import gregtech.tileentity.energy.reactors.MultiTileEntityReactorCore;
import gregtech.tileentity.inventories.MultiTileEntityDrawerQuad;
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

/** Shared GT6 HUD data. WDMla handles storage through its own extension providers. */
public enum GT6HudData {

    WAILA,
    WDMLA;

    public static final String FUEL_RATE = "gtquality.fuel_rate";
    public static final String PARAMS = "gtquality.parameters";
    public static final String TARGET = "gtquality.target";
    public static final String READY = "gtquality.ready";
    public static final String RECIPE_ACTIVE = "gtquality.recipe.active";
    public static final String RECIPE_COMPLETED = "gtquality.recipe.completed";
    public static final String RECIPE_ITEM_OUTPUTS = "gtquality.recipe.item_outputs";
    public static final String RECIPE_FLUID_OUTPUTS = "gtquality.recipe.fluid_outputs";
    public static final String STATE_SUPPORTED = "gtquality.state.supported";
    public static final String STATE_ON = "gtquality.state.on";
    public static final String STATE_PASSIVE = "gtquality.state.passive";
    public static final String STATE_ACTIVE = "gtquality.state.active";
    public static final String PART_ITEM_INPUT_SIDES = "gtquality.part.item_input_sides";
    public static final String PART_ITEM_OUTPUT_SIDES = "gtquality.part.item_output_sides";
    public static final String PART_FLUID_INPUT_SIDES = "gtquality.part.fluid_input_sides";
    public static final String PART_FLUID_OUTPUT_SIDES = "gtquality.part.fluid_output_sides";
    public static final String PART_ENERGY_INPUT_TYPES = "gtquality.part.energy_input_types";
    public static final String PART_ENERGY_OUTPUT_TYPES = "gtquality.part.energy_output_types";
    public static final String PART_ITEM_AUTO_OUTPUT_SIDES = "gtquality.part.item_auto_output_sides";
    public static final String PART_ITEM_AUTO_OUTPUT_DISABLED_SIDES = "gtquality.part.item_auto_output_disabled_sides";
    public static final String PART_FLUID_AUTO_OUTPUT_SIDES = "gtquality.part.fluid_auto_output_sides";
    public static final String PART_FLUID_AUTO_OUTPUT_DISABLED_SIDES = "gtquality.part.fluid_auto_output_disabled_sides";
    public static final String PART_ENERGY_AUTO_OUTPUT_SIDES = "gtquality.part.energy_auto_output_sides";
    public static final int WAILA_ITEM_LIMIT = 3;
    public static final String FLUIDS = "gtquality.fluids";
    public static final String STORAGE = "gtquality.storage";

    public void appendServerData(TileEntity tile, World world, NBTTagCompound data) {
        if (tile == null) return;

        if (hasDirectDetails(tile)) {
            writeMachineData(tile, data);
            if (tile instanceof MultiTileEntityMultiBlockPart && data.hasKey("gt.target")) {
                int x = data.getInteger("gt.target.x");
                int y = data.getInteger("gt.target.y");
                int z = data.getInteger("gt.target.z");
                TileEntity target = world.getTileEntity(x, y, z);
                if (target != null && !(target instanceof MultiTileEntityMultiBlockPart) && isSupported(target)) {
                    NBTTagCompound targetData = new NBTTagCompound();
                    writeMachineData(target, targetData);
                    if (this == WAILA && isItemStorage(target)) writeItemStorage(target, targetData);
                    data.setTag(TARGET, targetData);
                }
            }
        } else if (this == WAILA && isFluidStorage(tile)) {
            writeFluidStorage(tile, data);
        }

        if (this == WAILA && isItemStorage(tile)) writeItemStorage(tile, data);
    }

    private void writeMachineData(TileEntity tile, NBTTagCompound data) {
        if (tile instanceof MultiTileEntityBasicMachine) {
            writeBasicMachineData((MultiTileEntityBasicMachine) tile, data);
        } else {
            writeLegacyHudData(tile, data);
        }
        if (tile instanceof MultiTileEntityBoilerTank || tile instanceof MultiTileEntityGeneratorSolid
            || tile instanceof MultiTileEntityGeneratorFluidBed
            || tile instanceof MultiTileEntityGeneratorLiquid
            || tile instanceof MultiTileEntityEngineSteam
            || tile instanceof MultiTileEntityTurbineSteam
            || tile instanceof MultiTileEntityMotorLiquid) {
            writeHudParameters(tile, data);
        }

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
        EnergyAverages.write(tile, data);
        if (tile instanceof MultiTileEntityMultiBlockPart) {
            writeMultiblockPartData((MultiTileEntityMultiBlockPart) tile, data);
        } else if (this == WAILA && isFluidStorage(tile)) {
            writeFluidStorage(tile, data);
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

        int itemMask = MultiTileEntityMultiBlockPart.NO_ITEM_IN | MultiTileEntityMultiBlockPart.NO_ITEM_OUT;
        if ((mode & itemMask) != itemMask && target instanceof IMultiBlockInventory) {
            IMultiBlockInventory inventory = (IMultiBlockInventory) target;
            for (byte side = 0; side < 6; side++) {
                int[] slots = inventory.getAccessibleSlotsFromSide(part, side);
                if (slots == null || slots.length == 0) continue;
                boolean input = false;
                boolean output = false;
                for (int slot : slots) {
                    if (input && output) break;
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

        int fluidMask = MultiTileEntityMultiBlockPart.NO_FLUID_IN | MultiTileEntityMultiBlockPart.NO_FLUID_OUT;
        if ((mode & fluidMask) != fluidMask && target instanceof IMultiBlockFluidHandler) {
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
        if ((mode & inputForbidden) != 0 && (mode & outputForbidden) != 0) return 0;
        int outputSides = 0;
        for (byte side = 0; side < 6; side++) {
            NBTTagList inputs = new NBTTagList();
            NBTTagList outputs = new NBTTagList();
            boolean fusionOutputPort = !(targetTile instanceof MultiTileEntityFusionReactor)
                || isFusionEnergyOutputPort(part, targetTile, facing, side);
            for (TagData type : energy.getEnergyTypes(part, side)) {
                if ((mode & inputForbidden) == 0 && energy.isEnergyAcceptingFrom(part, type, side, true)) {
                    inputs.appendTag(new NBTTagString(type.getTranslatableNameShort()));
                }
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

    public static boolean hasSide(int sideMask, int side) {
        return side >= 0 && (sideMask & (1 << side)) != 0;
    }

    private void writeBasicMachineData(MultiTileEntityBasicMachine machine, NBTTagCompound data) {
        data.setLong("gt.progress", machine.mProgress);
        data.setLong("gt.maxprogress", machine.mMaxProgress);
        if (machine instanceof RecipeTiming.Access) {
            RecipeTiming timing = ((RecipeTiming.Access) machine).gtquality$getRecipeTiming();
            boolean running = machine.mRunning && !machine.mStopped
                && !(machine.mSpecialIsStartEnergy && machine.mChargeRequirement > 0)
                && (machine.mMaxProgress <= 0 || machine.mProgress < machine.mMaxProgress);
            long now = machine.getWorldObj()
                .getTotalWorldTime();
            long power = timing.getPower(now, running);
            long work = machine.mMaxProgress > 0 ? machine.mMaxProgress : timing.getWork();
            data.setLong("gtquality.recipe.power", power);
            data.setLong("gtquality.recipe.input_power", timing.getInputPower(now));
            data.setLong("gtquality.recipe.work", work);
            if (timing.getBatchSize() > 0 && timing.getDuration() > 0) {
                data.setDouble("gtquality.recipe.rate", timing.rate(power, work));
                if (machine.mInputMax > 0) {
                    data.setLong("gtquality.recipe.max_power", machine.mInputMax);
                    data.setDouble("gtquality.recipe.max_rate", timing.rate(machine.mInputMax, work));
                }
            }
        }
        // Waila serializes the grouped inventory separately in writeItemStorage.
        if (this == WAILA) return;

        NBTTagList inventory = new NBTTagList();
        IInventory machineInventory = (IInventory) machine;
        for (int slot = 0; slot < machineInventory.getSizeInventory(); slot++) {
            ItemStack stack = machineInventory.getStackInSlot(slot);
            if (stack == null || stack.stackSize <= 0 || IL.Display_Fluid.equal(stack, true, true)) continue;
            NBTTagCompound itemData = HudItems.write(stack);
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

    private static void writeHudParameters(TileEntity tile, NBTTagCompound data) {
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
            if (tile instanceof MultiTileEntityGeneratorLiquid && data.hasKey("gt.active")
                || tile instanceof MultiTileEntityMotorLiquid && data.hasKey("gt.energy")) {
                data.setDouble(FUEL_RATE, fuelRate(tile, data, container.mParameters));
            }
        } catch (RuntimeException ignored) {
            // Keep the live HUD fields useful if a registry entry is unavailable.
        }
    }

    private static double fuelRate(TileEntity tile, NBTTagCompound data, NBTTagCompound parameters) {
        boolean motor = tile instanceof MultiTileEntityMotorLiquid;
        FluidStack fuel = FluidStack.loadFluidStackFromNBT(data.getCompoundTag(motor ? "gt.tank.0" : "gt.tank"));
        if (fuel == null) return 0;
        Recipe.RecipeMap map = parameters.hasKey(CS.NBT_FUELMAP)
            ? Recipe.RecipeMap.RECIPE_MAPS.get(parameters.getString(CS.NBT_FUELMAP))
            : motor ? FM.Engine : FM.Burn;
        if (map == null) return 0;
        Collection<Recipe> recipes = map.mRecipeFluidMap.get(
            fuel.getFluid()
                .getName());
        if (recipes == null) return 0;
        long efficiency = parameters.hasKey(CS.NBT_EFFICIENCY) ? parameters.getLong(CS.NBT_EFFICIENCY) : 10000;
        long output = Math.max(1, parameters.getLong("gt.output"));
        for (Recipe recipe : recipes) {
            if (recipe.mFluidInputs == null) continue;
            for (FluidStack input : recipe.mFluidInputs) {
                if (input == null || input.amount <= 0 || !input.isFluidEqual(fuel)) continue;
                return litersPerTick(output, input.amount, recipe.getAbsoluteTotalPower(), efficiency);
            }
        }
        return 0;
    }

    static double litersPerTick(long output, int liters, long recipeEnergy, long efficiency) {
        long energy = UT.Code.units(recipeEnergy, 10000, efficiency, false);
        return energy <= 0 ? 0 : output * (double) liters / energy;
    }

    public static String stateKey(NBTTagCompound data, boolean basicMachine) {
        if (!data.getBoolean(STATE_ON) || !data.getBoolean(STATE_PASSIVE)) return "state.stopped";
        boolean running = data.getBoolean(STATE_ACTIVE);
        if (!basicMachine) return running ? "state.running" : "state.idle";
        boolean active = data.getBoolean(RECIPE_ACTIVE);
        long max = data.getLong("gt.maxprogress");
        if (running && ((active && max > 0) || data.getBoolean(RECIPE_COMPLETED))) return "state.running";
        return !active && max <= 0 ? "state.idle" : "state.stopped";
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
                NBTTagCompound itemData = HudItems.write(stack);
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

    public static boolean hasDirectDetails(TileEntity tile) {
        return isSupported(tile) && !(tile instanceof TileEntityBase08FluidContainer)
            && !(tile instanceof TileEntityBase08Barrel)
            && !(tile instanceof MultiTileEntityTank)
            && !(tile instanceof MultiTileEntityPipeFluid);
    }

    private static boolean isFluidStorage(TileEntity tile) {
        if (isDelegating(tile)) return false;
        if (tile instanceof TileEntityBase01Root
            && (tile instanceof IFluidHandler || tile instanceof TileEntityBase08FluidContainer)) return true;
        return tile instanceof TileEntityBase08FluidContainer || tile instanceof MultiTileEntityBasicMachine
            || tile instanceof TileEntityBase08Barrel
            || tile instanceof MultiTileEntityBoilerTank
            || tile instanceof MultiTileEntityGeneratorFluidBed
            || tile instanceof MultiTileEntityGeneratorLiquid
            || tile instanceof MultiTileEntityTank
            || tile instanceof MultiTileEntityMultiBlockPart
            || tile instanceof MultiTileEntityEngineSteam
            || tile instanceof MultiTileEntityTurbineSteam
            || tile instanceof MultiTileEntityMixingBowl
            || tile instanceof MultiTileEntityPipeFluid
            || tile instanceof MultiTileEntityMotorLiquid
            || tile instanceof MultiTileEntityReactorCore
            || tile instanceof MultiTileEntityCrucible;
    }

    private static boolean isItemStorage(TileEntity tile) {
        if (isDelegating(tile) || hasSpecializedItemDisplay(tile)) return false;
        return tile instanceof TileEntityBase01Root && tile instanceof IInventory;
    }

    private static boolean hasSpecializedItemDisplay(TileEntity tile) {
        return tile instanceof MultiTileEntityGeneratorSolid || tile instanceof MultiTileEntityGeneratorFluidBed
            || tile instanceof MultiTileEntitySiftingTable
            || tile instanceof MultiTileEntityMixingBowl
            || tile instanceof MultiTileEntityReactorCore
            || tile instanceof MultiTileEntityMultiBlockPart;
    }

    private static boolean isDelegating(TileEntity tile) {
        return tile instanceof ITileEntityCanDelegate || tile instanceof ITileEntityDelegating;
    }

    private static void writeFluidStorage(TileEntity tile, NBTTagCompound data) {
        FluidTankInfo[] tanks;
        if (tile instanceof TileEntityBase08FluidContainer) {
            tanks = new FluidTankInfo[] { ((TileEntityBase08FluidContainer) tile).mTank.getInfo() };
        } else if (tile instanceof IFluidHandler) {
            tanks = ((IFluidHandler) tile).getTankInfo(ForgeDirection.UNKNOWN);
        } else {
            return;
        }
        if (tanks == null || tanks.length == 0) return;

        NBTTagList list = new NBTTagList();
        for (FluidTankInfo tank : tanks) {
            if (tank == null || tank.fluid == null || tank.fluid.amount <= 0 || tank.capacity <= 0) continue;
            NBTTagCompound entry = new NBTTagCompound();
            tank.fluid.writeToNBT(entry);
            entry.setLong("c", tank.capacity >= Integer.MAX_VALUE ? 0L : tank.capacity);
            entry.setLong("a", tank.fluid.amount);
            list.appendTag(entry);
        }
        if (list.tagCount() > 0) data.setTag(FLUIDS, list);
    }

    private static void writeItemStorage(TileEntity tile, NBTTagCompound data) {
        if (!(tile instanceof IInventory)) return;
        IInventory inventory = (IInventory) tile;
        NBTTagCompound storage = new NBTTagCompound();
        if (tile instanceof MultiTileEntityDrawerQuad) {
            for (int drawer = 0; drawer < 4; drawer++) {
                writeItemGroup(storage, drawer, collect(inventory, drawer * 36, (drawer + 1) * 36));
            }
        } else if (tile instanceof MultiTileEntityMassStorage) {
            writeItemGroup(storage, 0, collect(inventory, 1, 2));
        } else {
            writeItemGroup(storage, 0, collect(inventory, 0, inventory.getSizeInventory()));
        }
        if (storage.func_150296_c()
            .size() > 0) data.setTag(STORAGE, storage);
    }

    static void writeItemGroup(NBTTagCompound storage, int group, List<ItemStack> items) {
        if (items.isEmpty()) return;
        NBTTagList list = new NBTTagList();
        int visible = Math.min(items.size(), WAILA_ITEM_LIMIT);
        for (int i = 0; i < visible; i++) list.appendTag(HudItems.write(items.get(i)));
        storage.setTag(Integer.toString(group), list);
        if (items.size() > visible) storage.setInteger(group + ".more", items.size() - visible);
    }

    private static List<ItemStack> collect(IInventory inventory, int from, int to) {
        List<ItemStack> items = new ArrayList<>();
        for (int slot = from; slot < to; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null || stack.stackSize <= 0 || IL.Display_Fluid.equal(stack, true, true)) continue;
            HudItems.merge(items, stack);
        }
        return items;
    }
}
