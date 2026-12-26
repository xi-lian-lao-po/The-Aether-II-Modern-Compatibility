package com.aetherteam.aetherii.client.renderer.item.properties;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import com.aetherteam.aetherii.item.BeastPeltBundleItem;
import com.aetherteam.aetherii.client.renderer.item.properties.select.*;
import com.aetherteam.aetherii.client.renderer.item.properties.conditional.*;
import com.aetherteam.aetherii.client.renderer.item.properties.range.*;
import com.hp.compat.aether_ii_modern_compat.pack.LocalPack;
import com.hp.compat.aether_ii_modern_compat.pack.convert.ItemDefinitionCompiler.*;
import com.mojang.blaze3d.vertex.PoseStack;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;

public final class AetherIIItemModelProperties {
    private static volatile Map<String, Definition> definitions = Map.of();
    private static volatile Map<String, BakedModel> baked = Map.of();

    public static void additional(ModelEvent.RegisterAdditional event) {
        var assets = Minecraft.getInstance().getResourceManager().listPacks()
                .filter(LocalPack.class::isInstance).map(LocalPack.class::cast)
                .map(pack -> pack.contents().assets()).findFirst().orElseThrow();
        definitions = assets.items();
        com.aetherteam.aetherii.client.AetherIIClientExtensions.loadEquipment(assets.equipment());
        definitions.entrySet().stream().filter(entry -> requiresBake(entry.getKey(), entry.getValue()))
                .flatMap(entry -> entry.getValue().dependencies().stream()).distinct()
                .forEach(id -> event.register(ResourceLocation.parse(id)));
    }

    private static boolean requiresBake(String id, Definition definition) {
        return !(definition.root() instanceof Layer layer) || layer.renderer() != null
                || id.endsWith(":mural_item") || id.endsWith("_animated");
    }

    public static void bake(ModelEvent.ModifyBakingResult event) {
        var models = new HashMap<String, BakedModel>();
        definitions.values().forEach(d -> d.dependencies().forEach(id -> {
            var model = event.getModels().get(ResourceLocation.parse(id));
            if (model != null) models.put(id, model);
        }));
        baked = Map.copyOf(models);
        definitions.forEach((id, definition) -> {
            if (definition.root() instanceof Layer layer && layer.renderer() == null && !id.endsWith(":mural_item")) return;
            var key = new ModelResourceLocation(ResourceLocation.parse(id), "inventory");
            event.getModels().computeIfPresent(key, (k, base) -> new DynamicModel(base, definition));
        });
    }

    public static BakedModel model(String id) {
        return baked.get(id);
    }

    public static List<Layer> layers(ItemStack stack, ItemDisplayContext context) {
        var definition = definitions.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        var mc = Minecraft.getInstance();
        return definition == null ? List.of() : definition.root().resolve(new State(stack, mc.level, mc.player, 0, context));
    }

