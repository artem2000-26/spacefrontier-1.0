package com.spacefrontier.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.spacefrontier.ModBlocks;
import com.spacefrontier.SpaceDebrisEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/** Draws the falling object as a big spinning block: meteorite, ISS hull or rocket plating. */
public class DebrisRenderer extends EntityRenderer<SpaceDebrisEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public DebrisRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(SpaceDebrisEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        int variant = entity.getVariant();
        BlockState state;
        float scale;
        if (variant == SpaceDebrisEntity.METEORITE) {
            state = ModBlocks.METEORITE.get().defaultBlockState();
            scale = 2.2F;
        } else if (variant == SpaceDebrisEntity.ROCKET) {
            state = ModBlocks.ROCKET_PLATING.get().defaultBlockState();
            scale = 1.6F;
        } else {
            state = ModBlocks.SCORCHED_HULL.get().defaultBlockState();
            scale = 1.6F;
        }

        poseStack.pushPose();
        float spin = (entity.tickCount + partialTick) * 14.0F;
        poseStack.translate(0.0, 0.6, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.mulPose(Axis.XP.rotationDegrees(spin * 0.7F));
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5, -0.5, -0.5);
        this.blockRenderer.renderSingleBlock(state, poseStack, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SpaceDebrisEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
