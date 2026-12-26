package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.aetherteam.aetherii.item.components.ArmorStyle;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(HumanoidArmorLayer.class)
public class EquipmentLayerRendererMixin {
    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V", at = @At("TAIL"))
    private void renderStyle(PoseStack pose, MultiBufferSource buffers, LivingEntity entity, EquipmentSlot slot, int light,
                             HumanoidModel<?> model, float swing, float amount, float partial, float age, float yaw,
                             float pitch, CallbackInfo ci) {
        var stack = entity.getItemBySlot(slot);
        ArmorStyle style = stack.get(AetherIIDataComponents.ARMOR_STYLE);
        if (style == null || !(stack.getItem() instanceof ArmorItem armor) || armor.getEquipmentSlot() != slot) return;
        String layer = slot == EquipmentSlot.LEGS ? "humanoid_leggings" : "humanoid";
        var key = new ArmorStyle.SpriteKey(entity.registryAccess(), style, layer);
        var sprite = Minecraft.getInstance().getTextureAtlas(AetherIIAtlases.ARMOR_STYLES_SHEET).apply(key.textureId());
        var consumer = buffers.getBuffer(RenderType.armorCutoutNoCull(AetherIIAtlases.ARMOR_STYLES_SHEET));
        model.renderToBuffer(pose, sprite.wrap(consumer), light, OverlayTexture.NO_OVERLAY);
    }
}
