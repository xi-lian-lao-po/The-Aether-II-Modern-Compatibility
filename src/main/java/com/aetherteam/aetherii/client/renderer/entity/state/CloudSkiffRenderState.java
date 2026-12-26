package com.aetherteam.aetherii.client.renderer.entity.state;

import net.minecraft.world.entity.AnimationState;

public class CloudSkiffRenderState extends EntityFrame {
    public AnimationState unfoldAnimationState;
    public AnimationState foldAnimationState;
    public int animationTick, hurtDir;
    public float hurtTime, damageTime, bubbleAngle, rowingTimeLeft, rowingTimeRight;
    public boolean isUnderWater;
    public float steering;
    public float wingLift;
}
