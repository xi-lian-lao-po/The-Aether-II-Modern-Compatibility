package com.aetherteam.aetherii.mixin.mixins.client;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes;
import com.aetherteam.aetherii.mixin.wrappers.client.AlternateItemModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {
    @Inject(method = "getModel(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Lnet/minecraft/client/resources/model/BakedModel;", at = @At("HEAD"), cancellable = true)
    private void selectModel(ItemStack stack, Level level, LivingEntity owner, int seed, CallbackInfoReturnable<BakedModel> cir) {
        var location = AlternateItemModels.select(stack);
        if (location == null) return;
        var manager = Minecraft.getInstance().getModelManager();
        var model = manager.getModel(location);
        if (model != manager.getMissingModel()) cir.setReturnValue(model);
    }

    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderModelLists(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemStack;IILcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"))
    private void renderIrradiated(ItemRenderer renderer, BakedModel model, ItemStack stack, int light, int overlay,
                                  PoseStack pose, VertexConsumer vertices, ItemStack input,
                                  ItemDisplayContext display, boolean left, PoseStack poses,
                                  MultiBufferSource buffers, int packedLight, int packedOverlay, BakedModel original) {
        if (!stack.hasFoil() && stack.is(AetherIITags.Items.IRRADIATED_ITEM)) {
            vertices = VertexMultiConsumer.create(buffers.getBuffer(AetherIIRenderTypes.irradiatedGlint()), vertices);
        }
        renderer.renderModelLists(model, stack, light, overlay, pose, vertices);
    }
}
