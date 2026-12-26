package com.aetherteam.aetherii.client.renderer.entity.layers;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.renderer.entity.model.DetonationSentryModel;
import com.aetherteam.aetherii.client.renderer.entity.state.DetonationSentryRenderState;
import com.aetherteam.aetherii.entity.monster.dungeon.DetonationSentry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class DetonationSentryEmissivesLayer extends EyesLayer<DetonationSentry, DetonationSentryModel> {
    private static final RenderType EYE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/detonation_sentry/detonation_sentry_eye.png"));
    private static final RenderType EYE_RED = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/detonation_sentry/detonation_sentry_eye_red.png"));
    private static final RenderType RUNE = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/detonation_sentry/detonation_sentry_rune.png"));
    private static final RenderType RUNE_RED = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/detonation_sentry/detonation_sentry_rune_red.png"));
    private static final RenderType TIMER_0 = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/detonation_sentry/detonation_sentry_timer_0.png"));
    private static final RenderType TIMER_1 = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/detonation_sentry/detonation_sentry_timer_1.png"));
    private static final RenderType TIMER_2 = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/detonation_sentry/detonation_sentry_timer_2.png"));
    private static final RenderType TIMER_3 = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/entity/mobs/detonation_sentry/detonation_sentry_timer_3.png"));

    public DetonationSentryEmissivesLayer(RenderLayerParent<DetonationSentry, DetonationSentryModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, DetonationSentry subject,
                       float swing, float amount, float partial, float age, float netHeadYaw, float headPitch) {
        DetonationSentryRenderState renderState = getParentModel().frame();
        RenderType eye;
        RenderType rune = RUNE;
        RenderType timer;

        float sentryTimer = renderState.timer;
        float flickerInterval = Mth.sin(Mth.square(sentryTimer) / 50.0F);
        if (flickerInterval >= 0) {
            eye = EYE;
        } else {
            eye = EYE_RED;
        }
        float timerIncreaseInterval = DetonationSentry.MAX_TIMER / 4.0F;
        if (sentryTimer < timerIncreaseInterval) {
            timer = TIMER_0;
        } else if (sentryTimer < timerIncreaseInterval * 2) {
            timer = TIMER_1;
        } else if (sentryTimer <  timerIncreaseInterval * 3) {
            timer = TIMER_2;
        } else {
            timer = TIMER_3;
            rune = RUNE_RED;
        }

        this.getParentModel().root().render(poseStack, buffers.getBuffer(eye), light, OverlayTexture.NO_OVERLAY, ARGB.redFloat(-1), ARGB.greenFloat(-1), ARGB.blueFloat(-1), ARGB.alphaFloat(-1));
        this.getParentModel().root().render(poseStack, buffers.getBuffer(rune), light, OverlayTexture.NO_OVERLAY, ARGB.redFloat(-1), ARGB.greenFloat(-1), ARGB.blueFloat(-1), ARGB.alphaFloat(-1));
        this.getParentModel().root().render(poseStack, buffers.getBuffer(timer), light, OverlayTexture.NO_OVERLAY, ARGB.redFloat(-1), ARGB.greenFloat(-1), ARGB.blueFloat(-1), ARGB.alphaFloat(-1));
    }

    @Override
    public RenderType renderType() {
        return EYE;
    }
}
