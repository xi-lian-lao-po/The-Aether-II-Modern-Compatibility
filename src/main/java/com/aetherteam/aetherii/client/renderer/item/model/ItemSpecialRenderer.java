package com.aetherteam.aetherii.client.renderer.item.model;

import com.aetherteam.aetherii.item.BeastPeltBundleItem;
import com.aetherteam.aetherii.client.AetherIIAtlases;
import com.aetherteam.aetherii.item.components.AetherIIDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import com.aetherteam.aetherii.client.renderer.item.properties.AetherIIItemModelProperties;
import com.google.gson.JsonObject;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.component.BundleContents;
import java.util.HashMap;
import java.util.Map;

public final class ItemSpecialRenderer extends BlockEntityWithoutLevelRenderer {
    private final Map<ModelLayerLocation, ModelPart> parts = new HashMap<>();
    private final Minecraft mc;
    private final ShieldModel shields = new ShieldModel();

    public ItemSpecialRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
        mc = minecraft;
    }

    record Draw(ItemSpecialRenderer renderer, ItemStack stack, PoseStack pose, MultiBufferSource buffers,
                int light, int overlay, JsonObject data) {
        ResourceLocation texture() {
            return ResourceLocation.parse(data.get("texture").getAsString());
        }

        ModelPart part(ModelLayerLocation id) {
            return renderer.parts.computeIfAbsent(id, renderer.mc.getEntityModels()::bakeLayer);
        }

        void draw(ModelLayerLocation id, VertexConsumer consumer) {
            pose.pushPose();
            pose.translate(.5F, 1.5F, .5F);
            pose.mulPose(Axis.XP.rotationDegrees(180));
            part(id).render(pose, consumer, light, overlay);
            pose.popPose();
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var layers = AetherIIItemModelProperties.takeLayers(stack, context);
        for (var layer : layers) {
            var data = layer.renderer();
            if (data == null) {
                var model = AetherIIItemModelProperties.model(layer.model());
                if (model == null) continue;
                if (layers.size() > 1) {
                    pose.pushPose();
                    pose.translate(.5, .5, .5);
                    boolean left = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                    mc.getItemRenderer().render(stack, context, left, pose, buffers, light, overlay, model);
                    pose.popPose();
                    continue;
                }
                if (stack.has(AetherIIDataComponents.MURAL_SECTION)) {
                    var consumer = ItemRenderer.getFoilBufferDirect(buffers, net.minecraft.client.renderer.Sheets.cutoutBlockSheet(), true, stack.hasFoil());
                    for (var quad : MuralItemModel.quads(stack, model)) consumer.putBulkData(pose.last(), quad, 1, 1, 1, 1, light, overlay);
                    continue;
                }
                for (var pass : model.getRenderPasses(stack, true)) {
                    for (var type : pass.getRenderTypes(stack, true)) {
                        mc.getItemRenderer().renderModelLists(pass, stack, light, overlay, pose,
                                ItemRenderer.getFoilBufferDirect(buffers, type, true, stack.hasFoil()));
                    }
                }
                continue;
            }
            Draw draw = new Draw(this, stack, pose, buffers, light, overlay, data);
            switch (data.get("type").getAsString()) {
                case "aether_ii:shield" -> shields.render(draw);
                case "minecraft:chest" -> draw.part(ModelLayers.CHEST).render(pose,
                        AetherIIAtlases.CHEST_MAPPER.apply(draw.texture()).buffer(buffers, RenderType::entityCutout), light, overlay);
                case "minecraft:bundle/selected_item" -> {
                    var contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
                    int index = BeastPeltBundleItem.selected(stack);
                    if (index >= 0) {
                        pose.pushPose();
                        pose.translate(.5, .5, .5);
                        mc.getItemRenderer().renderStatic(contents.getItemUnsafe(index), context, light, overlay, pose, buffers, mc.level, 0);
                        pose.popPose();
                    }
                }
                case "aether_ii:music_player_disc" -> MusicPlayerDiscModel.render(draw, context);
                case "aether_ii:abandoned_bag" -> AbandonedBagSpecialRenderer.render(draw);
                case "aether_ii:fungal_cache" -> FungalCacheSpecialRenderer.render(draw);
                case "aether_ii:vase" -> VaseSpecialRenderer.render(draw);
                case "aether_ii:alkahest_purifier" -> AlkahestPurifierSpecialRenderer.render(draw);
                case "aether_ii:sentry_crate" -> SentryCrateSpecialRenderer.render(draw);
                case "aether_ii:sage_chest" -> SageChestSpecialRenderer.render(draw);
                case "aether_ii:sentry_spawner" -> SentrySpawnerSpecialRenderer.render(draw);
                case "aether_ii:skyroot_bed" -> SkyrootBedSpecialRenderer.render(draw);
                case "aether_ii:copy_block" -> CopyBlockSpecialRenderer.render(draw);
            }
        }
    }
}
