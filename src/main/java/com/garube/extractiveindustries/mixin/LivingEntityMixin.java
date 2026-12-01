package com.garube.extractiveindustries.mixin;

import com.garube.extractiveindustries.fluid.CustomFluidType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow
    private int noJumpDelay;

    @Redirect(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;jumpInFluid(Lnet/neoforged/neoforge/fluids/FluidType;)V",
                    ordinal = 0
            )
    )
    private void extractiveindustries$preventGasSwimJump(LivingEntity self, FluidType fluidType) {
        if (fluidType instanceof CustomFluidType custom && custom.isGas()) {
            if (self.onGround() && this.noJumpDelay == 0) {
                self.jumpFromGround();
                this.noJumpDelay = 10;
            }
            return;
        }
        self.jumpInFluid(fluidType);
    }

    @Redirect(
            method = "travel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;isInFluidType(Lnet/minecraft/world/level/material/FluidState;)Z",
                    ordinal = 0
            )
    )
    private boolean extractiveindustries$ignoreGasInTravel(LivingEntity self, FluidState fluidState) {
        if (fluidState.getFluidType() instanceof CustomFluidType custom && custom.isGas()) {
            return false;
        }
        return self.isInFluidType(fluidState);
    }
}
