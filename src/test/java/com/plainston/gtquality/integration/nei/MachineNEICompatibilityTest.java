package com.plainston.gtquality.integration.nei;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;

import org.junit.jupiter.api.Test;
import org.spongepowered.asm.lib.ClassReader;
import org.spongepowered.asm.lib.tree.AbstractInsnNode;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.lib.tree.MethodInsnNode;
import org.spongepowered.asm.lib.tree.MethodNode;

class MachineNEICompatibilityTest {

    @Test
    void cardDrawableCallsExistInRuntimeNei() throws Exception {
        ClassNode handler = readClass("com/plainston/gtquality/integration/nei/MachineNEIHandler");
        int checked = 0;
        for (MethodNode method : handler.methods) {
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (!(instruction instanceof MethodInsnNode call)) continue;
                if (!call.owner.startsWith("codechicken/nei/drawable/")) continue;
                ClassNode runtimeClass = readClass(call.owner);
                assertTrue(
                    runtimeClass.methods.stream()
                        .anyMatch(candidate -> candidate.name.equals(call.name) && candidate.desc.equals(call.desc)),
                    "Runtime NEI is missing " + call.owner + "." + call.name + call.desc);
                checked++;
            }
        }
        assertTrue(checked > 0, "check native NEI background calls without requiring an OpenGL context");
    }

    private ClassNode readClass(String name) throws Exception {
        try (InputStream input = getClass().getClassLoader()
            .getResourceAsStream(name + ".class")) {
            assertNotNull(input, name);
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }
}
