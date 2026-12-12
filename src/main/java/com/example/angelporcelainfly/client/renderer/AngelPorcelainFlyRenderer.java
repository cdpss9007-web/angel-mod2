package com.example.angelporcelainfly.client.renderer;

import com.example.angelporcelainfly.AngelPorcelainFlyMod;
import com.example.angelporcelainfly.client.model.AngelPorcelainFlyModel;
import com.example.angelporcelainfly.entity.PorcelainAngelFlyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class AngelPorcelainFlyRenderer extends MobRenderer<PorcelainAngelFlyEntity, AngelPorcelainFlyModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AngelPorcelainFlyMod.MOD_ID, "textures/entity/porcelain_angel_fly.png");

    private static final ResourceLocation BACK_GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AngelPorcelainFlyMod.MOD_ID, "textures/entity/angel_back_glow.png");

    public AngelPorcelainFlyRenderer(EntityRendererProvider.Context context) {
        super(context, new AngelPorcelainFlyModel(context.bakeLayer(AngelPorcelainFlyModel.LAYER_LOCATION)), 0.45F);
        this.addLayer(new PlatinumBackGlowLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(PorcelainAngelFlyEntity entity) {
        return TEXTURE;
    }

    /**
     * 背後白金光暈渲染層：與漂浮粒子色調一致的柔和背光光輪
     */
    private static class PlatinumBackGlowLayer extends RenderLayer<PorcelainAngelFlyEntity, AngelPorcelainFlyModel> {

        public PlatinumBackGlowLayer(RenderLayerParent<PorcelainAngelFlyEntity, AngelPorcelainFlyModel> parent) {
            super(parent);
        }

        @Override
        public void render(
                PoseStack poseStack,
                MultiBufferSource bufferSource,
                int packedLight,
                PorcelainAngelFlyEntity entity,
                float limbSwing,
                float limbSwingAmount,
                float partialTick,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        ) {
            if (entity.isInvisible()) {
                return;
            }

            float forwardTilt = entity.getInterpolatedForwardTilt(partialTick);
            float pulse = 0.88F + Mth.sin(ageInTicks * 0.14F) * 0.12F;
            float size = 0.78F * pulse;

            poseStack.pushPose();
            // 定位至背部雙翼中央後方
            poseStack.translate(0.0D, 0.62D, 0.24D);
            poseStack.mulPose(Axis.XP.rotation(forwardTilt));
            poseStack.mulPose(Axis.ZP.rotation(ageInTicks * 0.02F));

            VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(BACK_GLOW_TEXTURE));
            Matrix4f pose = poseStack.last().pose();

            int r = 252;
            int g = 236;
            int b = 188;
            int a = (int) (155 * pulse);

            consumer.addVertex(pose, -size, -size, 0.0F)
                    .setColor(r, g, b, a)
                    .setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(0xF000F0)
                    .setNormal(0.0F, 0.0F, 1.0F);

            consumer.addVertex(pose, -size, size, 0.0F)
                    .setColor(r, g, b, a)
                    .setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(0xF000F0)
                    .setNormal(0.0F, 0.0F, 1.0F);

            consumer.addVertex(pose, size, size, 0.0F)
                    .setColor(r, g, b, a)
                    .setUv(1.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(0xF000F0)
                    .setNormal(0.0F, 0.0F, 1.0F);

            consumer.addVertex(pose, size, -size, 0.0F)
                    .setColor(r, g, b, a)
                    .setUv(1.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(0xF000F0)
                    .setNormal(0.0F, 0.0F, 1.0F);

            poseStack.popPose();
        }
    }
}
