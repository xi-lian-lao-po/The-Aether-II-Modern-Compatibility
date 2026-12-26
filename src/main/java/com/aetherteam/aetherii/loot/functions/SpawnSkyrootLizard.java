package com.aetherteam.aetherii.loot.functions;
import com.google.gson.*;

import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

import com.aetherteam.aetherii.data.resources.registries.AetherIISkyrootLizardVariants;
import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.passive.SkyrootLizard;
import com.aetherteam.aetherii.entity.variant.SkyrootLizardVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

public class SpawnSkyrootLizard extends LootItemConditionalFunction {
    public static final class Serializer extends LootItemConditionalFunction.Serializer<SpawnSkyrootLizard> {
        @Override
        public void serialize(JsonObject json, SpawnSkyrootLizard value, JsonSerializationContext context) {
            super.serialize(json, value, context);
            json.addProperty("leaf_block", BuiltInRegistries.BLOCK.getKey(value.leafBlock.value()).toString());
        }

        @Override
        public SpawnSkyrootLizard deserialize(JsonObject json, JsonDeserializationContext context, LootItemCondition[] conditions) {
            return new SpawnSkyrootLizard(conditions, BuiltInRegistries.BLOCK.getHolderOrThrow(
                    net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                            net.minecraft.resources.ResourceLocation.parse(json.get("leaf_block").getAsString()))));
        }
    }

    private final Holder<Block> leafBlock;

    protected SpawnSkyrootLizard(LootItemCondition[] conditions, Holder<Block> leafBlock) {
        super(conditions);
        this.leafBlock = leafBlock;
    }

    /** 在战利品位置生成天根蜥蜴。 */
    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        ServerLevel serverLevel = context.getLevel();
        Vec3 originVec = context.getParamOrNull(LootContextParams.ORIGIN);
        if (originVec != null) {
            if (serverLevel.getRandom().nextInt(10) == 0) {
                SkyrootLizard lizard = AetherIIEntityTypes.SKYROOT_LIZARD.get().create(serverLevel);
                if (lizard != null) {
                    lizard.setPos(originVec.x + 0.5, originVec.y + 0.5, originVec.z + 0.5);
                    Holder<SkyrootLizardVariant> variant = AetherIISkyrootLizardVariants.getVariantForLeaves(serverLevel.registryAccess(), this.leafBlock);
                    lizard.setVariant(variant);
                    serverLevel.addFreshEntity(lizard);
                }
            }
        }
        return stack;
    }

    public static Builder<?> builder(Holder<Block> leafBlock) {
        return LootItemConditionalFunction.simpleBuilder((conditions) -> new SpawnSkyrootLizard(conditions, leafBlock));
    }

    @Override
    public LootItemFunctionType getType() {
        return AetherIILootFunctions.SPAWN_SKYROOT_LIZARD.get();
    }

}
