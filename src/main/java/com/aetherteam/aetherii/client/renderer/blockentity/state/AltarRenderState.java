package com.aetherteam.aetherii.client.renderer.blockentity.state;

import java.util.Collections;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public class AltarRenderState extends BlockFrame {
    public net.minecraft.world.level.Level level;
    public int seed;
    public float inputItemRotation;
    public ItemStack displayItem;
    public float bobOff;
    public int progress;
    public float ambSpinningSpeed = 0.025F;
    public double ambFinalSpeed;

    public List<ItemStack> fuelItems = Collections.emptyList();
    public ItemStack itemInput = ItemStack.EMPTY;
    public Direction facing = Direction.NORTH;

}
