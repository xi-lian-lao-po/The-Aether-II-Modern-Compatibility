package com.aetherteam.aetherii.entity.ai.controller;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;

/** 移动由实体自行控制 */
public class BlankMoveControl extends MoveControl {
    public BlankMoveControl(Mob mob) {
        super(mob);
    }

    public void tick() { }
}
