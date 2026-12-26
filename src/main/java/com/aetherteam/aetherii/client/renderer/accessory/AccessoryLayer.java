package com.aetherteam.aetherii.client.renderer.accessory;

import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.integration.AccessoryUtil;
import com.aetherteam.aetherii.inventory.container.AccessoryContainer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class AccessoryLayer<S extends AbstractClientPlayer, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private final HumanoidModel<S> accessoryModel;

    public AccessoryLayer(RenderLayerParent<S, M> renderer) {
        super(renderer);
        this.accessoryModel = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(AetherIIModelLayers.ACCESSORY));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, S player,
                       float swing, float amount, float partial, float age, float yaw, float pitch) {
        ItemStack stack = AccessoryUtil.getFirst(player, AccessoryContainer.SlotType.ACCESSORY).orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) return;
        ResourceLocation item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        ResourceLocation texture = item.withPath(path -> "textures/entity/equipment/accessory/" + path + ".png");
        if (Minecraft.getInstance().getResourceManager().getResource(texture).isEmpty()) return;
        getParentModel().copyPropertiesTo(accessoryModel);
        accessoryModel.renderToBuffer(poseStack, buffers.getBuffer(RenderType.armorCutoutNoCull(texture)),
                packedLight, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
    }
}
