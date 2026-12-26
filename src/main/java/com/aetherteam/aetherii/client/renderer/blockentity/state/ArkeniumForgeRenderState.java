package com.aetherteam.aetherii.client.renderer.blockentity.state;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public class ArkeniumForgeRenderState extends BlockFrame {
    public net.minecraft.world.level.Level level;
    public int seed;
    public ItemStack item = ItemStack.EMPTY;
    public Direction facing = Direction.NORTH;

}
