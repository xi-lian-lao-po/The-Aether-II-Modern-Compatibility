package com.aetherteam.aetherii.client.renderer.entity.model;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.entity.animation.GlitterwingAnimations;
import com.aetherteam.aetherii.client.renderer.entity.state.GlitterwingRenderState;
import com.aetherteam.aetherii.entity.passive.Glitterwing;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import com.aetherteam.aetherii.client.renderer.entity.model.FrameModel.AnimationHolder;

public class GlitterwingModel extends FrameModel<Glitterwing, GlitterwingRenderState> {
    private static final AnimationHolder FLY = getAnimation(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "glitterwing/fly"));

    private final ModelPart glitterwing;
    private final ModelPart rightWing;
    private final ModelPart leftWing;

    public GlitterwingModel(ModelPart root) {
        super(root);
        this.glitterwing = root.getChild("glitterwing");
        this.rightWing = this.glitterwing.getChild("right_wing");
        this.leftWing = this.glitterwing.getChild("left_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition glitterwing = partdefinition.addOrReplaceChild("glitterwing", CubeListBuilder.create().texOffs(-26, 26).addBox(-4.0F, -2.0F, -17.0F, 8.0F, 0.0F, 26.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 26.0F, 4.0F));
        glitterwing.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(-26, 0).addBox(-13.0F, 0.0F, -17.0F, 13.0F, 0.0F, 26.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));
        glitterwing.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -17.0F, 13.0F, 0.0F, 26.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(GlitterwingRenderState renderState) {
        super.setupAnim(renderState);
        this.rightWing.x -= renderState.wingXOffset;
        this.leftWing.x += renderState.wingXOffset;
        this.rightWing.zRot += renderState.wingZRotation;
        this.leftWing.zRot -= renderState.wingZRotation;
        // 悬停时使用资源中的慢振翅，水平飞行保留原有的快速振翅。
        if (!renderState.rest && FLY.isBound() && renderState.entity.getDeltaMovement().horizontalDistanceSqr() < 1.0E-5) {
            this.animateWalk(FLY.get(), renderState.ageInTicks, 1.0F, 1.0F, 1.0F);
        } else {
            this.animateWalk(GlitterwingAnimations.FLYING, renderState.ageInTicks, renderState.rest ? 0.0F : 1.0F, 1.0F, 1.0F);
        }
        this.animate(renderState.landAnimationState, GlitterwingAnimations.LAND, renderState.ageInTicks);
        this.animate(renderState.takeOffAnimationState, GlitterwingAnimations.TAKEOFF, renderState.ageInTicks);
    }
}
