package com.aetherteam.aetherii.mixin;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public final class ClientMixinHooks {
    // 在首次使用可选渲染器时解析句柄，区块编译过程中复用同一调用签名。
    private static volatile MethodHandle renderModel;

    public static void renderSodiumModel(Object renderer, BakedModel model,
            BlockState state, BlockPos pos,
            BlockPos origin) {
        try {
            var handle = renderModel;
            if (handle == null) {
                var type = MethodType.methodType(void.class,
                        BakedModel.class, BlockState.class,
                        BlockPos.class, BlockPos.class);
                handle = MethodHandles.publicLookup().findVirtual(renderer.getClass(), "renderModel", type)
                        .asType(type.insertParameterTypes(0, Object.class));
                renderModel = handle;
            }
            handle.invokeExact(renderer, model, state, pos, origin);
        } catch (RuntimeException | Error failure) {
            throw failure;
        } catch (Throwable failure) {
            throw new IllegalStateException(failure);
        }
    }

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
