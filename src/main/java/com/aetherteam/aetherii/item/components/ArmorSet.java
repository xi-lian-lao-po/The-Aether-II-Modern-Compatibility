package com.aetherteam.aetherii.item.components;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.AttributeMapAccessor;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import java.util.Map;

public record ArmorSet(TagKey<Item> armor) {
    public static final Codec<ArmorSet> CODEC = RecordCodecBuilder.create((builder) -> builder.group(
            TagKey.codec(Registries.ITEM).fieldOf("armor").forGetter(ArmorSet::armor)
    ).apply(builder, ArmorSet::new));
    public static final StreamCodec<FriendlyByteBuf, ArmorSet> STREAM_CODEC = com.aetherteam.aetherii.compat.forge.CompatCodecs.fromCodec(CODEC);

    public static void addAbilityAttributeTooltip(ItemStack itemStack, List<Component> tooltipLines, net.minecraftforge.event.entity.player.ItemTooltipEvent context) {
        ArmorSet armorSet = ItemDefaults.get(itemStack, ItemDefaults.ARMOR_SET);
        if (armorSet != null) {
            Player player = context.getEntity();
            if (player != null && EquipmentUtil.getEquipment(player).stream().map(ItemStack::getItem).toList().contains(itemStack.getItem())) {
                for (Map.Entry<Attribute, AttributeInstance> entry : ((AttributeMapAccessor) player.getAttributes()).aether_ii$getAttributes().entrySet()) {
                    for (AttributeModifier modifier : entry.getValue().getModifiers()) {
                        if (modifier.getName().startsWith("aether_ii:armor_set.ability.") && modifier.getName().contains(armorSet.armor().location().getPath().substring(armorSet.armor().location().getPath().lastIndexOf('/') + 1))) {
                            tooltipLines.add(net.minecraft.network.chat.Component.translatable(
                            "attribute.modifier." + (modifier.getAmount() < 0 ? "take." : "plus.") + modifier.getOperation().toValue(),
                            ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(Math.abs(modifier.getAmount()) * (modifier.getOperation() == AttributeModifier.Operation.ADDITION ? 1 : 100)),
                            net.minecraft.network.chat.Component.translatable(entry.getKey().getDescriptionId()))
                            .withStyle(modifier.getAmount() < 0 ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.BLUE));
                        }
                    }
                }
            }
        }
    }
}
