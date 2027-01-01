package com.plainston.gtquality.integration.wdmla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;

import org.junit.jupiter.api.Test;
import org.spongepowered.asm.lib.ClassReader;
import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.lib.tree.AbstractInsnNode;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.lib.tree.FieldInsnNode;
import org.spongepowered.asm.lib.tree.MethodInsnNode;
import org.spongepowered.asm.lib.tree.MethodNode;

class EnergyAverageHookTest {

    @Test
    void bothHudProvidersEnableSamplingDuringCommonRegistration() throws Exception {
        String base = "com/plainston/gtquality/integration/";
        assertEnablesSampling(method(base + "waila/GT6WailaIntegration", "callbackRegister"));
        assertEnablesSampling(method(base + "wdmla/GTQualityWDMlaPlugin", "register"));
    }

    private static void assertEnablesSampling(MethodNode registration) {
        for (AbstractInsnNode instruction : registration.instructions.toArray()) {
            if (!(instruction instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) instruction;
            if ("com/plainston/gtquality/integration/wdmla/EnergyAverages".equals(call.owner)
                && "enable".equals(call.name)) return;
        }
        throw new AssertionError(registration.name + " does not enable sampling");
    }

    @Test
    void converterCoversBothPacketModesAndBothEmissionRoutes() throws Exception {
        MethodNode conversion = method("gregapi/tileentity/behavior/TE_Behavior_Energy_Converter", "doConversion");
        int side = 0, network = 0;
        for (AbstractInsnNode instruction : conversion.instructions.toArray()) {
            if (!(instruction instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) instruction;
            if (!"gregapi/tileentity/energy/ITileEntityEnergy$Util".equals(call.owner)) continue;
            if ("emitEnergyToSide".equals(call.name)) {
                assertEquals("(Lgregapi/code/TagData;BJJLnet/minecraft/tileentity/TileEntity;)J", call.desc);
                side++;
            }
            if ("emitEnergyToNetwork".equals(call.name)) {
                assertEquals("(Lgregapi/code/TagData;JJLgregapi/tileentity/ITileEntityEnergy;)J", call.desc);
                network++;
            }
        }
        assertEquals(2, side);
        assertEquals(2, network);
    }

    @Test
    void outputHookTargetsFinalReceiverCallRatherThanItsWrappers() throws Exception {
        ClassNode util = read("gregapi/tileentity/energy/ITileEntityEnergy$Util");
        int found = 0;
        for (MethodNode method : util.methods) {
            if (!"insertEnergyInto".equals(method.name)
                || !"(Lgregapi/code/TagData;BJJLjava/lang/Object;Lnet/minecraft/tileentity/TileEntity;)J"
                    .equals(method.desc))
                continue;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode
                    && "doEnergyInjection".equals(((MethodInsnNode) instruction).name)) found++;
            }
        }
        assertEquals(1, found);
    }

    @Test
    void currentHookObservesTheSameAmperesThatGt6UsesForCableLoad() throws Exception {
        MethodNode current = method(
            "gregapi/tileentity/connectors/MultiTileEntityWireElectric",
            "addToEnergyTransferred");
        assertEquals("(JJ)Z", current.desc);
        assertTrue(writes(current, "mTransferredAmperes") > 0);
        MethodNode transfer = method(
            "gregapi/tileentity/connectors/MultiTileEntityWireElectric",
            "transferElectricity");
        int calls = 0;
        for (AbstractInsnNode instruction : transfer.instructions.toArray()) {
            if (instruction instanceof MethodInsnNode
                && "addToEnergyTransferred".equals(((MethodInsnNode) instruction).name)) calls++;
        }
        assertEquals(1, calls);
    }

    @Test
    void bufferedGeneratorsStoreProducedEnergyInsideTheirTickMethods() throws Exception {
        assertTrue(
            writes(method("gregtech/tileentity/multiblocks/MultiTileEntityLargeHeatExchanger", "onTick2"), "mEnergy")
                >= 3);
        assertTrue(
            writes(method("gregtech/tileentity/multiblocks/MultiTileEntityLightningRod", "onTick2"), "mEnergy") >= 3);
        assertEquals(
            "()V",
            method("gregtech/tileentity/multiblocks/MultiTileEntityFusionReactor", "doOutputEnergy").desc);
    }

    private static int writes(MethodNode method, String name) {
        int count = 0;
        for (AbstractInsnNode instruction : method.instructions.toArray()) {
            if (instruction instanceof FieldInsnNode && instruction.getOpcode() == Opcodes.PUTFIELD
                && name.equals(((FieldInsnNode) instruction).name)) count++;
        }
        return count;
    }

    private static MethodNode method(String owner, String name) throws Exception {
        for (MethodNode method : read(owner).methods) {
            if (name.equals(method.name)) return method;
        }
        throw new AssertionError(owner + "." + name);
    }

    private static ClassNode read(String owner) throws Exception {
        try (InputStream input = EnergyAverageHookTest.class.getClassLoader()
            .getResourceAsStream(owner + ".class")) {
            assertNotNull(input);
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }
}
