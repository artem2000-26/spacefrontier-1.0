package com.spacefrontier.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.spacefrontier.ModDimensions;
import com.spacefrontier.SpaceFrontier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Draws the Earth in the sky of the Moon, and the (smaller) Sun in the sky of Mars. */
@EventBusSubscriber(modid = SpaceFrontier.MODID, value = Dist.CLIENT)
public class SkyRenderer {
    private static final ResourceLocation EARTH = SpaceFrontier.id("textures/environment/earth.png");
    private static final ResourceLocation SUN = SpaceFrontier.id("textures/environment/sun.png");

    @SubscribeEvent
    static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        ResourceLocation texture;
        float half;
        float azimuth;
        float elevation;
        if (ModDimensions.MOON.equals(minecraft.level.dimension())) {
            texture = EARTH;
            half = 17.0F;
            azimuth = 40.0F;
            elevation = 38.0F;
        } else if (ModDimensions.MARS.equals(minecraft.level.dimension())) {
            texture = SUN;
            half = 13.0F;
            azimuth = 220.0F;
            elevation = 42.0F;
        } else {
            return;
        }

        Matrix4f matrix = new Matrix4f(event.getModelViewMatrix());
        matrix.rotateY((float) Math.toRadians(azimuth));
        matrix.rotateX((float) Math.toRadians(90.0F - elevation));

        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(matrix, -half, 100.0F, -half).setUv(0.0F, 0.0F);
        buffer.addVertex(matrix, half, 100.0F, -half).setUv(1.0F, 0.0F);
        buffer.addVertex(matrix, half, 100.0F, half).setUv(1.0F, 1.0F);
        buffer.addVertex(matrix, -half, 100.0F, half).setUv(0.0F, 1.0F);
        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }
}
