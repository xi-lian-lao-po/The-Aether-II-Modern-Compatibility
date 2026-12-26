package com.aetherteam.aetherii.client.renderer.accessory;

import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.client.renderer.AetherIIModelLayers;
import com.aetherteam.aetherii.client.renderer.accessory.model.GlovesModel;
import com.aetherteam.aetherii.integration.AccessoryUtil;
import com.aetherteam.aetherii.inventory.container.AccessoryContainer;
import com.aetherteam.aetherii.item.components.ArmorStyle;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

public class GlovesLayer<S extends AbstractClientPlayer, M extends PlayerModel<S>> extends RenderLayer<S, M> implements FirstPersonRendering {
    private final GlovesModel glovesModel;
    private final GlovesModel glovesModelSlim;
    private final GlovesModel glovesModelFirstPerson;
    private final GlovesModel glovesModelSlimFirstPerson;

    public GlovesLayer(RenderLayerParent<S, M> renderer) {
        super(renderer);
        this.glovesModel = new GlovesModel(Minecraft.getInstance().getEntityModels().bakeLayer(AetherIIModelLayers.GLOVES));
        this.glovesModelSlim = new GlovesModel(Minecraft.getInstance().getEntityModels().bakeLayer(AetherIIModelLayers.GLOVES_SLIM));
        this.glovesModelFirstPerson = new GlovesModel(Minecraft.getInstance().getEntityModels().bakeLayer(AetherIIModelLayers.GLOVES_FIRST_PERSON));
        this.glovesModelSlimFirstPerson = new GlovesModel(Minecraft.getInstance().getEntityModels().bakeLayer(AetherIIModelLayers.GLOVES_SLIM_FIRST_PERSON));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, S player,
                       float swing, float amount, float partial, float age, float yaw, float pitch) {
        ItemStack stack = AccessoryUtil.getFirst(player, AccessoryContainer.SlotType.HANDWEAR).orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) return;
        GlovesModel gloves = isSlim(player) ? glovesModelSlim : glovesModel;
        gloves.leftArm.copyFrom(getParentModel().leftArm);
        gloves.rightArm.copyFrom(getParentModel().rightArm);
        renderArm(gloves.leftArm, stack, poseStack, buffers, packedLight);
        renderArm(gloves.rightArm, stack, poseStack, buffers, packedLight);
    }

    private static boolean isSlim(Player player) {
        return player instanceof AbstractClientPlayer client && "slim".equals(client.getModelName());
    }

    @Override
    public void renderOnFirstPerson(HumanoidArm arm, ItemStack stack, Player player, PoseStack poseStack,
                                    PlayerModel<?> model, MultiBufferSource collector, int packedLight) {
        GlovesModel gloves = isSlim(player) ? glovesModelSlimFirstPerson : glovesModelFirstPerson;
        ModelPart glove = arm == HumanoidArm.RIGHT ? gloves.rightArm : gloves.leftArm;
        ModelPart source = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        glove.resetPose();
        glove.offsetRotation(new Vector3f(source.xRot, source.yRot, source.zRot));
        renderArm(glove, stack, poseStack, collector, packedLight);
    }

    private static void renderArm(ModelPart arm, ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light) {
        ResourceLocation texture = BuiltInRegistries.ITEM.getKey(stack.getItem())
                .withPath(path -> "textures/entity/equipment/humanoid_gloves/" + path + ".png");
        if (Minecraft.getInstance().getResourceManager().getResource(texture).isEmpty()) return;
        RenderType type = RenderType.armorCutoutNoCull(texture);
        arm.render(pose, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY);
        int color = com.aetherteam.aetherii.client.AetherIIClientExtensions.defaultDye(stack);
        if (color != 0) {
            arm.render(pose, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY, ARGB.redFloat(color | 0xff000000), ARGB.greenFloat(color | 0xff000000), ARGB.blueFloat(color | 0xff000000), ARGB.alphaFloat(color | 0xff000000));
        }
        ArmorStyle style = ClientComponents.get(stack, ClientComponents.ARMOR_STYLE);
        var level = Minecraft.getInstance().level;
        if (style != null && level != null) {
            ResourceLocation key = new ArmorStyle.SpriteKey(level.registryAccess(), style, "humanoid_gloves").textureId();
            Material material = new Material(AetherIIAtlases.ARMOR_STYLES_SHEET, key);
            arm.render(pose, material.buffer(buffers, RenderType::armorCutoutNoCull), light, OverlayTexture.NO_OVERLAY);
        }
    }
}
