package com.garube.extractiveindustries.client.renderer;

import com.garube.extractiveindustries.block.BorosilicateTankBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Renders stored fluid inside each {@link BorosilicateTankBlockEntity} cell, omitting shared
 * internal faces between blocks belonging to the same multiblock cluster.
 */
public class BorosilicateTankRenderer implements BlockEntityRenderer<BorosilicateTankBlockEntity> {
    private static final float EDGE_EPSILON = 0.002F;

    public BorosilicateTankRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            BorosilicateTankBlockEntity tank,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        Level level = tank.getLevel();
        if (level == null) {
            return;
        }
        BorosilicateTankBlockEntity master = tank.resolveMaster();
        if (master == null) {
            return;
        }
        FluidStack fluidStack = master.getMasterFluid();
        if (fluidStack.isEmpty()) {
            return;
        }

        BlockPos pos = tank.getBlockPos();
        float fillFraction = master.getLayerFillFraction(pos.getY());
        if (fillFraction <= 0.001F) {
            return;
        }

        Fluid fluid = fluidStack.getFluid();
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid);
        ResourceLocation stillTexture = ext.getStillTexture(fluidStack);
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(stillTexture);

        int tint;
        if (fluid.isSame(Fluids.WATER)) {
            tint = ext.getTintColor(fluid.defaultFluidState(), level, pos);
        } else {
            tint = ext.getTintColor(fluidStack);
        }
        if ((tint >>> 24) == 0) {
            tint |= 0xFF000000;
        }

        int blockLight = Math.max(
                LightTexture.block(packedLight),
                Math.clamp(fluid.getFluidType().getLightLevel(fluidStack), 0, 15)
        );
        int skyLight = LightTexture.sky(packedLight);
        int effectiveLight = LightTexture.pack(blockLight, skyLight);

        BlockPos masterPos = master.getBlockPos();
        boolean cullNorth = isSameCluster(level, pos.north(), masterPos);
        boolean cullSouth = isSameCluster(level, pos.south(), masterPos);
        boolean cullWest = isSameCluster(level, pos.west(), masterPos);
        boolean cullEast = isSameCluster(level, pos.east(), masterPos);
        boolean cullDown = isSameCluster(level, pos.below(), masterPos)
                && master.getLayerFillFraction(pos.getY() - 1) >= 0.999F;
        boolean cullUp = fillFraction >= 0.999F
                && isSameCluster(level, pos.above(), masterPos)
                && master.getLayerFillFraction(pos.getY() + 1) > 0.001F;

        float x0 = cullWest ? 0.0F : EDGE_EPSILON;
        float x1 = cullEast ? 1.0F : 1.0F - EDGE_EPSILON;
        float z0 = cullNorth ? 0.0F : EDGE_EPSILON;
        float z1 = cullSouth ? 1.0F : 1.0F - EDGE_EPSILON;
        float y0 = cullDown ? 0.0F : EDGE_EPSILON;
        float y1 = Math.max(y0 + 0.002F, cullUp ? 1.0F : Math.min(1.0F - EDGE_EPSILON, fillFraction));

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
        PoseStack.Pose pose = poseStack.last();

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        float vTop = v0 + (v1 - v0) * Math.clamp(fillFraction, 0.01F, 1.0F);
        int overlay = OverlayTexture.NO_OVERLAY;

        if (!cullUp) {
            quad(pose, consumer, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0,
                    u0, v0, u1, v1, tint, overlay, effectiveLight, 0, 1, 0);
        }
        if (!cullDown) {
            quad(pose, consumer, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1,
                    u0, v0, u1, v1, tint, overlay, effectiveLight, 0, -1, 0);
        }
        if (!cullNorth) {
            quad(pose, consumer, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0,
                    u0, v0, u1, vTop, tint, overlay, effectiveLight, 0, 0, -1);
        }
        if (!cullSouth) {
            quad(pose, consumer, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1,
                    u0, v0, u1, vTop, tint, overlay, effectiveLight, 0, 0, 1);
        }
        if (!cullWest) {
            quad(pose, consumer, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0,
                    u0, v0, u1, vTop, tint, overlay, effectiveLight, -1, 0, 0);
        }
        if (!cullEast) {
            quad(pose, consumer, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1,
                    u0, v0, u1, vTop, tint, overlay, effectiveLight, 1, 0, 0);
        }
    }

    private static boolean isSameCluster(Level level, BlockPos pos, BlockPos masterPos) {
        return level.getBlockEntity(pos) instanceof BorosilicateTankBlockEntity other
                && masterPos.equals(other.getMasterPos());
    }

    private static void quad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float u0, float v0, float u1, float v1,
            int color,
            int overlay,
            int light,
            float nx, float ny, float nz
    ) {
        consumer.addVertex(pose, x0, y0, z0).setColor(color).setUv(u0, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x1, y1, z1).setColor(color).setUv(u1, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x2, y2, z2).setColor(color).setUv(u1, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x3, y3, z3).setColor(color).setUv(u0, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
