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

class RecipeTimingHookTest {

    @Test
    void progressHookTargetsEnergyAdditionRatherThanResetOrCompletion() throws Exception {
        ClassNode machine = readMachine();
        int writes = 0;
        for (MethodNode method : machine.methods) {
            if (!"doActive".equals(method.name)) continue;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (!(instruction instanceof FieldInsnNode)) continue;
                FieldInsnNode field = (FieldInsnNode) instruction;
                if (field.getOpcode() != Opcodes.PUTFIELD || !"mProgress".equals(field.name)) continue;
                if (writes++ == 1) assertEquals(
                    Opcodes.LADD,
                    instruction.getPrevious()
                        .getOpcode());
            }
        }
        assertEquals(4, writes);
    }

    @Test
    void batchHookRunsAfterCurrentRecipeIsAssigned() throws Exception {
        boolean found = false;
        for (MethodNode method : readMachine().methods) {
            if (!"checkRecipe".equals(method.name)) continue;
            boolean assigned = false;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof FieldInsnNode) {
                    FieldInsnNode field = (FieldInsnNode) instruction;
                    if (field.getOpcode() == Opcodes.PUTFIELD && "mCurrentRecipe".equals(field.name)) assigned = true;
                }
                if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (!"gregapi/recipes/Recipe".equals(call.owner) || !"getOutputs".equals(call.name)) continue;
                    assertEquals("(Ljava/util/Random;I)[Lnet/minecraft/item/ItemStack;", call.desc);
                    assertTrue(assigned);
                    found = true;
                }
            }
        }
        assertTrue(found);
    }

    private static ClassNode readMachine() throws Exception {
        try (InputStream input = RecipeTimingHookTest.class.getClassLoader()
            .getResourceAsStream("gregapi/tileentity/machines/MultiTileEntityBasicMachine.class")) {
            assertNotNull(input);
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }
}
