package com.garube.extractiveindustries.client.renderer;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.TunnelBorerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;

/**
 * Renders the horizontal gantry rails inside the tunnel collar and the telescoping horizontal
 * bore shaft extending to the Tunnel Borer's active target block.
 */
public class TunnelBorerRenderer implements BlockEntityRenderer<TunnelBorerBlockEntity> {
    private static final ResourceLocation FRAME_TEXTURE = ExtractiveIndustries.id("block/quarry_frame");
    private static final int GANTRY_COLOR = 0xFFFF9820;
    private static final int DRILL_COLOR = 0xFFD0D6DE;

    public TunnelBorerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            TunnelBorerBlockEntity borer,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (!borer.isFrameComplete() || borer.isFinished()) {
            return;
        }
        BlockPos target = borer.getTargetPos();
        if (target == null) {
            return;
        }

        BlockPos origin = borer.getBlockPos();
        Direction bore = borer.getBoreDirection();
        int[] bounds = borer.getTunnelCrossSectionBounds();
        float minX = bounds[0] - origin.getX();
        float maxX = bounds[1] - origin.getX() + 1.0F;
        float minY = bounds[2] - origin.getY();
        float maxY = bounds[3] - origin.getY() + 1.0F;
        float minZ = bounds[4] - origin.getZ();
        float maxZ = bounds[5] - origin.getZ() + 1.0F;

        float targetX = target.getX() - origin.getX() + 0.5F;
        float targetY = target.getY() - origin.getY() + 0.5F;
        float targetZ = target.getZ() - origin.getZ() + 0.5F;
        float gantryDist = TunnelBorerBlockEntity.FRAME_LENGTH * 0.5F + 0.5F;

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(FRAME_TEXTURE);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entitySolid(InventoryMenu.BLOCK_ATLAS));
        int light = LightTexture.FULL_BRIGHT;

        if (bore.getAxis() == Direction.Axis.Z) {
            float gantryZ = 0.5F + bore.getStepZ() * gantryDist;
            QuarryRenderer.drawBox(poseStack, consumer, sprite, minX, targetY - 0.12F, gantryZ - 0.12F, maxX, targetY + 0.12F, gantryZ + 0.12F, GANTRY_COLOR, light);
            QuarryRenderer.drawBox(poseStack, consumer, sprite, targetX - 0.12F, minY, gantryZ - 0.12F, targetX + 0.12F, maxY, gantryZ + 0.12F, GANTRY_COLOR, light);
            float z0 = Math.min(gantryZ, targetZ);
            float z1 = Math.max(gantryZ, targetZ);
            QuarryRenderer.drawBox(poseStack, consumer, sprite, targetX - 0.1F, targetY - 0.1F, z0, targetX + 0.1F, targetY + 0.1F, z1, DRILL_COLOR, light);
        } else {
            float gantryX = 0.5F + bore.getStepX() * gantryDist;
            QuarryRenderer.drawBox(poseStack, consumer, sprite, gantryX - 0.12F, targetY - 0.12F, minZ, gantryX + 0.12F, targetY + 0.12F, maxZ, GANTRY_COLOR, light);
            QuarryRenderer.drawBox(poseStack, consumer, sprite, gantryX - 0.12F, minY, targetZ - 0.12F, gantryX + 0.12F, maxY, targetZ + 0.12F, GANTRY_COLOR, light);
            float x0 = Math.min(gantryX, targetX);
            float x1 = Math.max(gantryX, targetX);
            QuarryRenderer.drawBox(poseStack, consumer, sprite, x0, targetY - 0.1F, targetZ - 0.1F, x1, targetY + 0.1F, targetZ + 0.1F, DRILL_COLOR, light);
        }
    }

    @Override
    public AABB getRenderBoundingBox(TunnelBorerBlockEntity borer) {
        int[] bounds = borer.getTunnelCrossSectionBounds();
        return new AABB(bounds[0] - 1, bounds[2] - 1, bounds[4] - 1, bounds[1] + 2, bounds[3] + 2, bounds[5] + 2);
    }
}
