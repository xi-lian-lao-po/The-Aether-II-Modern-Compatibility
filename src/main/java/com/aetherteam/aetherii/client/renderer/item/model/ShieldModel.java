package com.aetherteam.aetherii.client.renderer.item.model;

import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

final class ShieldModel {
    private final Map<ResourceLocation, List<BakedQuad>> layers = new HashMap<>();

    private List<BakedQuad> bake(ResourceLocation texture) {
        var sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
        var elements = new ItemModelGenerator().processFrames(0, "layer0", sprite.contents());
        var bakery = new FaceBakery();
        var quads = new ArrayList<BakedQuad>();
        for (var part : elements) {
            // 补偿烘焙时正反面的纹理收缩，并保持边缘采样与原像素对齐。
            if (part.faces.size() == 1) {
                var side = part.faces.entrySet().iterator().next();
                var axis = side.getKey().getAxis();
                if (axis != Direction.Axis.Z) {
                    float ratio = sprite.uvShrinkRatio();
                    part.from.x = expand(part.from.x, 8F, ratio);
                    part.from.y = expand(part.from.y, 8F, ratio);
                    part.to.x = expand(part.to.x, 8F, ratio);
                    part.to.y = expand(part.to.y, 8F, ratio);
                    float[] uv = side.getValue().uv.uvs;
                    int offset = axis == Direction.Axis.Y ? 0 : 1;
                    float center = (uv[offset] + uv[offset + 2]) / 2F;
                    uv[offset] = expand(uv[offset], center, ratio);
                    uv[offset + 2] = expand(uv[offset + 2], center, ratio);
                }
            }
            part.faces.forEach((side, face) -> quads.add(bakery.bakeQuad(part.from, part.to, face, sprite,
                    side, BlockModelRotation.X0_Y0, part.rotation, part.shade, texture)));
        }
        return quads;
    }

    void render(ItemSpecialRenderer.Draw d) {
        var textures = d.data().getAsJsonObject("textures");
        var pose = d.pose();
        var consumer = ItemRenderer.getFoilBufferDirect(d.buffers(), Sheets.cutoutBlockSheet(), true, d.stack().hasFoil());
        for (int index = 0; index < 9; ++index) {
            boolean front = index < 4;
            boolean handle = index == 8;
            var id = handle ? textures.get("handle") : textures.getAsJsonArray(front ? "front" : "back").get(index % 4);
            pose.pushPose();
            pose.translate(.5F, .5F, .5F);
            if (handle) {
                pose.mulPose(Axis.YP.rotationDegrees(-90));
                pose.mulPose(Axis.XP.rotationDegrees(-180));
                pose.translate(0, .5F / 16, 3F / 16);
                pose.scale(1, 1, 2);
            } else {
                float offset = front ? 8F : 7.998F;
                pose.translate(((index % 2 == 0 ? -offset : offset) + 3) / 16,
                        ((index % 4 < 2 ? offset : -offset) - .5F) / 16, 3.5F / 16 + (front ? .0001F : -.0001F));
                if (!front) pose.scale(.9999F, .9999F, .9999F);
            }
            pose.translate(-.5F, -.5F, -.5F);
            for (var quad : layers.computeIfAbsent(ResourceLocation.parse(id.getAsString()), this::bake)) {
                if (handle || (quad.getDirection() == Direction.SOUTH) == front) {
                    consumer.putBulkData(pose.last(), quad, 1, 1, 1, d.light(), d.overlay());
                }
            }
            pose.popPose();
        }
    }

    private static float expand(float edge, float center, float ratio) {
        return net.minecraft.util.Mth.clamp(edge + (edge - center) * ratio, 0F, 16F);
    }
}
