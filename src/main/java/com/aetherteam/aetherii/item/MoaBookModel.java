package com.aetherteam.aetherii.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

@EventBusSubscriber(modid = "aether_ii_modern_compat", value = Dist.CLIENT)
public final class MoaBookModel extends BakedModelWrapper<BakedModel> {
    private final ItemOverrides overrides;

    private MoaBookModel(BakedModel writtenBook, BakedModel knowledgeBook) {
        super(writtenBook);
        this.overrides = new ItemOverrides() {
            @Override
            public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
                if (data != null && data.value() == AetherIICreativeTabs.MOA_BOOK_MODEL) return knowledgeBook;
                return writtenBook.getOverrides().resolve(writtenBook, stack, level, entity, seed);
            }
        };
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }

    @SubscribeEvent
    public static void apply(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        var writtenBook = ModelResourceLocation.inventory(ResourceLocation.withDefaultNamespace("written_book"));
        var knowledgeBook = models.get(ModelResourceLocation.inventory(ResourceLocation.withDefaultNamespace("knowledge_book")));
        if (knowledgeBook != null) models.computeIfPresent(writtenBook, (key, original) -> new MoaBookModel(original, knowledgeBook));
    }
}
