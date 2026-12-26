package com.aetherteam.aetherii.client.renderer.entity.state;

import java.util.Optional;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;

public class KirridRenderState extends EntityFrame {
    public boolean plate;
    public boolean wool;
    public AnimationState jumpAnimationState;
    public AnimationState ramAnimationState;
    public AnimationState eatAnimationState;
    public EntityType<?> entityType;
    public int id;
    public Optional<Integer> woolColor;

    public KirridRenderState() {
        this.woolColor = Optional.empty();
    }
}
