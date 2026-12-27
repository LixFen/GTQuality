package com.plainston.gtquality.integration.waila;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

import com.plainston.gtquality.GTQualityConfig;
import com.plainston.gtquality.integration.wdmla.EnergyWindow;
import com.plainston.gtquality.integration.wdmla.RecipeTiming;

import gregapi.data.CS;
import gregapi.data.FM;
import gregapi.data.IL;
import gregapi.data.LH;
import gregapi.data.MD;
import gregapi.data.MT;
import gregapi.item.multiitem.MultiItemTool;
import gregapi.oredict.OreDictMaterial;
import gregapi.oredict.OreDictPrefix;
import gregapi.recipes.Recipe;
import gregapi.tileentity.connectors.MultiTileEntityAxle;
import gregapi.tileentity.connectors.MultiTileEntityPipeFluid;
import gregapi.tileentity.connectors.MultiTileEntityWireElectric;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;
import gregapi.tileentity.multiblocks.MultiTileEntityMultiBlockPart;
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
import gregtech.tileentity.multiblocks.MultiTileEntityCrucible;
import gregtech.tileentity.multiblocks.MultiTileEntityTank;
import gregtech.tileentity.plants.MultiTileEntityBush;
import gregtech.tileentity.tools.MultiTileEntityAnvil;
import gregtech.tileentity.tools.MultiTileEntityMixingBowl;
import gregtech.tileentity.tools.MultiTileEntityMold;
import gregtech.tileentity.tools.MultiTileEntitySiftingTable;
import gregtech.tileentity.tools.MultiTileEntitySmeltery;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.SpecialChars;

/** Legacy Waila presentation equivalent to the WDMla GT6 details provider. */
public enum GT6WailaProvider implements IWailaDataProvider {

    INSTANCE;

