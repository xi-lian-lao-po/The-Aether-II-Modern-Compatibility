package com.aetherteam.aetherii.client.renderer.blockentity;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;

public class SkyrootChestRenderer<T extends BlockEntity & LidBlockEntity> extends ChestRenderer<T> {
	public SkyrootChestRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected @Nullable Material getMaterial(T blockEntity, net.minecraft.world.level.block.state.properties.ChestType type) {
		return switch (type) {
			case LEFT -> AetherIIAtlases.SKYROOT_CHEST_LEFT_MATERIAL;
			case RIGHT -> AetherIIAtlases.SKYROOT_CHEST_RIGHT_MATERIAL;
			case SINGLE -> AetherIIAtlases.SKYROOT_CHEST_MATERIAL;
		};
	}
}
