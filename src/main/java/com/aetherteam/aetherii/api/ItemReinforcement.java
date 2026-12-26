package com.aetherteam.aetherii.api;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.compat.forge.ItemComponentsCompat;
import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.item.components.Charms;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;

import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.item.components.ReinforcementTier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public record ItemReinforcement(Upgrade... upgrades) {
    public static final Codec<ItemReinforcement> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            Upgrade.CODEC.listOf().fieldOf("operations").forGetter((a) -> List.of(a.upgrades()))
    ).apply(instance, ItemReinforcement::new));
    public static final StreamCodec<FriendlyByteBuf, ItemReinforcement> DIRECT_STREAM_CODEC = StreamCodec.of((b, v) ->
            CompatCodecs.list(Upgrade.STREAM_CODEC).encode(b, AetherIIPacketHandler.validateUpgrades(List.of(v.upgrades()))),
            b -> new ItemReinforcement(AetherIIPacketHandler.validateUpgrades(CompatCodecs.list(Upgrade.STREAM_CODEC).decode(b))));
    public static final Codec<Holder<ItemReinforcement>> CODEC = RegistryFileCodec.create(AetherIIRegistries.ITEM_REINFORCEMENT, DIRECT_CODEC);
    public static final StreamCodec<FriendlyByteBuf, Holder<ItemReinforcement>> STREAM_CODEC = AetherIIPacketHandler.holder(AetherIIRegistries.ITEM_REINFORCEMENT, DIRECT_STREAM_CODEC);

    public ItemReinforcement(List<Upgrade> upgrades) {
        this(upgrades.toArray(Upgrade[]::new));
    }

    public ItemStack modify(ItemStack stack, int tierGoal) {
        ReinforcementTier tier = ItemDefaults.get(stack, ItemDefaults.REINFORCEMENT_TIER);
        int startingTier = 0;
        if (tier != null) {
            startingTier = tier.getTierNumber();
        }
        for (int i = startingTier; i < tierGoal; i++) {
            this.upgrades()[i].modify(stack);
        }
        return stack;
    }

    public record Upgrade(Component description, Cost cost, ComponentOperation... operations) {
        public static final Codec<Upgrade> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                ExtraCodecs.COMPONENT.fieldOf("description").forGetter(Upgrade::description),
                Cost.CODEC.fieldOf("cost").forGetter(Upgrade::cost),
                ComponentOperation.CODEC.listOf().fieldOf("operations").forGetter((u) -> List.of(u.operations()))
        ).apply(instance, Upgrade::new));
        public static final StreamCodec<FriendlyByteBuf, Upgrade> STREAM_CODEC = StreamCodec.of((b, v) -> {
            b.writeComponent(v.description());
            Cost.STREAM_CODEC.encode(b, v.cost());
            CompatCodecs.list(ComponentOperation.STREAM_CODEC).encode(b, List.of(v.operations()));
        }, b -> new Upgrade(b.readComponent(), Cost.STREAM_CODEC.decode(b), CompatCodecs.list(ComponentOperation.STREAM_CODEC).decode(b)));

        private Upgrade(Component description, Cost cost, List<ComponentOperation> operations) {
            this(description, cost, operations.toArray(ComponentOperation[]::new));
        }

        public ItemStack modify(ItemStack stack) {
            for (ComponentOperation info : this.operations()) {
                info.modifyComponent(stack);
            }
            return stack;
        }
    }

    public record Cost(ItemStack primaryCost, Optional<ItemStack> secondaryCost) {
        private static final Codec<ItemStack> STACK = ExtraCodecs.JSON.xmap(raw -> {
            JsonObject data = raw.getAsJsonObject();
            var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(data.get("id").getAsString())).orElseThrow();
            var stack = new ItemStack(item, data.has("count") ? data.get("count").getAsInt() : 1);
            if (data.has("components")) stack.setTag(ItemComponentsCompat.toTag(data.getAsJsonObject("components")));
            return stack;
        }, stack -> {
            JsonObject data = new JsonObject();
            data.addProperty("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            data.addProperty("count", stack.getCount());
            if (stack.hasTag()) data.add("components", net.minecraft.nbt.NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, ItemComponentsCompat.read(stack)));
            return data;
        });

        public static final Codec<Cost> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                STACK.fieldOf("primary_cost").forGetter(Cost::primaryCost),
                STACK.optionalFieldOf("secondary_cost").forGetter(Cost::secondaryCost)
        ).apply(instance, Cost::new));
        public static final StreamCodec<FriendlyByteBuf, Cost> STREAM_CODEC = StreamCodec.of((b, v) -> {
            CompatCodecs.ITEM_STACK.encode(b, v.primaryCost());
            CompatCodecs.optional(CompatCodecs.ITEM_STACK).encode(b, v.secondaryCost());
        }, b -> new Cost(CompatCodecs.ITEM_STACK.decode(b), CompatCodecs.optional(CompatCodecs.ITEM_STACK).decode(b)));

        public Cost(ItemStack primaryCost, ItemStack secondaryCost) {
            this(primaryCost, Optional.of(secondaryCost));
        }

        public Cost(ItemStack primaryCost) {
            this(primaryCost, Optional.empty());
        }
    }

    public record ComponentValue<V>(ResourceLocation type, V value) {}

    public static abstract class ComponentOperation<V> {
        public enum OperationType implements StringRepresentable {
            ADD, SET;
            public static final StringRepresentable.EnumCodec<OperationType> CODEC = StringRepresentable.fromEnum(OperationType::values);
            public static final StreamCodec<FriendlyByteBuf, OperationType> STREAM_CODEC = CompatCodecs.fromCodec(CODEC);
            public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
        }

        public static final Codec<ComponentValue<JsonElement>> COMPONENT_CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("type").forGetter(ComponentValue::type),
                ExtraCodecs.JSON.fieldOf("value").forGetter(ComponentValue::value)
        ).apply(i, ComponentValue::new));
        public static final Codec<ComponentOperation> CODEC = OperationType.CODEC.dispatch(ComponentOperation::type,
                type -> type == OperationType.ADD ? Add.CODEC.fieldOf("value").codec() : Set.CODEC.fieldOf("value").codec());
        public static final StreamCodec<FriendlyByteBuf, ComponentOperation> STREAM_CODEC = StreamCodec.of((b, v) -> {
            OperationType.STREAM_CODEC.encode(b, v.type());
            if (v instanceof Add add) Add.STREAM_CODEC.encode(b, add);
            else Set.STREAM_CODEC.encode(b, (Set) v);
        }, b -> OperationType.STREAM_CODEC.decode(b) == OperationType.ADD ? Add.STREAM_CODEC.decode(b) : Set.STREAM_CODEC.decode(b));

        protected final ComponentValue<V> componentInfo;
        public ComponentOperation(ComponentValue<V> componentInfo) { this.componentInfo = componentInfo; }
        public ComponentValue<V> componentInfo() { return componentInfo; }
        public abstract ItemStack modifyComponent(ItemStack stack);
        public abstract OperationType type();
    }

    public static class Add<N extends Number> extends ComponentOperation<N> {
        public static final Codec<Add> CODEC = COMPONENT_CODEC.xmap(c -> new Add<>(c.type(), c.value().getAsNumber()),
                op -> new ComponentValue<>(op.componentInfo.type(), new com.google.gson.JsonPrimitive((Number) op.componentInfo.value())));
        public static final StreamCodec<FriendlyByteBuf, Add> STREAM_CODEC = CompatCodecs.fromCodec(CODEC);

        public Add(ResourceLocation type, N value) { super(new ComponentValue<>(type, value)); }
        public OperationType type() { return OperationType.ADD; }

        @SuppressWarnings("unchecked")
        public N add(N a, N b) {
            if (a instanceof Integer) return (N) Integer.valueOf(a.intValue() + b.intValue());
            if (a instanceof Long) return (N) Long.valueOf(a.longValue() + b.longValue());
            if (a instanceof Short) return (N) Short.valueOf((short) (a.shortValue() + b.shortValue()));
            if (a instanceof Float) return (N) Float.valueOf(a.floatValue() + b.floatValue());
            if (a instanceof Double) return (N) Double.valueOf(a.doubleValue() + b.doubleValue());
            throw new IllegalArgumentException("Invalid numeric component " + componentInfo.type());
        }

        @Override
        @SuppressWarnings("unchecked")
        public ItemStack modifyComponent(ItemStack stack) {
            if (componentInfo.type().toString().equals("minecraft:max_damage")) {
                int base = stack.hasTag() && stack.getTag().contains("AetherMaxDamage") ? stack.getTag().getInt("AetherMaxDamage") : stack.getMaxDamage();
                stack.getOrCreateTag().putInt("AetherMaxDamage", base + componentInfo.value().intValue());
            } else {
                var values = ItemComponentsCompat.read(stack);
                String name = componentInfo.type().toString();
                if (!(values.get(name) instanceof net.minecraft.nbt.NumericTag number)) throw new IllegalArgumentException(name);
                var json = new JsonObject();
                json.addProperty(name, add((N) number.getAsNumber(), componentInfo.value()));
                stack.getOrCreateTag().merge(ItemComponentsCompat.toTag(json));
            }
            return stack;
        }
    }

    public static class Set<V> extends ComponentOperation<V> {
        public static final Codec<Set> CODEC = COMPONENT_CODEC.xmap(c -> new Set<>(c.type(), c.value()),
                op -> new ComponentValue<>(op.componentInfo.type(), op.serialized));
        public static final StreamCodec<FriendlyByteBuf, Set> STREAM_CODEC = CompatCodecs.fromCodec(CODEC);

        private final JsonElement serialized;

        public Set(AetherIIItemData.ComponentKey<V> type, V value) {
            super(new ComponentValue<>(type.id(), value));
            serialized = CompatCodecs.require(type.codec().encodeStart(JsonOps.INSTANCE, value));
        }

        public Set(ResourceLocation type, V value) {
            super(new ComponentValue<>(type, value));
            if (value instanceof JsonElement json) serialized = json;
            else if (value instanceof net.minecraft.world.item.Rarity rarity) {
                serialized = new com.google.gson.JsonPrimitive(rarity == com.aetherteam.aetherii.AetherIIEnumExtensions.UPGRADED
                        ? "aether_ii:upgraded" : rarity.name().toLowerCase(Locale.ROOT));
            } else if (value instanceof com.aetherteam.aetherii.item.ItemAttributeModifiers modifiers) {
                var entries = new com.google.gson.JsonArray();
                for (var entry : modifiers.modifiers()) {
                    var obj = new JsonObject();
                    obj.addProperty("type", BuiltInRegistries.ATTRIBUTE.getKey(entry.attribute()).toString());
                    obj.addProperty("slot", entry.slot().name().toLowerCase(Locale.ROOT));
                    obj.addProperty("amount", entry.modifier().getAmount());
                    obj.addProperty("id", entry.modifier().getName());
                    obj.addProperty("operation", switch (entry.modifier().getOperation()) {
                        case ADDITION -> "add_value";
                        case MULTIPLY_BASE -> "add_multiplied_base";
                        case MULTIPLY_TOTAL -> "add_multiplied_total";
                    });
                    obj.addProperty("uuid", entry.modifier().getId().toString());
                    entries.add(obj);
                }
                serialized = entries;
            } else throw new IllegalArgumentException("Unknown component " + type);
        }
        public OperationType type() { return OperationType.SET; }

        @Override
        public ItemStack modifyComponent(ItemStack stack) {
            String key = componentInfo.type().toString();
            JsonElement value = serialized;
            switch (key) {
                case "minecraft:max_damage" -> stack.getOrCreateTag().putInt("AetherMaxDamage", value.getAsInt());
                case "minecraft:rarity" -> {
                    String name = value.getAsString();
                    stack.getOrCreateTag().putString("AetherRarity", name.equals("aether_ii:upgraded")
                            ? com.aetherteam.aetherii.AetherIIEnumExtensions.UPGRADED.name() : ResourceLocation.parse(name).getPath().toUpperCase(Locale.ROOT));
                }
                case "aether_ii:reinforcement_tier" -> AetherIIItemData.set(stack, ItemDefaults.REINFORCEMENT_TIER,
                        CompatCodecs.require(ReinforcementTier.CODEC.parse(JsonOps.INSTANCE, value)));
                case "aether_ii:charms" -> {
                    var holders = new java.util.ArrayList<Charms.CharmHolder>();
                    for (var raw : value.getAsJsonObject().getAsJsonArray("holders")) {
                        var holder = raw.getAsJsonObject();
                        var item = holder.getAsJsonObject("stack");
                        holders.add(new Charms.CharmHolder(
                                CompatCodecs.require(Charms.Type.CODEC.parse(JsonOps.INSTANCE, holder.get("type"))),
                                CompatCodecs.require(Charms.Tier.CODEC.parse(JsonOps.INSTANCE, holder.get("tier"))),
                                item.has("id") ? CompatCodecs.require(Cost.STACK.parse(JsonOps.INSTANCE, item)) : ItemStack.EMPTY));
                    }
                    AetherIIItemData.set(stack, ItemDefaults.CHARMS, new Charms(holders));
                }
                case "minecraft:tool" -> stack.getOrCreateTag().put("AetherTool", JsonOps.INSTANCE.convertTo(net.minecraft.nbt.NbtOps.INSTANCE, value));
                default -> {
                    JsonObject data = new JsonObject();
                    data.add(key, value);
                    var tag = ItemComponentsCompat.toTag(data);
                    var ids = new java.util.HashMap<String, java.util.UUID>();
                    if (key.equals("minecraft:attribute_modifiers") && value.isJsonArray()) {
                        for (var raw : value.getAsJsonArray()) {
                            var obj = raw.getAsJsonObject();
                            var id = obj.get("id").getAsString();
                            ids.put(id, obj.has("uuid") ? java.util.UUID.fromString(obj.get("uuid").getAsString())
                                    : com.aetherteam.aetherii.item.ItemAttributeModifiers.id(ResourceLocation.parse(id)));
                        }
                    }
                    for (var modifier : tag.getList("AttributeModifiers", 10)) {
                        var entry = (net.minecraft.nbt.CompoundTag) modifier;
                        var name = entry.getString("Name");
                        if (ids.containsKey(name)) entry.putUUID("UUID", ids.get(name));
                        switch (name) {
                            case "minecraft:base_attack_damage" -> entry.putUUID("UUID", java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"));
                            case "minecraft:base_attack_speed" -> entry.putUUID("UUID", java.util.UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3"));
                        }
                    }
                    stack.getOrCreateTag().merge(tag);
                }
            }
            return stack;
        }
    }

    public static net.minecraft.nbt.CompoundTag rule(ItemStack stack, net.minecraft.world.level.block.state.BlockState state, String property) {
        var tool = stack.getTagElement("AetherTool");
        if (tool == null) return null;
        for (var raw : tool.getList("rules", 10)) {
            var rule = (net.minecraft.nbt.CompoundTag) raw;
            if (!rule.contains(property)) continue;
            String blocks = rule.getString("blocks");
            if (blocks.startsWith("#")) {
                var id = ResourceLocation.parse(blocks.substring(1));
                if (state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, id))) return rule;
                if (id.getPath().startsWith("incorrect_for_")) {
                    var tier = switch (id.getPath()) {
                        case "incorrect_for_stone_tool" -> net.minecraft.world.item.Tiers.STONE;
                        case "incorrect_for_iron_tool" -> net.minecraft.world.item.Tiers.IRON;
                        case "incorrect_for_diamond_tool" -> net.minecraft.world.item.Tiers.DIAMOND;
                        case "incorrect_for_netherite_tool" -> net.minecraft.world.item.Tiers.NETHERITE;
                        default -> null;
                    };
                    if (tier != null && !net.minecraftforge.common.TierSortingRegistry.isCorrectTierForDrops(tier, state)) return rule;
                }
            } else if (BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(blocks)) return rule;
        }
        return null;
    }
}