    private static final int MAX_INTERNAL_ITEM_TYPES = 3;

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currenttip;
    }

    @Override
    public List<String> getWailaBody(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        if (!GTQualityConfig.wailaIntegration) return currenttip;

        TileEntity tile = accessor.getTileEntity();
        NBTTagCompound data = accessor.getNBTData();
        if (data != null) {
            if (tile instanceof MultiTileEntityMultiBlockPart) {
                if (data.hasKey(GT6WailaData.TARGET)) {
                    int x = data.getInteger("gt.target.x");
                    int y = data.getInteger("gt.target.y");
                    int z = data.getInteger("gt.target.z");
                    TileEntity target = accessor.getWorld()
                        .getTileEntity(x, y, z);
                    NBTTagCompound targetData = data.getCompoundTag(GT6WailaData.TARGET);
                    if (target != null && targetData.getBoolean(GT6WailaData.READY)) {
                        appendMachineInfo(currenttip, target, targetData, accessor, true);
                        if (targetData.hasKey(GT6WailaData.STORAGE)) {
                            appendStorage(currenttip, target, targetData, accessor);
                        }
                    }
                } else if (data.getBoolean(GT6WailaData.READY)) {
                    appendMachineInfo(currenttip, tile, data, accessor, false);
                }
            } else if (tile != null && data.getBoolean(GT6WailaData.READY)) {
                appendMachineInfo(currenttip, tile, data, accessor, false);
                if (data.hasKey(GT6WailaData.FLUIDS)) appendFluidStorage(currenttip, data);
            } else if (data.hasKey(GT6WailaData.FLUIDS)) {
                appendFluidStorage(currenttip, data);
            }
            if (data.hasKey(GT6WailaData.STORAGE)) appendStorage(currenttip, tile, data, accessor);
        }
        appendHarvest(currenttip, accessor);
        return currenttip;
    }

    public boolean hasWailaAdvancedBody(ItemStack itemStack, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        if (!GTQualityConfig.wailaIntegration) return false;
        if (!(accessor.getTileEntity() instanceof MultiTileEntityMultiBlockPart)) return false;
        NBTTagCompound data = accessor.getNBTData();
        return data != null && data.getBoolean(GT6WailaData.READY);
    }

    public List<String> getWailaAdvancedBody(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        if (!GTQualityConfig.wailaIntegration) return currenttip;
        if (!(accessor.getTileEntity() instanceof MultiTileEntityMultiBlockPart)) return currenttip;
        NBTTagCompound data = accessor.getNBTData();
        if (data == null || !data.getBoolean(GT6WailaData.READY)) return currenttip;
        int side = accessor.getPosition() == null ? -1 : accessor.getPosition().sideHit;
        appendMultiblockPartDetails(currenttip, data, side);
        return currenttip;
    }

    @Override
    public List<String> getWailaTail(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currenttip;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, int x,
        int y, int z) {
        if (!GTQualityConfig.wailaIntegration) return tag;
        GT6WailaData.appendServerData(te, world, tag);
        return tag;
    }

    private static void appendMultiblockPartDetails(List<String> tip, NBTTagCompound data, int side) {
        if (side < 0 || side >= 6) return;
        int bit = 1 << side;
        NBTTagCompound inputTypes = data.getCompoundTag(GT6WailaData.PART_ENERGY_INPUT_TYPES);
        NBTTagCompound outputTypes = data.getCompoundTag(GT6WailaData.PART_ENERGY_OUTPUT_TYPES);
        appendPartEnergyTypes(tip, inputTypes.getTagList(Integer.toString(side), 8), "part_energy_input");
        NBTTagList energyOutput = outputTypes.getTagList(Integer.toString(side), 8);
        appendPartEnergyTypes(tip, energyOutput, "part_energy_output");
        if (energyOutput.tagCount() > 0 && hasSide(data.getInteger(GT6WailaData.PART_ENERGY_AUTO_OUTPUT_SIDES), side)) {
            tip.add(String.format(Locale.ROOT, tr("part_energy_active_output"), partEnergyTypeNames(energyOutput)));
        }
        if (hasSide(data.getInteger(GT6WailaData.PART_FLUID_INPUT_SIDES), side)) tip.add(tr("part_fluid_input"));
        if (hasSide(data.getInteger(GT6WailaData.PART_FLUID_OUTPUT_SIDES), side)) {
            tip.add(tr("part_fluid_output"));
            appendPartAutoOutput(
                tip,
                data,
                side,
                GT6WailaData.PART_FLUID_AUTO_OUTPUT_SIDES,
                GT6WailaData.PART_FLUID_AUTO_OUTPUT_DISABLED_SIDES,
                "part_fluid_active_output",
                "part_fluid_auto_output_disabled");
        }
        if (hasSide(data.getInteger(GT6WailaData.PART_ITEM_INPUT_SIDES), side)) tip.add(tr("part_item_input"));
        if (hasSide(data.getInteger(GT6WailaData.PART_ITEM_OUTPUT_SIDES), side)) {
            tip.add(tr("part_item_output"));
            appendPartAutoOutput(
                tip,
                data,
                side,
                GT6WailaData.PART_ITEM_AUTO_OUTPUT_SIDES,
                GT6WailaData.PART_ITEM_AUTO_OUTPUT_DISABLED_SIDES,
                "part_item_active_output",
                "part_item_auto_output_disabled");
        }
    }

    private static void appendPartAutoOutput(List<String> tip, NBTTagCompound data, int side, String enabledSidesKey,
        String disabledSidesKey, String enabledLabelKey, String disabledLabelKey) {
        String labelKey;
        if (hasSide(data.getInteger(enabledSidesKey), side)) labelKey = enabledLabelKey;
        else if (hasSide(data.getInteger(disabledSidesKey), side)) labelKey = disabledLabelKey;
        else return;
        tip.add(tr(labelKey));
    }

    private static void appendPartEnergyTypes(List<String> tip, NBTTagList types, String lineKey) {
        if (types.tagCount() == 0) return;
        tip.add(String.format(Locale.ROOT, tr(lineKey), partEnergyTypeNames(types)));
    }

    private static String partEnergyTypeNames(NBTTagList types) {
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < types.tagCount(); i++) {
            if (names.length() > 0) names.append(", ");
            names.append(StatCollector.translateToLocal(types.getStringTagAt(i)));
        }
        return names.toString();
    }

    private static boolean hasSide(int sideMask, int side) {
        return side >= 0 && (sideMask & (1 << side)) != 0;
    }

    private static void appendMachineInfo(List<String> tip, TileEntity tile, NBTTagCompound data,
        IWailaDataAccessor accessor, boolean throughMultiblockPart) {
        if (data.getBoolean(GT6WailaData.STATE_SUPPORTED)) {
            if (tile instanceof MultiTileEntityBasicMachine) appendBasicMachineState(tip, data);
            else appendInterfaceMachineState(tip, data);
        }
        if (tile instanceof MultiTileEntityBasicMachine) appendBasicMachineInfo(tip, data);
        appendEnergyAverages(tip, data);

        if (tile instanceof MultiTileEntitySmeltery || tile instanceof MultiTileEntityCrucible) {
            addLine(
                tip,
                "temperature",
                data.getShort("gt.temperature") + " / " + data.getLong("gtquality.max_temperature") + " K");
            appendMaterials(tip, data.getCompoundTag("gt.materials"));
        } else if (tile instanceof MultiTileEntityMold) {
            appendMoldInfo(tip, (MultiTileEntityMold) tile, data);
        } else if (tile instanceof MultiTileEntityBoilerTank) {
            appendBoiler(tip, data, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityGeneratorSolid) {
            appendSolidGenerator(tip, data);
        } else if (tile instanceof MultiTileEntityGeneratorFluidBed) {
            appendFluidBed(tip, data, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityGeneratorLiquid) {
            appendLiquidGenerator(tip, data, FM.Burn.mRecipeFluidMap, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityRock) {
            addItem(tip, "rock_content", getItem(data, "gt.value"));
        } else if (tile instanceof TileEntityBase08FluidContainer) {
            if (throughMultiblockPart) {
                addFluidGauge(tip, "tank", getFluid(data, "gt.tank"), data.getInteger("gtquality.capacity"));
            }
        } else if (tile instanceof MultiTileEntityMultiBlockPart) {
            return;
        } else if (tile instanceof MultiTileEntityAnvil) {
            appendAnvil(tip, data, accessor);
        } else if (tile instanceof MultiTileEntityEngineSteam) {
            appendSteamEngine(tip, data);
        } else if (tile instanceof MultiTileEntityTurbineSteam) {
            appendSteamTurbine(tip, data);
        } else if (tile instanceof MultiTileEntityAxle) {
            addLine(tip, "transfer_ru", data.getLong("gt.transfer.ru") + " RU/t");
        } else if (tile instanceof MultiTileEntityWireElectric) {
            addLine(tip, "transfer_eu", data.getLong("gt.transfer.eu") + " EU/t");
            if (data.hasKey("gtquality.energy.output")) {
                addLine(tip, "current", averageText(data.getDouble("gtquality.energy.output"), "A"));
            }
        } else if (tile instanceof MultiTileEntityFluidSpring) {
            FluidStack fluid = getFluid(data, "gt.spring");
            if (fluid != null) {
                addLine(tip, "spring_fluid", fluid.getLocalizedName());
                addLine(tip, "spring_rate", formatTime(fluid.amount) + " / bucket");
            }
        } else if (tile instanceof MultiTileEntityMixingBowl) {
            appendMixingBowl(tip, data, throughMultiblockPart);
        } else if (tile instanceof TileEntityBase08Barrel || tile instanceof MultiTileEntityTank) {
            if (throughMultiblockPart) {
                addFluidGauge(tip, "tank", getFluid(data, "gt.tank"), data.getInteger("gtquality.capacity"));
            }
        } else if (tile instanceof MultiTileEntityPipeFluid) {
            if (throughMultiblockPart) appendPipe(tip, data);
        } else if (tile instanceof MultiTileEntitySiftingTable) {
            appendSifter(tip, data);
        } else if (tile instanceof MultiTileEntityMotorLiquid) {
            appendLiquidMotor(tip, data, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityReactorCore) {
            appendReactor(tip, data, throughMultiblockPart);
        } else if (tile instanceof MultiTileEntityBush) {
            appendBush(tip, data);
        }

        if (throughMultiblockPart && !hasExplicitFluidGauges(tile) && data.hasKey(GT6WailaData.FLUIDS)) {
            appendFluidStorage(tip, data);
        }
    }

    private static boolean hasExplicitFluidGauges(TileEntity tile) {
        return tile instanceof MultiTileEntityBoilerTank || tile instanceof MultiTileEntityGeneratorFluidBed
            || tile instanceof MultiTileEntityGeneratorLiquid
            || tile instanceof TileEntityBase08FluidContainer
            || tile instanceof MultiTileEntityMixingBowl
            || tile instanceof TileEntityBase08Barrel
            || tile instanceof MultiTileEntityTank
            || tile instanceof MultiTileEntityPipeFluid
            || tile instanceof MultiTileEntityMotorLiquid
            || tile instanceof MultiTileEntityReactorCore;
    }

    private static void appendMoldInfo(List<String> tip, MultiTileEntityMold mold, NBTTagCompound data) {
        addLine(
            tip,
            "temperature",
            data.getLong("gt.temperature") + "K/" + data.getLong("gtquality.max_temperature") + "K");

        OreDictPrefix prefix = mold.getMoldRecipe(data.getInteger("gt.mold"));
        addLine(tip, "mold_produces", prefix == null ? tr("mold_unselected") : prefix.mNameLocal);

        byte directions = data.getByte("gt.connection");
        StringBuilder autoInputDirections = new StringBuilder();
        for (byte side : CS.COMPASS_DIRECTIONS) {
            if (!CS.SIDES_HORIZONTAL[side] || (directions & CS.SBIT[side]) == 0) continue;
            if (autoInputDirections.length() > 0) autoInputDirections.append('&');
            autoInputDirections.append(tr(cardinalDirectionKey(side)));
        }
        addLine(
            tip,
            "mold_auto_input_directions",
            autoInputDirections.length() == 0 ? tr("mold_no_directions") : autoInputDirections.toString());
        addLine(
            tip,
            "mold_redstone_mode",
            data.getBoolean("gt.mode") ? tr("mold_redstone_requires_signal") : tr("mold_redstone_uncontrolled"));
    }

    private static String cardinalDirectionKey(byte side) {
        if (side == CS.SIDE_NORTH) return "direction.north";
        if (side == CS.SIDE_EAST) return "direction.east";
        if (side == CS.SIDE_SOUTH) return "direction.south";
        return "direction.west";
    }

    private static void appendBoiler(List<String> tip, NBTTagCompound data, boolean throughMultiblockPart) {
        NBTTagCompound params = data.getCompoundTag(GT6WailaData.PARAMS);
        FluidStack fuel = getFluid(data, "gt.tank.0");
        FluidStack steam = getFluid(data, "gt.tank.1");
        long steamCapacity = Math.max(1, params.getLong("gt.capacity.su"));
        if (throughMultiblockPart) {
            addFluidGauge(tip, "fuel", fuel, 4000);
            addProgressGauge(tip, "steam", steam == null ? 0 : steam.amount, steamCapacity, steam);
        }
        addLine(tip, "heat", data.getLong("gt.energy") + " HU");

        long steamAmount = steam == null ? 0 : steam.amount;
        long outFactor = Math.max(0, Math.min(3, 4 * steamAmount / steamCapacity - 1));
        int pressure = Math.max(0, Math.min(31, data.getInteger("gt.boiler.pressure")));
        addLine(tip, "boiler_pressure", pressure + " / 31 (" + formatPercent(pressure * 100.0 / 31) + ")");
        long efficiency = data.hasKey("gt.eff") ? data.getLong("gt.eff") : 10000;
        addLine(tip, "efficiency", formatPercent(efficiency / 100.0));
        addLine(tip, "steam_output", params.getLong("gt.output.su") * outFactor + " L/t");
    }

    private static void appendSolidGenerator(List<String> tip, NBTTagCompound data) {
        ItemStack fuel = getInventory(data).get(0);
        ItemStack ash = getInventory(data).get(1);
        if (ash == null && fuel != null && FM.Furnace.mRecipeItemMap.get(fuel) == null) {
            ash = fuel;
            fuel = null;
        }
        addItem(tip, "fuel", fuel);
        addItem(tip, "ash", ash);
        if (data.hasKey("gt.active")) {
            long output = data.getCompoundTag(GT6WailaData.PARAMS)
                .getLong("gt.output");
            long ticks = output <= 0 ? data.getLong("gt.energy") : data.getLong("gt.energy") / output;
            addLine(tip, "burn_time", formatTime(ticks));
            addLine(tip, "heat_output", output + " HU/t");
        }
    }

    private static void appendFluidBed(List<String> tip, NBTTagCompound data, boolean throughMultiblockPart) {
        ItemStack fuel = getInventory(data).get(0);
        ItemStack ash = getInventory(data).get(1);
        if (ash == null && fuel != null && FM.FluidBed.mRecipeItemMap.get(fuel) == null) {
            ash = fuel;
            fuel = null;
        }
        if (throughMultiblockPart) addFluidGauge(tip, "calcite", getFluid(data, "gt.tank"), 1000);
        addItem(tip, "fuel", fuel);
        addItem(tip, "ash", ash);
        if (data.hasKey("gt.active")) {
            long output = data.getCompoundTag(GT6WailaData.PARAMS)
                .getLong("gt.output");
            long ticks = output <= 0 ? data.getLong("gt.energy") : data.getLong("gt.energy") / output;
            addLine(tip, "burn_time", formatTime(ticks));
            addLine(tip, "heat_output", output + " HU/t");
        }
    }

    private static void appendLiquidGenerator(List<String> tip, NBTTagCompound data, Map<String, ?> recipeMap,
        boolean throughMultiblockPart) {
        FluidStack fuel = getFluid(data, "gt.tank");
        long output = Math.max(
            1,
            data.getCompoundTag(GT6WailaData.PARAMS)
                .getLong("gt.output"));
        if (throughMultiblockPart) addFluidGauge(tip, "fuel", fuel, output * 10);
        if (data.hasKey("gt.active")) {
            double rate = getFuelConsumption(recipeMap, fuel, output);
            addLine(tip, "fuel_rate", String.format(Locale.ROOT, "%.2f L/t", rate));
            addLine(tip, "heat_output", output + " HU/t");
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

    private static void appendAnvil(List<String> tip, NBTTagCompound data, IWailaDataAccessor accessor) {
        long durability = data.getLong("gt.durability") / 1000;
        addLine(tip, "anvil_durability", (durability / 10) + "." + (durability % 10));
        int side = accessor.getPosition() == null ? -1 : accessor.getPosition().sideHit;
        int facing = data.getInteger("gt.facing");
        boolean endFace = side >= 0
            && ((facing == 2 || facing == 3) ? side >= 4 : (facing == 4 || facing == 5) && side > 1 && side < 4);
        if (endFace) {
            boolean bigEnd = facing == 2 || facing == 3 ? (side - facing) % 2 == 1 : (facing - side) % 2 == 1;
            addLine(tip, "anvil_end", tr(bigEnd ? "anvil_big" : "anvil_small"));
        }
    }

    private static void appendSteamEngine(List<String> tip, NBTTagCompound data) {
        NBTTagCompound params = data.getCompoundTag(GT6WailaData.PARAMS);
        long capacity = Math.max(1, params.getLong(CS.NBT_CAPACITY));
        long energy = data.getLong(CS.NBT_ENERGY);
        addProgressGauge(tip, "stored_ku", energy, capacity, null);
        long output = params.getLong("gt.output");
        long state = data.getLong(CS.NBT_VISUAL);
        long efficiency = data.getLong(CS.NBT_EFFICIENCY);
        long ku = output * (state + 1) / 16;
        long steam = efficiency <= 0 ? 0 : ku * 2 * 10000 / efficiency;
        if (!data.hasKey(CS.NBT_ACTIVE)) {
            ku = 0;
            steam = 0;
        }
        addLine(tip, "energy_output", ku + " KU/t");
        addLine(tip, "steam_input", steam + " L/t");
    }

    private static void appendSteamTurbine(List<String> tip, NBTTagCompound data) {
        long output = data.hasKey("gt.output.su") ? data.getLong("gt.output.su") : amount(getFluid(data, "gt.tank.0"));
        long input = data.getCompoundTag(GT6WailaData.PARAMS)
            .getLong("gt.input");
        if (output > input * 2) {
            addLine(tip, "state", tr("overpowered"));
        } else {
            addLine(tip, "steam_input", output + " L/t");
            addLine(tip, "energy_output", output / 3 + " RU/t");
        }
    }

    private static void appendMixingBowl(List<String> tip, NBTTagCompound data, boolean throughMultiblockPart) {
        Map<Integer, ItemStack> inventory = getInventory(data);
        List<ItemStack> inputs = new ArrayList<>();
        for (Map.Entry<Integer, ItemStack> entry : inventory.entrySet()) {
            if (entry.getKey() != 6) mergeStack(inputs, entry.getValue());
        }
        if (!inputs.isEmpty()) {
            tip.add(tr("item_inputs") + ":");
            addLimitedItemLines(tip, inputs, false);
        }
        addItem(tip, "item_output", inventory.get(6));
        if (throughMultiblockPart) {
            for (int i = 0; i < 6; i++) addFluidSlot(tip, "fluid_input", i, getFluid(data, "gt.tank.in." + i));
            for (int i = 0; i < 2; i++) addFluidSlot(tip, "fluid_output", i, getFluid(data, "gt.tank.out." + i));
        }
    }

    private static void appendPipe(List<String> tip, NBTTagCompound data) {
        boolean wide = data.hasKey("gt.mlast.8");
        int columns = wide ? 3 : 2;
        int count = columns * columns;
        for (int i = 0; i < count; i++) {
            FluidStack fluid = getFluid(data, "gt.tank." + i);
            String suffix = fluid == null ? tr("empty") : fluid.amount + " mB " + fluid.getLocalizedName();
            tip.add(tr("tank") + " " + (i + 1) + ": " + SpecialChars.AQUA + suffix);
        }
    }

    private static void appendSifter(List<String> tip, NBTTagCompound data) {
        Map<Integer, ItemStack> inventory = getInventory(data);
        addItem(tip, "item_input", inventory.get(0));
        int lastSlot = inventory.keySet()
            .stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0);
        addItems(tip, "item_output", inventory, 1, lastSlot + 1);
    }

    private static void appendLiquidMotor(List<String> tip, NBTTagCompound data, boolean throughMultiblockPart) {
        long output = data.getCompoundTag(GT6WailaData.PARAMS)
            .getLong("gt.output");
        FluidStack fuel = getFluid(data, "gt.tank.0");
        if (throughMultiblockPart) {
            long capacity = Math.max(1, output * 10);
            addFluidGauge(tip, "fuel", fuel, capacity);
            addFluidGauge(tip, "exhaust", getFluid(data, "gt.tank.1"), capacity);
        }
        if (data.hasKey("gt.energy")) {
            addLine(
                tip,
                "fuel_rate",
                String.format(Locale.ROOT, "%.2f L/t", getFuelConsumption(FM.Engine.mRecipeFluidMap, fuel, output)));
            addLine(tip, "energy_output", output + " RU/t");
        }
    }

    private static void appendReactor(List<String> tip, NBTTagCompound data, boolean throughMultiblockPart) {
        FluidStack coolant = getFluid(data, "gt.tank.0");
        if (throughMultiblockPart) {
            addFluidGauge(tip, "coolant", coolant, 64000);
            addFluidGauge(tip, "hot_fluid", getFluid(data, "gt.tank.1"), 64000);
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
            addLine(tip, "reactor_rod", entry.getKey() + ": " + rod.getDisplayName() + durability);
        }
        if (coolant != null && MT.Sn.mLiquid.isFluidEqual(coolant)) heat = (long) Math.ceil(heat / 3.0);
        else if (coolant != null && MT.Na.mLiquid.isFluidEqual(coolant)) heat = (long) Math.ceil(heat / 6.0);
        if (heat != 0) addLine(tip, "heat_output", heat + " HU/t");

        StringBuilder neutrons = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            if (!data.hasKey("gt.value.o." + i)) continue;
            if (neutrons.length() != 0) neutrons.append(" | ");
            neutrons.append(i)
                .append(": ")
                .append(data.getLong("gt.value.o." + i));
        }
        if (neutrons.length() != 0) addLine(tip, "neutron_count", neutrons.toString());
    }

    private static void appendBush(List<String> tip, NBTTagCompound data) {
        long state = data.getLong("gt.state");
        long progress = data.getLong("gt.progress");
        if (state == 3) {
            addProgressGauge(tip, "growth", 1, 1, null, tr("mature"));
        } else {
            long current = state * 256 + progress + (progress < 0 ? 256 : 0);
            addProgressGauge(tip, "growth", Math.max(0, current), 768, null);
        }
        addItem(tip, "crop_output", getItem(data, "gt.value"));
    }

    private static void appendEnergyAverages(List<String> tip, NBTTagCompound data) {
        if (!data.hasKey("gtquality.energy.unit")) return;
        double generated = data.getDouble("gtquality.energy.generated");
        double output = data.getDouble("gtquality.energy.output");
        String unit = data.getString("gtquality.energy.unit") + "/t";
        EnergyWindow.Lines lines = EnergyWindow.lines(generated, output);
        if (lines == EnergyWindow.Lines.MERGED) {
            tip.add(SpecialChars.AQUA + averageText(generated, unit));
        } else {
            if (lines == EnergyWindow.Lines.GENERATED || lines == EnergyWindow.Lines.BOTH) {
                addLine(tip, "energy_generated", averageText(generated, unit));
            }
            if (lines == EnergyWindow.Lines.OUTPUT || lines == EnergyWindow.Lines.BOTH) {
                addLine(tip, "energy_output", averageText(output, unit));
            }
        }
    }

    private static String averageText(double value, String unit) {
        return RecipeTiming.number(value) + unit + " (" + tr("average_1s") + ")";
    }

    private static void appendBasicMachineInfo(List<String> tip, NBTTagCompound data) {
        boolean active = data.getBoolean(GT6WailaData.RECIPE_ACTIVE);
        boolean completed = data.getBoolean(GT6WailaData.RECIPE_COMPLETED);
        if (active || completed) {
            long maxProgress = Math
                .max(1, active ? data.getLong("gt.maxprogress") : data.getLong("gtquality.recipe.work"));
            long progress = completed && !active ? maxProgress : data.getLong("gt.progress");
            addRecipeProgress(tip, progress, maxProgress, data.getLong("gtquality.recipe.power"));
            if (data.hasKey("gtquality.recipe.rate")) {
                double rate = data.getDouble("gtquality.recipe.rate");
                String rateColor = rate < 1 ? SpecialChars.RED : SpecialChars.GREEN;
                long maxPower = data.getLong("gtquality.recipe.max_power");
                boolean hasMaximum = maxPower > 0 && data.hasKey("gtquality.recipe.max_rate");
                String maximumRate = hasMaximum
                    ? "/" + RecipeTiming.number(data.getDouble("gtquality.recipe.max_rate")) + "x"
                    : "";
                String maximumPower = hasMaximum ? "/" + maxPower + "GUt" : "";
                tip.add(
                    GT6WailaTextRenderer.create(
                        tr("effective_rate") + ": "
                            + rateColor
                            + RecipeTiming.number(rate)
                            + "x"
                            + SpecialChars.GRAY
                            + maximumRate
                            + " ("
                            + rateColor
                            + data.getLong("gtquality.recipe.input_power")
                            + "GUt"
                            + SpecialChars.GRAY
                            + maximumPower
                            + ")",
                        0.75F));
            }

            Map<Integer, ItemStack> itemOutputs = getItemList(data.getTagList(GT6WailaData.RECIPE_ITEM_OUTPUTS, 10));
            addRecipeItems(tip, "recipe_item_outputs", itemOutputs);

            NBTTagList fluidOutputs = data.getTagList(GT6WailaData.RECIPE_FLUID_OUTPUTS, 10);
            if (fluidOutputs.tagCount() > 0) tip.add(tr("recipe_fluid_outputs") + ":");
            for (int i = 0; i < fluidOutputs.tagCount(); i++) {
                FluidStack fluid = FluidStack.loadFluidStackFromNBT(fluidOutputs.getCompoundTagAt(i));
                addNamedFluid(tip, fluid);
            }
        }
    }

    private static void appendBasicMachineState(List<String> tip, NBTTagCompound data) {
        String state;
        if (!data.getBoolean(GT6WailaData.STATE_ON) || !data.getBoolean(GT6WailaData.STATE_PASSIVE)) {
            state = "state.stopped";
        } else if (data.getBoolean(GT6WailaData.STATE_ACTIVE)
            && ((data.getBoolean(GT6WailaData.RECIPE_ACTIVE) && data.getLong("gt.maxprogress") > 0)
                || data.getBoolean(GT6WailaData.RECIPE_COMPLETED))) {
                    state = "state.running";
                } else
            if (!data.getBoolean(GT6WailaData.RECIPE_ACTIVE) && data.getLong("gt.maxprogress") <= 0) {
                state = "state.idle";
            } else {
                state = "state.stopped";
            }
        addStateLine(tip, state);
    }

    private static void appendInterfaceMachineState(List<String> tip, NBTTagCompound data) {
        String state = !data.getBoolean(GT6WailaData.STATE_ON) || !data.getBoolean(GT6WailaData.STATE_PASSIVE)
            ? "state.stopped"
            : data.getBoolean(GT6WailaData.STATE_ACTIVE) ? "state.running" : "state.idle";
        addStateLine(tip, state);
    }

    private static void addStateLine(List<String> tip, String stateKey) {
        String color = "state.running".equals(stateKey) ? SpecialChars.GREEN
            : "state.idle".equals(stateKey) ? SpecialChars.YELLOW : SpecialChars.RED;
        tip.add(tr("state") + ": " + color + tr(stateKey));
    }

    private static void appendMaterials(List<String> tip, NBTTagCompound materials) {
        StringBuilder row = new StringBuilder();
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
            else row.append(SpecialChars.YELLOW)
                .append(" | ");
            row.append(SpecialChars.WHITE)
                .append(
                    String.format(
                        Locale.ROOT,
                        "%.3f %s",
                        amount / 1000.0,
                        StatCollector.translateToLocal("gt.material." + material.mNameInternal)));
            rowCount++;
            if (i % 4 == 3 || i == 31 || !materials.hasKey(Integer.toString(i + 1))) {
                tip.add(String.format("%s %d–%d: ", tr("materials"), rowStart + 1, i + 1) + row);
                row = new StringBuilder();
                rowCount = 0;
            }
        }
    }

    private static void addFluidSlot(List<String> tip, String key, int slot, FluidStack fluid) {
        if (fluid == null) return;
        tip.add(tr(key) + " " + (slot + 1) + ": " + SpecialChars.AQUA + fluidLine(fluid));
    }

    private static void addNamedFluid(List<String> tip, FluidStack fluid) {
        if (fluid == null || fluid.amount <= 0) return;
        tip.add(
            GT6WailaFluidRenderer.createIcon(
                fluid.getFluid()
                    .getName(),
                fluid.getLocalizedName(),
                fluid.amount));
    }

    private static String fluidLine(FluidStack fluid) {
        return fluid.amount + " mB " + fluid.getLocalizedName();
    }

    private static void addFluidGauge(List<String> tip, String key, FluidStack fluid, long capacity) {
        addFluidBar(tip, tr(key), fluid, amount(fluid), capacity);
    }

    private static void addFluidBar(List<String> tip, String label, FluidStack fluid, long amount, long capacity) {
        String fluidName = fluid == null ? null
            : fluid.getFluid()
                .getName();
        String localized = fluid == null ? tr("empty") : fluid.getLocalizedName();
        tip.add(GT6WailaFluidRenderer.create(label, fluidName, localized, amount, capacity));
    }

    private static void addRecipeProgress(List<String> tip, long current, long max, long power) {
        long safeMax = Math.max(1, max);
        long safeCurrent = Math.max(0, Math.min(current, safeMax));
        long percentage = Math.round(safeCurrent * 100.0 / safeMax);
        String text = tr("progress_short") + ": " + percentage + "% " + RecipeTiming.times(safeCurrent, safeMax, power);
        tip.add(progressBar(text, safeCurrent / (double) safeMax));
    }

    private static void addProgressGauge(List<String> tip, String key, long current, long max, FluidStack overlay) {
        addProgressGauge(tip, key, current, max, overlay, null);
    }

    private static void addProgressGauge(List<String> tip, String key, long current, long max, FluidStack overlay,
        String valueOverride) {
        long safeMax = Math.max(1, max);
        long safeCurrent = Math.max(0, Math.min(current, safeMax));
        if (overlay != null) {
            addFluidBar(tip, tr(key), overlay, current, max);
            return;
        }
        String text = tr(key) + ": "
            + (valueOverride == null
                ? Math.max(0, current) + " / "
                    + Math.max(0, max)
                    + " ("
                    + formatPercent(current * 100.0 / safeMax)
                    + ")"
                : valueOverride);
        tip.add(progressBar(text, safeCurrent / (double) safeMax));
    }

    private static String progressBar(String text, double ratio) {
        double safeRatio = Math.max(0.0, Math.min(1.0, ratio));
        return SpecialChars.getRenderString(
            "waila.bar",
            text,
            Integer.toString(0xFFFFEE55),
            Integer.toString(0xFFFFA500),
            String.format(Locale.ROOT, "%.6f", safeRatio));
    }

    private static void addLine(List<String> tip, String key, String value) {
        tip.add(tr(key) + ": " + SpecialChars.AQUA + value);
    }

    private static void addItem(List<String> tip, String key, ItemStack stack) {
        if (stack == null) return;
        tip.add(tr(key) + ":");
        tip.add(itemLine(stack, false));
    }

    private static String itemLine(ItemStack stack, boolean forceCount) {
        StringBuilder line = new StringBuilder();
        line.append(GT6WailaItemRenderer.create(stack));
        if (stack != null) {
            line.append(' ');
            line.append(stack.getDisplayName());
            if (forceCount || stack.stackSize > 1) line.append(" x")
                .append(stack.stackSize);
        }
        return line.toString();
    }

    private static String compactItemLine(ItemStack stack, boolean forceCount) {
        StringBuilder text = new StringBuilder();
        text.append(stack.getDisplayName());
        if (forceCount || stack.stackSize > 1) text.append(" x")
            .append(stack.stackSize);
        return GT6WailaItemRenderer.createLine(stack, text.toString(), 0.75F);
    }

    private static void addItems(List<String> tip, String key, Map<Integer, ItemStack> inventory, int from, int to) {
        addItemList(tip, key, inventory, from, to);
    }

    private static void addItemList(List<String> tip, String key, Map<Integer, ItemStack> inventory, int from, int to) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = from; i < to; i++) mergeStack(items, inventory.get(i));
        if (items.isEmpty()) return;
        tip.add(tr(key) + ":");
        addLimitedItemLines(tip, items, false);
    }

    private static void mergeStack(List<ItemStack> items, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || IL.Display_Fluid.equal(stack, true, true)) return;
        ItemStack normalized = stack.copy();
        normalized.stackSize = 1;
        for (ItemStack existing : items) {
            ItemStack comparable = existing.copy();
            comparable.stackSize = 1;
            if (ItemStack.areItemStacksEqual(comparable, normalized)) {
                existing.stackSize += stack.stackSize;
                return;
            }
        }
        items.add(stack.copy());
    }

    private static void addLimitedItemLines(List<String> tip, List<ItemStack> items, boolean forceCount) {
        int limit = Math.min(MAX_INTERNAL_ITEM_TYPES, items.size());
        for (int i = 0; i < limit; i++) {
            ItemStack stack = items.get(i);
            tip.add(compactItemLine(stack, forceCount));
        }
        if (items.size() > limit) {
            tip.add(String.format(Locale.ROOT, tr("more_items"), items.size() - limit));
        }
    }

    private static void addRecipeItems(List<String> tip, String key, Map<Integer, ItemStack> items) {
        if (items.isEmpty()) return;
        tip.add(tr(key) + ":");
        for (ItemStack stack : items.values()) tip.add(compactItemLine(stack, true));
    }

    private static void appendFluidStorage(List<String> tip, NBTTagCompound data) {
        NBTTagList fluids = data.getTagList(GT6WailaData.FLUIDS, 10);
        for (int i = 0; i < fluids.tagCount(); i++) {
            NBTTagCompound entry = fluids.getCompoundTagAt(i);
            FluidStack fluid = FluidStack.loadFluidStackFromNBT(entry);
            long amount = longValue(entry, "a", fluid == null ? 0 : fluid.amount);
            if (fluid == null || amount <= 0) continue;
            long capacity = longValue(entry, "c", 0L);
            addFluidBar(tip, "", fluid, amount, capacity);
        }
    }

    private static long longValue(NBTTagCompound data, String key, long fallback) {
        if (data.hasKey(key, 4)) return data.getLong(key);
        if (data.hasKey(key, 3)) return data.getInteger(key);
        return fallback;
    }

    private static void appendStorage(List<String> tip, TileEntity tile, NBTTagCompound data,
        IWailaDataAccessor accessor) {
        NBTTagCompound storage = data.getCompoundTag(GT6WailaData.STORAGE);
        if (tile instanceof MultiTileEntityDrawerQuad) {
            MultiTileEntityDrawerQuad drawer = (MultiTileEntityDrawerQuad) tile;
            MovingObjectPosition hit = accessor.getPosition();
            if (hit == null || hit.hitVec == null || hit.sideHit != drawer.mFacing) return;
            float[] coords = UT.Code.getFacingCoordsClicked(
                drawer.mFacing,
                (float) (hit.hitVec.xCoord - hit.blockX),
                (float) (hit.hitVec.yCoord - hit.blockY),
                (float) (hit.hitVec.zCoord - hit.blockZ));
            int index = (coords[0] > 0.5F ? 1 : 0) | (coords[1] > 0.5F ? 2 : 0);
            addStoredItems(tip, storage.getTagList(Integer.toString(index), 10));
            return;
        }
        addStoredItems(tip, storage.getTagList("0", 10));
    }

    private static void addStoredItems(List<String> tip, NBTTagList list) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < list.tagCount(); i++) {
            mergeStack(items, ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i)));
        }
        addLimitedItemLines(tip, items, false);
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

    private static void appendHarvest(List<String> tip, IWailaDataAccessor accessor) {
        Block block = accessor.getBlock();
        if (block == null || (!MD.GT.owns(block) && !MD.GAPI.owns(block))) return;
        int meta = accessor.getMetadata();
        String tool = block.getHarvestTool(meta);
        addLine(
            tip,
            "harvest_tool",
            tool == null || tool.isEmpty() ? tr("no_tool") : LH.get(CS.TOOL_LOCALISER_PREFIX + tool, tool));
        EntityPlayer player = accessor.getPlayer();
        ItemStack held = player == null ? null : player.getHeldItem();
        boolean harvestable;
        if (held != null && held.getItem() instanceof MultiItemTool) {
            boolean effective = ((MultiItemTool) held.getItem()).getDigSpeed(held.copy(), block, meta) > 0;
            harvestable = block.getMaterial()
                .isToolNotRequired() || effective;
        } else if (player != null) {
            harvestable = block.canHarvestBlock(player, meta);
        } else {
            harvestable = block.getMaterial()
                .isToolNotRequired();
        }
        tip.add(
            tr("harvestable") + ": "
                + (harvestable ? SpecialChars.GREEN : SpecialChars.RED)
                + tr(harvestable ? "harvestable.yes" : "harvestable.no"));
    }

    private static String tr(String key) {
        return StatCollector.translateToLocal("gtquality.wdmla." + key);
    }
}
