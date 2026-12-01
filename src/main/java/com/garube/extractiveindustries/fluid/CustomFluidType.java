package com.garube.extractiveindustries.fluid;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import org.joml.Vector3f;

/**
 * Common fluid type definition carrying client rendering metadata (textures, tint, fog)
 * and gas classification without referencing any client-only classes on the server.
 */
public class CustomFluidType extends FluidType {
    private final ResourceLocation stillTexture;
    private final ResourceLocation flowingTexture;
    private final ResourceLocation overlayTexture;
    private final int tintColor;
    private final Vector3f fogColor;
    private final boolean gas;

    public CustomFluidType(
            Properties properties,
            ResourceLocation stillTexture,
            ResourceLocation flowingTexture,
            ResourceLocation overlayTexture,
            int tintColor,
            Vector3f fogColor,
            boolean gas
    ) {
        super(properties);
        this.stillTexture = stillTexture;
        this.flowingTexture = flowingTexture;
        this.overlayTexture = overlayTexture;
        this.tintColor = tintColor;
        this.fogColor = fogColor;
        this.gas = gas;
    }

    public ResourceLocation getStillTexture() {
        return stillTexture;
    }

    public ResourceLocation getFlowingTexture() {
        return flowingTexture;
    }

    public ResourceLocation getOverlayTexture() {
        return overlayTexture;
    }

    public int getTintColor() {
        return tintColor;
    }

    public Vector3f getFogColor() {
        return fogColor;
    }

    public boolean isGas() {
        return gas;
    }

    @Override
    public boolean move(FluidState state, LivingEntity entity, Vec3 movementVector, double gravity) {
        if (gas) {
            return false;
        }

        // Match vanilla lava travel physics instead of defaulting to NeoForge's water travel branch.
        double beforeY = entity.getY();
        boolean isFalling = entity.getDeltaMovement().y <= 0.0D;
        entity.moveRelative(0.02F, movementVector);
        entity.move(MoverType.SELF, entity.getDeltaMovement());
        if (entity.getFluidTypeHeight(this) <= entity.getFluidJumpThreshold()) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.5D, 0.8F, 0.5D));
            entity.setDeltaMovement(entity.getFluidFallingAdjustedMovement(gravity, isFalling, entity.getDeltaMovement()));
        } else {
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5D));
        }
        if (gravity != 0.0D) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0.0D, -gravity / 4.0D, 0.0D));
        }
        Vec3 delta = entity.getDeltaMovement();
        if (entity.horizontalCollision && entity.isFree(delta.x, delta.y + 0.6F - entity.getY() + beforeY, delta.z)) {
            entity.setDeltaMovement(delta.x, 0.3F, delta.z);
        }
        return true;
    }
}
