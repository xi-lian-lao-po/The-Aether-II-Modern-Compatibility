package com.aetherteam.aetherii.client.renderer.blockentity.state;

import com.aetherteam.aetherii.blockentity.VaseBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class VaseRenderState extends BlockFrame {
    public float yRot;
    @Nullable public VaseBlockEntity.WobbleStyle wobbleStyle;
    public float wobbleProgress;
    public Direction direction;
    public ResourceLocation vaseTexture;

    public VaseRenderState() {
        this.direction = Direction.NORTH;
    }
}
