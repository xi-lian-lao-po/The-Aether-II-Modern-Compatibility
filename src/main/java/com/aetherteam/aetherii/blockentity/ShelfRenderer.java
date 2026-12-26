package com.aetherteam.aetherii.blockentity;

import com.aetherteam.aetherii.block.ShelfBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = "aether_ii_modern_compat", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ShelfRenderer implements BlockEntityRenderer<ShelfBlockEntity> {
    private final ItemRenderer renderer;
    private final Map<BakedModel, Height> heights = new WeakHashMap<>();

    private ShelfRenderer(ItemRenderer renderer) {
        this.renderer = renderer;
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AetherIIBlockEntityTypes.SHELF.get(), context -> new ShelfRenderer(context.getItemRenderer()));
    }

    @Override
    public void render(ShelfBlockEntity shelf, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float rotation = -shelf.getBlockState().getValue(ShelfBlock.FACING).toYRot();
        int seed = Long.hashCode(shelf.getBlockPos().asLong());
        for (int slot = 0; slot < shelf.getContainerSize(); slot++) {
            ItemStack stack = shelf.getItem(slot);
            if (stack.isEmpty()) continue;
            BakedModel model = renderer.getModel(stack, shelf.getLevel(), null, seed + slot);
            Height height = heights.computeIfAbsent(model, ShelfRenderer::measure);
            boolean bottom = shelf.getAlignItemsToBottom();
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(rotation));
            pose.translate((slot - 1) * 0.3125F, bottom ? -0.25F : 0, -0.25F);
            pose.scale(0.25F, 0.25F, 0.25F);
            pose.translate(0, bottom ? -height.min : -(height.min + height.max) / 2, 0);
            renderer.render(stack, ItemDisplayContext.FIXED, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, model);
            pose.popPose();
        }
    }

    private record Height(float min, float max) {}

    // 按模型变换后的顶点计算底边及中心，资源重载后旧模型可回收。
    private static Height measure(BakedModel model) {
        PoseStack pose = new PoseStack();
        model.getTransforms().getTransform(ItemDisplayContext.FIXED).apply(false, pose);
        pose.translate(-0.5F, -0.5F, -0.5F);
        float min = Float.POSITIVE_INFINITY;
        float max = Float.NEGATIVE_INFINITY;
        RandomSource random = RandomSource.create(42);
        Vector3f vertex = new Vector3f();
        Direction[] directions = Direction.values();
        for (int i = 0; i <= directions.length; i++) {
            random.setSeed(42);
            for (var quad : model.getQuads(null, i == directions.length ? null : directions[i], random)) {
                int[] data = quad.getVertices();
                for (int j = 0; j < 4; j++) {
                    int base = j * (data.length / 4);
                    vertex.set(Float.intBitsToFloat(data[base]), Float.intBitsToFloat(data[base + 1]), Float.intBitsToFloat(data[base + 2]));
                    pose.last().pose().transformPosition(vertex);
                    min = Math.min(min, vertex.y());
                    max = Math.max(max, vertex.y());
                }
            }
        }
        return min <= max ? new Height(min, max) : new Height(-0.5F, 0.5F);
    }
}
