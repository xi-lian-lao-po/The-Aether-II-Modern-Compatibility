package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.client.renderer.entity.model.DartGeometry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

public class ProjectilesStuckLayer<M extends PlayerModel<AbstractClientPlayer>> extends RenderLayer<AbstractClientPlayer, M> {

    public ProjectilesStuckLayer(LivingEntityRenderer<AbstractClientPlayer, M> renderer, EntityRendererProvider.Context context) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int i, AbstractClientPlayer subject,
                       float swing, float amount, float partial, float age, float v, float v1) {

        List<EntityType<?>> list = AetherIIAttachments.get(subject, AetherIIDataAttachments.PLAYER).getStuckProjectiles();
        if (list != null && !list.isEmpty()) {
            RandomSource random = RandomSource.create(subject.getId());
            for (EntityType<?> type : list) {
                ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(key.getNamespace(), "textures/entity/projectile/" + key.getPath() + ".png");
                ResourceLocation emissive = null;
                if (type.builtInRegistryHolder().is(AetherIITags.EntityTypes.STICKABLE_PROJECTILES_EMISSIVE)) {
                    emissive = ResourceLocation.fromNamespaceAndPath(key.getNamespace(), "textures/entity/projectile/" + key.getPath() + "_emissive.png");
                }

                poseStack.pushPose();
                ModelPart part = this.getParentModel().getRandomModelPart(random);
                ModelPart.Cube cube = part.getRandomCube(random);
                part.translateAndRotate(poseStack);
                float f = random.nextFloat();
                float f1 = random.nextFloat();
                float f2 = random.nextFloat();

                int k = random.nextInt(3);
                switch (k) {
                    case 0 -> f = snapToFace(f);
                    case 1 -> f1 = snapToFace(f1);
                    default -> f2 = snapToFace(f2);
                }

                poseStack.translate(Mth.lerp(f, cube.minX, cube.maxX) / 16.0F, Mth.lerp(f1, cube.minY, cube.maxY) / 16.0F, Mth.lerp(f2, cube.minZ, cube.maxZ) / 16.0F);
                this.renderStuckItem(poseStack, buffers, i, -(f * 2.0F - 1.0F), -(f1 * 2.0F - 1.0F), -(f2 * 2.0F - 1.0F), texture, emissive);
                poseStack.popPose();
            }

        }
    }

    private void renderStuckItem(PoseStack poseStack, MultiBufferSource buffers, int packedLight, float x, float y, float z, ResourceLocation texture, ResourceLocation emissive) {
        float f = Mth.sqrt(x * x + z * z);
        float f1 = (float) (Math.atan2(x, z) * 180.0F / Math.PI);
        float f2 = (float) (Math.atan2(y, f) * 180.0F / Math.PI);
        poseStack.mulPose(Axis.YP.rotationDegrees(f1 - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(f2));
        DartGeometry.render(poseStack, buffers.getBuffer(RenderType.entityCutout(texture)), packedLight, -1);
        if (emissive != null) {
            DartGeometry.render(poseStack, buffers.getBuffer(RenderType.eyes(emissive)), packedLight, -1);
        }
    }

    private static float snapToFace(float value) {
        return value > 0.5F ? 1.0F : 0.5F;
    }
}
