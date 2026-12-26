package com.aetherteam.aetherii.mixin;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.util.Mth;

public final class ClientMixinHooks {
    public static SoundInstance LAST_MUSIC;

    public static void positionMoaRider(ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        rightArm.xRot += -10.0F * Mth.DEG_TO_RAD;
        rightArm.zRot += -30.0F * Mth.DEG_TO_RAD;
        leftArm.xRot += -10.0F * Mth.DEG_TO_RAD;
        leftArm.zRot += 30.0F * Mth.DEG_TO_RAD;

        rightLeg.x -= 1;
        rightLeg.y -= 1;
        rightLeg.xRot += 40.0F * Mth.DEG_TO_RAD;
        rightLeg.yRot += 10.0F * Mth.DEG_TO_RAD;
        leftLeg.x += 1;
        leftLeg.y -= 1;
        leftLeg.xRot += 40.0F * Mth.DEG_TO_RAD;
        leftLeg.yRot -= 10.0F * Mth.DEG_TO_RAD;
    }
}
