package com.aetherteam.aetherii.client.renderer.entity;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.entity.model.DartGeometry;
import com.aetherteam.aetherii.entity.projectile.AmberDart;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AmberDartRenderer extends ArrowRenderer<AmberDart> {
    private static final ResourceLocation AMBER_DART_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/projectile/amber_dart.png");
    private static final ResourceLocation AMBER_DART_OVERLAY_TEXTURE = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/projectile/amber_dart_overlay.png");

    public AmberDartRenderer(EntityRendererProvider.Context context) {
        super(context);

    }

    @Override
    public void render(AmberDart dart, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partial, dart.yRotO, dart.getYRot()) - 90));
        stack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partial, dart.xRotO, dart.getXRot())));
        float shake = dart.shakeTime - partial;
        if (shake > 0) stack.mulPose(Axis.ZP.rotationDegrees(-Mth.sin(shake * 3) * shake));
        DartGeometry.render(stack, buffers.getBuffer(RenderType.entityCutout(AMBER_DART_OVERLAY_TEXTURE)), light, dart.getColor());
        stack.popPose();
        super.render(dart, yaw, partial, stack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(AmberDart dart) {
        return AMBER_DART_TEXTURE;
    }
}
