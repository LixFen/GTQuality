package com.plainston.gtquality.mixin.machines;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.plainston.gtquality.integration.wdmla.EnergyAverages;
import com.plainston.gtquality.integration.wdmla.RecipeTiming;

import gregapi.tileentity.machines.MultiTileEntityBasicMachine;

@Mixin(value = MultiTileEntityBasicMachine.class, remap = false)
public abstract class RecipeTimingMixin implements RecipeTiming.Access {

    @Unique
    private final RecipeTiming gtquality$recipeTiming = new RecipeTiming();

    @Override
    public RecipeTiming gtquality$getRecipeTiming() {
        return gtquality$recipeTiming;
    }

    @ModifyArg(
        method = "checkRecipe",
        at = @At(
            value = "INVOKE",
            target = "Lgregapi/recipes/Recipe;getOutputs(Ljava/util/Random;I)[Lnet/minecraft/item/ItemStack;"),
        index = 1,
        require = 1,
        remap = false)
    private int gtquality$captureBatch(int count) {
        MultiTileEntityBasicMachine machine = (MultiTileEntityBasicMachine) (Object) this;
        gtquality$recipeTiming.start(count, machine.mCurrentRecipe.mDuration);
        return count;
    }

    @Inject(
        method = "doActive",
        at = @At(
            value = "FIELD",
            target = "Lgregapi/tileentity/machines/MultiTileEntityBasicMachine;mProgress:J",
            opcode = Opcodes.PUTFIELD,
            ordinal = 1),
        require = 1,
        remap = false)
    private void gtquality$captureProgress(long timer, long energy, CallbackInfoReturnable<Boolean> cir) {
        if (!EnergyAverages.isEnabled()) return;
        MultiTileEntityBasicMachine machine = (MultiTileEntityBasicMachine) (Object) this;
        gtquality$recipeTiming.advance(
            machine.mMaxProgress,
            energy,
            machine.getWorldObj()
                .getTotalWorldTime());
    }

    @Inject(method = "doWork", at = @At("HEAD"), require = 1, remap = false)
    private void gtquality$captureInput(long timer, CallbackInfo ci) {
        if (!EnergyAverages.isEnabled()) return;
        MultiTileEntityBasicMachine machine = (MultiTileEntityBasicMachine) (Object) this;
        gtquality$recipeTiming.recordInput(
            Math.max(0, Math.min(machine.mInputMax, machine.mEnergy)),
            machine.getWorldObj()
                .getTotalWorldTime());
    }

    @Inject(method = "readFromNBT2", at = @At("TAIL"), remap = false)
    private void gtquality$readTiming(NBTTagCompound tag, CallbackInfo ci) {
        gtquality$recipeTiming
            .start(tag.getInteger("gtquality.recipe.batch"), tag.getLong("gtquality.recipe.duration"));
    }

    @Inject(method = "writeToNBT2", at = @At("TAIL"), remap = false)
    private void gtquality$writeTiming(NBTTagCompound tag, CallbackInfo ci) {
        tag.setInteger("gtquality.recipe.batch", gtquality$recipeTiming.getBatchSize());
        tag.setLong("gtquality.recipe.duration", gtquality$recipeTiming.getDuration());
    }
}
