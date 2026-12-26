package com.aetherteam.aetherii.client.renderer.entity.state;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** 仅在一次绘制中传递的插值结果，动画时钟归实体所有。 */
public class EntityFrame {
    public net.minecraft.world.entity.Pose pose;
    public Entity entity;
    public float ageScale, ageInTicks, partialTick, walkAnimationPos, walkAnimationSpeed, xRot, yRot, bodyRot, deathTime;
    public boolean isInvisible, isBaby, isPassenger;
    public int lightCoords;

    public void capture(Entity source, float partial, int light) {
        entity = source;
        partialTick = partial;
        ageInTicks = source.tickCount + partial;
        lightCoords = light;
        isInvisible = source.isInvisible();
        isPassenger = source.isPassenger();
    }

    public boolean appearsGlowing() {
        return Minecraft.getInstance().shouldEntityAppearGlowing(entity);
    }
}
