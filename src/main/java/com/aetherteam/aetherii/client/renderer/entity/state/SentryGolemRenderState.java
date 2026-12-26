package com.aetherteam.aetherii.client.renderer.entity.state;

import net.minecraft.world.entity.AnimationState;

public class SentryGolemRenderState extends EntityFrame {
    public boolean ranged;

    public AnimationState checkSelfAnimationState;
    public AnimationState lookAroundAnimationState;
    public AnimationState attackAnimationState;
    public AnimationState attackReadyAnimationState;
    public AnimationState attackRangeReadyAnimationState;
    public AnimationState attackRangeAnimationState;
}
