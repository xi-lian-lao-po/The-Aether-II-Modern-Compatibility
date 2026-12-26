package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.entity.monster.Swet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

public class SwetLatchLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public SwetLatchLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T subject,
                       float swing, float amount, float partial, float age, float v, float v1) {
        if (this.getParentModel() instanceof PlayerModel) {
            List<Swet> swets = AetherIIAttachments.get(subject, AetherIIDataAttachments.SWET_LATCH).getLatchedSwets();
            if (swets == null) return;
            for (int i = 0; i < swets.size(); i++) {
                Swet swet = swets.get(i);
                poseStack.pushPose();
                float scale = (float) Math.cos(age / 4.0F) / 20.0F;
                poseStack.scale(0.3F, 0.3F, 0.3F);
                if (i == 0) {
                    poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
                    poseStack.mulPose(Axis.YP.rotationDegrees(30.0F));
                    poseStack.translate(-0.4F, 0.2F, 1.3F);
                } else if (i == 1) {
                    poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(30.0F));
                    poseStack.translate(-0.3F, 0.3F, 0.7F);
                } else if (i == 2) {
                    poseStack.mulPose(Axis.XN.rotationDegrees(-90.0F));
                    poseStack.mulPose(Axis.YP.rotationDegrees(-160.0F));
                    poseStack.translate(-0.2F, 0.3F, 1.0F);
                }
                poseStack.scale(1 + scale, 1 + scale, 1 + scale);
                Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(swet)
                        .render(swet, swet.getYRot(), partial, poseStack, buffers, packedLight);
                poseStack.popPose();
            }
        }
    }
}
