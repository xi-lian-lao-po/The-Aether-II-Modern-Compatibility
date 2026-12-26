package com.aetherteam.aetherii.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;

@EventBusSubscriber(modid = "aether_ii_modern_compat", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class MoaBookModel extends BakedModelWrapper<BakedModel> {
    private final ItemOverrides overrides;

    private MoaBookModel(BakedModel writtenBook, BakedModel knowledgeBook) {
        super(writtenBook);
        this.overrides = new ItemOverrides() {
            @Override
            public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                int data = stack.hasTag() ? stack.getTag().getInt("CustomModelData") : 0;
                if (data == AetherIICreativeTabs.MOA_BOOK_MODEL) return knowledgeBook;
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
        var writtenBook = new ModelResourceLocation(ResourceLocation.withDefaultNamespace("written_book"), "inventory");
        var knowledgeBook = models.get(new ModelResourceLocation(ResourceLocation.withDefaultNamespace("knowledge_book"), "inventory"));
        if (knowledgeBook != null) models.computeIfPresent(writtenBook, (key, original) -> new MoaBookModel(original, knowledgeBook));
    }
}