    public static void register(ModelEvent.BakingCompleted event) {
        definitions.forEach((id, definition) -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id))
                .ifPresent(item -> register(item, definition.root())));
    }

    // 仅把定义树实际使用的键挂到对应物品上，显示上下文和枚举分支由模型在变换时解析。
    private static void register(Item item, Node node) {
        Property property;
        if (node instanceof Condition c) {
            property = c.property();
            register(item, c.yes());
            register(item, c.no());
        } else if (node instanceof Range r) {
            property = r.property();
            r.entries().forEach(entry -> register(item, entry.node()));
            register(item, r.fallback());
        } else if (node instanceof Select s) {
            property = s.property();
            s.cases().forEach(entry -> register(item, entry.node()));
            register(item, s.fallback());
        } else if (node instanceof Composite group) {
            group.children().forEach(child -> register(item, child));
            return;
        } else { return; }
        ItemProperties.register(item, ResourceLocation.parse(property.id()), (stack, level, owner, seed) -> {
            var state = new State(stack, level, owner, seed, ItemDisplayContext.NONE);
            if (node instanceof Select selection) {
                String value = state.select(property);
                for (int i = 0; i < selection.cases().size(); ++i) {
                    if (value != null && selection.cases().get(i).values().contains(value)) return i + 1;
                }
                return 0;
            }
            return state.number(property);
        });
    }

    private static final ThreadLocal<List<Layer>> CURRENT = new ThreadLocal<>();

    public static List<Layer> takeLayers(ItemStack stack, ItemDisplayContext context) {
        var resolved = CURRENT.get();
        CURRENT.remove();
        return resolved != null ? resolved : layers(stack, context);
    }

    private record State(ItemStack stack, ClientLevel level, LivingEntity entity, int seed, ItemDisplayContext context) implements Values {
        public boolean condition(Property property) {
            return switch (property.id()) {

                case "aether_ii:attached_companion" -> AttachedCompanion.get(stack, level, entity, seed, context);
                case "aether_ii:stored_companion" -> StoredCompanion.get(stack, level, entity, seed, context);
                case "aether_ii:using_item" -> BetterIsUsingItem.get(stack, level, entity, seed, context);
                case "aether_ii:has_block_state" -> HasBlockState.get(stack, level, entity, seed, context);
                case "aether_ii:holding_shift" -> HoldingShift.get(stack, level, entity, seed, context);
                case "aether_ii:lasso_throw" -> LassoThrow.get(stack, level, entity, seed, context);
                case "minecraft:using_item" -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack;
                case "minecraft:bundle/has_selected_item" -> BeastPeltBundleItem.selected(stack) >= 0;
                case "minecraft:custom_model_data" -> (stack.hasTag() ? stack.getTag().getInt("CustomModelData") : 0) != 0;
                case "minecraft:has_component" -> {
                    var args = property.parameters();
                    String name = args.has("component") ? args.get("component").getAsString() : "aether_ii:darts_loaded";
                    var table = stack.getTagElement("aether_ii_components");
                    if (name.equals("aether_ii:darts_loaded")
                            && (!args.has("ignore_default") || !args.get("ignore_default").getAsBoolean())) {
                        yield ClientComponents.has(stack, ClientComponents.DARTS_LOADED);
                    }
                    if (name.startsWith("aether_ii:")) yield table != null && table.contains(name);
                    yield com.aetherteam.aetherii.compat.forge.ItemComponentsCompat.read(stack).contains(name);
                }
                default -> false;
            };
        }

        public String select(Property property) {
            net.minecraft.util.StringRepresentable choice = switch (property.id()) {

                case "aether_ii:feather_color" -> SelectFeatherColor.get(stack, level, entity, seed, context);
                case "aether_ii:moa_egg/feather_color" -> SelectMoaEggType.FeatherColor.get(stack, level, entity, seed, context);
                case "aether_ii:moa_egg/feather_shape" -> SelectMoaEggType.FeatherShape.get(stack, level, entity, seed, context);
                case "aether_ii:moa_egg/eye_color" -> SelectMoaEggType.EyeColor.get(stack, level, entity, seed, context);
                case "aether_ii:moa_egg/keratin_color" -> SelectMoaEggType.KeratinColor.get(stack, level, entity, seed, context);
                case "minecraft:display_context" -> context;
                default -> null;
            };
            if (choice != null) return choice.getSerializedName();
            if (property.id().equals("minecraft:charge_type")) {
                var projectiles = stack.hasTag() ? stack.getTag().getList("ChargedProjectiles", 10) : new net.minecraft.nbt.ListTag();
                return projectiles.isEmpty() ? "none" : projectiles.stream().anyMatch(tag -> ItemStack.of((net.minecraft.nbt.CompoundTag) tag).is(Items.FIREWORK_ROCKET)) ? "rocket" : "arrow";
            }
            if (property.id().equals("minecraft:local_time")) {
                var pattern = property.parameters().get("pattern");
                return LocalDate.now().format(DateTimeFormatter.ofPattern(pattern == null ? "MM-dd" : pattern.getAsString(), Locale.ROOT));
            }
            return null;
        }

        public float number(Property property) {
            return switch (property.id()) {

                case "aether_ii:better_cooldown" -> BetterCooldown.get(stack, level, entity, seed);
                case "aether_ii:reinforcement_tier" -> ReinforcementTierRange.get(stack, level, entity, seed);
                case "aether_ii:darts_loaded" -> DartsLoadedRange.get(stack, level, entity, seed);
                case "aether_ii:healing_stone_charges" -> HealingStoneChargeRange.get(stack, level, entity, seed);
                case "aether_ii:parachuting" -> ParachutingRange.get(stack, level, entity, seed);
                case "aether_ii:dull_ability" -> DullAbilityRange.get(stack, level, entity, seed);
                case "minecraft:crossbow/pull" -> entity == null || entity.getUseItem() != stack ? 0F
                        : (float) entity.getTicksUsingItem() / Math.max(1, CrossbowItem.getChargeDuration(stack));
                default -> condition(property) ? 1F : 0F;
            };
        }
    }

    private static final class DynamicModel extends BakedModelWrapper<BakedModel> {
        private final ItemOverrides overrides;

        DynamicModel(BakedModel model, Definition definition) {
            super(model);
            overrides = new ItemOverrides() {
                @Override
                public BakedModel resolve(BakedModel base, ItemStack stack, ClientLevel level, LivingEntity owner, int seed) {
                    return new BakedModelWrapper<BakedModel>(originalModel) {
                        @Override
                        public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean left) {
                            var layers = definition.root().resolve(new State(stack, level, owner, seed, context));
                            var first = layers.get(0);
                            var parent = first.model() == null ? originalModel : baked.getOrDefault(first.model(), originalModel);
                            BakedModel transformed = layers.size() > 1 ? parent : parent.applyTransform(context, pose, left);
                            if (layers.size() == 1 && first.renderer() == null && !ClientComponents.has(stack, ClientComponents.MURAL_SECTION)) {
                                return transformed;
                            }
                            CURRENT.set(layers);
                            return new BakedModelWrapper<BakedModel>(transformed) {
                                @Override
                                public boolean isCustomRenderer() { return true; }
                            };
                        }
                    };
                }
            };
        }

        @Override
        public ItemOverrides getOverrides() { return overrides; }
    }
}
