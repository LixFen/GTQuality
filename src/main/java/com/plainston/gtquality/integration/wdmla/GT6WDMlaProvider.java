package com.plainston.gtquality.integration.wdmla;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;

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
import com.plainston.gtquality.integration.GT6HudData;
import com.plainston.gtquality.integration.HudItems;

import gregapi.data.CS;
import gregapi.data.FM;
import gregapi.data.MT;
import gregapi.oredict.OreDictMaterial;
import gregapi.oredict.OreDictPrefix;
import gregapi.tileentity.connectors.MultiTileEntityAxle;
import gregapi.tileentity.connectors.MultiTileEntityPipeFluid;
import gregapi.tileentity.connectors.MultiTileEntityWireElectric;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;
import gregapi.tileentity.multiblocks.MultiTileEntityMultiBlockPart;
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
import gregtech.tileentity.multiblocks.MultiTileEntityCrucible;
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

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public boolean shouldRequestData(BlockAccessor accessor) {
        return GT6HudData.hasDirectDetails(accessor.getTileEntity());
    }

    @Override
    public void appendServerData(NBTTagCompound data, BlockAccessor accessor) {
        GT6HudData.WDMLA.appendServerData(accessor.getTileEntity(), accessor.getWorld(), data);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor) {
        TileEntity tile = accessor.getTileEntity();
        NBTTagCompound data = accessor.getServerData();
        if (tile instanceof MultiTileEntityMultiBlockPart) {
            if (accessor.showDetails() && data.getBoolean(GT6HudData.READY)) {
                int side = accessor.getHitResult() == null ? -1 : accessor.getHitResult().sideHit;
                appendMultiblockPartDetails(tooltip, data, side);
            }
            if (!data.hasKey(GT6HudData.TARGET)) {
                if (data.getBoolean(GT6HudData.READY)) appendMachineInfo(tooltip, tile, data, accessor, false);
                return;
            }
            int x = data.getInteger("gt.target.x");
            int y = data.getInteger("gt.target.y");
            int z = data.getInteger("gt.target.z");
            TileEntity target = accessor.getWorld()
                .getTileEntity(x, y, z);
            NBTTagCompound targetData = data.getCompoundTag(GT6HudData.TARGET);
            if (target != null && targetData.getBoolean(GT6HudData.READY)) {
                appendMachineInfo(tooltip, target, targetData, accessor, true);
            }
            return;
        }
        if (tile != null && data.getBoolean(GT6HudData.READY)) appendMachineInfo(tooltip, tile, data, accessor, false);
    }

    private static void appendMultiblockPartDetails(ITooltip tooltip, NBTTagCompound data, int side) {
        if (side < 0 || side >= 6) return;
        int bit = 1 << side;
        NBTTagCompound inputTypes = data.getCompoundTag(GT6HudData.PART_ENERGY_INPUT_TYPES);
        NBTTagCompound outputTypes = data.getCompoundTag(GT6HudData.PART_ENERGY_OUTPUT_TYPES);
        appendPartEnergyTypes(tooltip, inputTypes.getTagList(Integer.toString(side), 8), "part_energy_input");
        NBTTagList energyOutput = outputTypes.getTagList(Integer.toString(side), 8);
        appendPartEnergyTypes(tooltip, energyOutput, "part_energy_output");
        if (energyOutput.tagCount() > 0
            && GT6HudData.hasSide(data.getInteger(GT6HudData.PART_ENERGY_AUTO_OUTPUT_SIDES), side)) {
            tooltip
                .text(String.format(Locale.ROOT, tr("part_energy_active_output"), partEnergyTypeNames(energyOutput)));
        }
        if (GT6HudData.hasSide(data.getInteger(GT6HudData.PART_FLUID_INPUT_SIDES), side))
            tooltip.text(tr("part_fluid_input"));
        if (GT6HudData.hasSide(data.getInteger(GT6HudData.PART_FLUID_OUTPUT_SIDES), side)) {
            tooltip.text(tr("part_fluid_output"));
            appendPartAutoOutput(
                tooltip,
                data,
                side,
                GT6HudData.PART_FLUID_AUTO_OUTPUT_SIDES,
                GT6HudData.PART_FLUID_AUTO_OUTPUT_DISABLED_SIDES,
                "part_fluid_active_output",
                "part_fluid_auto_output_disabled");
        }
        if (GT6HudData.hasSide(data.getInteger(GT6HudData.PART_ITEM_INPUT_SIDES), side))
            tooltip.text(tr("part_item_input"));
        if (GT6HudData.hasSide(data.getInteger(GT6HudData.PART_ITEM_OUTPUT_SIDES), side)) {
            tooltip.text(tr("part_item_output"));
            appendPartAutoOutput(
                tooltip,
                data,
                side,
                GT6HudData.PART_ITEM_AUTO_OUTPUT_SIDES,
                GT6HudData.PART_ITEM_AUTO_OUTPUT_DISABLED_SIDES,
                "part_item_active_output",
                "part_item_auto_output_disabled");
        }
    }

    private static void appendPartAutoOutput(ITooltip tooltip, NBTTagCompound data, int side, String enabledSidesKey,
        String disabledSidesKey, String enabledLabelKey, String disabledLabelKey) {
        String labelKey;
        if (GT6HudData.hasSide(data.getInteger(enabledSidesKey), side)) labelKey = enabledLabelKey;
        else if (GT6HudData.hasSide(data.getInteger(disabledSidesKey), side)) labelKey = disabledLabelKey;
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

    private static void appendMachineInfo(ITooltip tooltip, TileEntity tile, NBTTagCompound data,
        BlockAccessor accessor, boolean throughMultiblockPart) {
        if (data.getBoolean(GT6HudData.STATE_SUPPORTED)) {
            addStateLine(tooltip, GT6HudData.stateKey(data, tile instanceof MultiTileEntityBasicMachine));
        }
        if (tile instanceof MultiTileEntityBasicMachine) appendBasicMachineInfo(tooltip, data);
        appendEnergyAverages(tooltip, data);

        if (tile instanceof MultiTileEntitySmeltery || tile instanceof MultiTileEntityCrucible) {
            addLine(
                tooltip,
                "temperature",
                data.getLong("gt.temperature") + " / " + data.getLong("gtquality.max_temperature") + " K");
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
            appendLiquidGenerator(tooltip, data, throughMultiblockPart);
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
        NBTTagCompound params = data.getCompoundTag(GT6HudData.PARAMS);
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
        Map<Integer, ItemStack> inventory = HudItems.getInventory(data);
        ItemStack fuel = inventory.get(0);
        ItemStack ash = inventory.get(1);
        if (ash == null && fuel != null && FM.Furnace.mRecipeItemMap.get(fuel) == null) {
            ash = fuel;
            fuel = null;
        }
        addItem(tooltip, "fuel", fuel);
        addItem(tooltip, "ash", ash);
        if (data.hasKey("gt.active")) {
            long output = data.getCompoundTag(GT6HudData.PARAMS)
                .getLong("gt.output");
            long ticks = output <= 0 ? data.getLong("gt.energy") : data.getLong("gt.energy") / output;
            addLine(tooltip, "burn_time", formatTime(ticks));
            addLine(tooltip, "heat_output", output + " HU/t");
        }
    }

    private static void appendFluidBed(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        Map<Integer, ItemStack> inventory = HudItems.getInventory(data);
        ItemStack fuel = inventory.get(0);
        ItemStack ash = inventory.get(1);
        if (ash == null && fuel != null && FM.FluidBed.mRecipeItemMap.get(fuel) == null) {
            ash = fuel;
            fuel = null;
        }
        if (throughMultiblockPart) addFluidGauge(tooltip, "calcite", getFluid(data, "gt.tank"), 1000);
        addItem(tooltip, "fuel", fuel);
        addItem(tooltip, "ash", ash);
        if (data.hasKey("gt.active")) {
            long output = data.getCompoundTag(GT6HudData.PARAMS)
                .getLong("gt.output");
            long ticks = output <= 0 ? data.getLong("gt.energy") : data.getLong("gt.energy") / output;
            addLine(tooltip, "burn_time", formatTime(ticks));
            addLine(tooltip, "heat_output", output + " HU/t");
        }
    }

    private static void appendLiquidGenerator(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        long output = Math.max(
            1,
            data.getCompoundTag(GT6HudData.PARAMS)
                .getLong("gt.output"));
        if (throughMultiblockPart) addFluidGauge(tooltip, "fuel", getFluid(data, "gt.tank"), output * 10);
        if (data.hasKey("gt.active")) {
            double rate = data.getDouble(GT6HudData.FUEL_RATE);
            addLine(tooltip, "fuel_rate", String.format(Locale.ROOT, "%.2f L/t", rate));
            addLine(tooltip, "heat_output", output + " HU/t");
        }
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
        NBTTagCompound params = data.getCompoundTag(GT6HudData.PARAMS);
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
        long input = data.getCompoundTag(GT6HudData.PARAMS)
            .getLong("gt.input");
        if (output > input * 2) {
            addLine(tooltip, "state", tr("overpowered"));
        } else {
            addLine(tooltip, "steam_input", output + " L/t");
            addLine(tooltip, "energy_output", output / 3 + " RU/t");
        }
    }

    private static void appendMixingBowl(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        Map<Integer, ItemStack> inventory = HudItems.getInventory(data);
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
        Map<Integer, ItemStack> inventory = HudItems.getInventory(data);
        addItem(tooltip, "item_input", inventory.get(0));
        int lastSlot = inventory.keySet()
            .stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0);
        addItems(tooltip, "item_output", inventory, 1, lastSlot + 1);
    }

    private static void appendLiquidMotor(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        long output = data.getCompoundTag(GT6HudData.PARAMS)
            .getLong("gt.output");
        if (throughMultiblockPart) {
            long capacity = Math.max(1, output * 10);
            addFluidGauge(tooltip, "fuel", getFluid(data, "gt.tank.0"), capacity);
            addFluidGauge(tooltip, "exhaust", getFluid(data, "gt.tank.1"), capacity);
        }
        if (data.hasKey("gt.energy")) {
            addLine(tooltip, "fuel_rate", String.format(Locale.ROOT, "%.2f L/t", data.getDouble(GT6HudData.FUEL_RATE)));
            addLine(tooltip, "energy_output", output + " RU/t");
        }
    }

    private static void appendReactor(ITooltip tooltip, NBTTagCompound data, boolean throughMultiblockPart) {
        FluidStack coolant = getFluid(data, "gt.tank.0");
        if (throughMultiblockPart) {
            addFluidGauge(tooltip, "coolant", coolant, 64000);
            addFluidGauge(tooltip, "hot_fluid", getFluid(data, "gt.tank.1"), 64000);
        }
        Map<Integer, ItemStack> rods = HudItems.getInventory(data);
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
        boolean active = data.getBoolean(GT6HudData.RECIPE_ACTIVE);
        boolean completed = data.getBoolean(GT6HudData.RECIPE_COMPLETED);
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

            List<ItemStack> itemOutputs = HudItems.readList(data.getTagList(GT6HudData.RECIPE_ITEM_OUTPUTS, 10));
            addRecipeItems(tooltip, "recipe_item_outputs", itemOutputs);

            NBTTagList fluidOutputs = data.getTagList(GT6HudData.RECIPE_FLUID_OUTPUTS, 10);
            if (fluidOutputs.tagCount() > 0) tooltip.text(tr("recipe_fluid_outputs") + ":");
            for (int i = 0; i < fluidOutputs.tagCount(); i++) {
                FluidStack fluid = FluidStack.loadFluidStackFromNBT(fluidOutputs.getCompoundTagAt(i));
                addNamedFluid(tooltip, fluid);
            }
        }

        NBTTagList inventory = data.getTagList("gt.invlist", 10);
        if (inventory.tagCount() > 0) {
            VPanelComponent list = new VPanelComponent();
            for (int i = 0; i < inventory.tagCount(); i++) {
                ItemStack stack = HudItems.read(inventory.getCompoundTagAt(i));
                if (stack != null) list.child(ThemeHelper.INSTANCE.itemStackFullLine(stack));
            }
            if (list.childrenSize() > 0) {
                tooltip.text(tr("machine_items") + ":");
                tooltip.child(list);
            }
        }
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

    private static void addRecipeItems(ITooltip tooltip, String key, List<ItemStack> items) {
        if (items.isEmpty()) return;
        tooltip.text(tr(key) + ":");
        VPanelComponent list = new VPanelComponent();
        for (ItemStack stack : items) {
            HPanelComponent row = new HPanelComponent();
            row.child(ThemeHelper.INSTANCE.smallItem(stack));
            row.text(String.valueOf(stack.stackSize));
            row.text(StatCollector.translateToLocal("hud.msg.wdmla.item.count"));
            row.child(ThemeHelper.INSTANCE.info(DisplayUtil.stripSymbols(DisplayUtil.itemDisplayNameShort(stack))));
            list.child(row);
        }
        tooltip.child(list);
    }

    private static ItemStack getItem(NBTTagCompound data, String key) {
        return data.hasKey(key, 10) ? HudItems.read(data.getCompoundTag(key)) : null;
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
