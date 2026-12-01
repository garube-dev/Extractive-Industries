package com.garube.extractiveindustries.client.renderer;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.QuarryBlockEntity;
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
import net.minecraft.world.phys.AABB;

/**
 * Renders the BuildCraft-style gantry rails and vertical drill shaft over the quarry's active target.
 */
public class QuarryRenderer implements BlockEntityRenderer<QuarryBlockEntity> {
    private static final ResourceLocation FRAME_TEXTURE = ExtractiveIndustries.id("block/quarry_frame");
    private static final int GANTRY_COLOR = 0xFFFF9820;
    private static final int DRILL_COLOR = 0xFFD0D6DE;

    public QuarryRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            QuarryBlockEntity quarry,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (!quarry.isFrameComplete() || quarry.isFinished()) {
            return;
        }
        BlockPos target = quarry.getTargetPos();
        if (target == null) {
            return;
        }

        BlockPos origin = quarry.getBlockPos();
        int[] bounds = quarry.getInteriorBoundsXZ();
        float minX = bounds[0] - origin.getX();
        float maxX = bounds[1] - origin.getX() + 1.0F;
        float minZ = bounds[2] - origin.getZ();
        float maxZ = bounds[3] - origin.getZ() + 1.0F;

        float railY = QuarryBlockEntity.FRAME_HEIGHT + 0.5F;
        float targetX = target.getX() - origin.getX() + 0.5F;
        float targetZ = target.getZ() - origin.getZ() + 0.5F;
        float targetY = target.getY() - origin.getY() + 0.5F;

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(FRAME_TEXTURE);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entitySolid(InventoryMenu.BLOCK_ATLAS));
        int light = LightTexture.FULL_BRIGHT;

        // Horizontal gantry rails spanning the frame at y = origin + 4.5
        drawBox(poseStack, consumer, sprite, minX, railY - 0.12F, targetZ - 0.12F, maxX, railY + 0.12F, targetZ + 0.12F, GANTRY_COLOR, light);
        drawBox(poseStack, consumer, sprite, targetX - 0.12F, railY - 0.12F, minZ, targetX + 0.12F, railY + 0.12F, maxZ, GANTRY_COLOR, light);
        // Vertical drill shaft descending to the active target block
        drawBox(poseStack, consumer, sprite, targetX - 0.1F, targetY, targetZ - 0.1F, targetX + 0.1F, railY, targetZ + 0.1F, DRILL_COLOR, light);
    }

    @Override
    public AABB getRenderBoundingBox(QuarryBlockEntity quarry) {
        BlockPos pos = quarry.getBlockPos();
        int[] bounds = quarry.getInteriorBoundsXZ();
        int minY = quarry.getLevel() != null ? quarry.getLevel().getMinBuildHeight() : pos.getY() - 64;
        return new AABB(bounds[0] - 1, minY, bounds[2] - 1, bounds[1] + 2, pos.getY() + QuarryBlockEntity.FRAME_HEIGHT + 2, bounds[3] + 2);
    }

    public static void drawBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            int color,
            int light
    ) {
        PoseStack.Pose pose = poseStack.last();
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        int overlay = OverlayTexture.NO_OVERLAY;

        // North (-Z)
        quad(pose, consumer, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, u0, v0, u1, v1, color, overlay, light, 0, 0, -1);
        // South (+Z)
        quad(pose, consumer, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, u0, v0, u1, v1, color, overlay, light, 0, 0, 1);
        // West (-X)
        quad(pose, consumer, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, u0, v0, u1, v1, color, overlay, light, -1, 0, 0);
        // East (+X)
        quad(pose, consumer, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, u0, v0, u1, v1, color, overlay, light, 1, 0, 0);
        // Down (-Y)
        quad(pose, consumer, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, u0, v0, u1, v1, color, overlay, light, 0, -1, 0);
        // Up (+Y)
        quad(pose, consumer, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, u0, v0, u1, v1, color, overlay, light, 0, 1, 0);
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
