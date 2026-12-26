package com.aetherteam.aetherii.entity;

import net.minecraft.world.entity.Entity;

/** 细化实体着地判定 */
public interface NotGrounded {
    boolean isEntityOnGround();

    void setEntityOnGround(boolean onGround);
}