package com.aetherteam.aetherii.item.equipment.weapons;

import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import net.minecraft.world.entity.LivingEntity;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.item.equipment.AetherIINeoItemAbilities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import com.aetherteam.aetherii.item.ItemAttributeModifiers.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.ToolAction;
import java.util.List;

public class TieredShortswordItem extends net.minecraft.world.item.TieredItem {
    public static final ResourceLocation BASE_SWEEP_RANGE_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "base_sweep_range");

    public TieredShortswordItem(Tier tier, Item.Properties properties) {
        super(tier, properties);
        this.attributes = ItemAttributeModifiers.take(properties);
    }

    public static Item.Properties applyWeaponProperties(Item.Properties properties, Tier toolMaterial, float damage, float speed, List<ItemAttributeModifiers.Entry> specialDamage) {
        return applyWeaponProperties(properties, toolMaterial, damage, speed, () -> specialDamage);
    }

    public static Item.Properties applyWeaponProperties(Item.Properties properties, Tier toolMaterial, float damage, float speed, java.util.function.Supplier<List<ItemAttributeModifiers.Entry>> specialDamage) {
        return ItemAttributeModifiers.apply(properties, () -> createAttributes(toolMaterial, damage, speed, specialDamage.get()));
    }

    public static ItemAttributeModifiers createAttributes(Tier toolMaterial, int attackDamage, float attackSpeed) {
        return createAttributes(toolMaterial, (float) attackDamage, attackSpeed);
    }

    public static ItemAttributeModifiers createAttributes(Tier toolMaterial, float attackDamage, float attackSpeed) {
        return createAttributes(toolMaterial, attackDamage, attackSpeed, List.of());
    }

    public static ItemAttributeModifiers createAttributes(Tier toolMaterial, float attackDamage, float attackSpeed, List<ItemAttributeModifiers.Entry> specialDamage) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : specialDamage) {
            builder.add(entry.attribute(), entry.modifier(), entry.slot());
        }
        return builder
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"), "Weapon modifier", attackDamage + toolMaterial.getAttackDamageBonus(), AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(java.util.UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3"), "Weapon modifier", attackSpeed, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .add(AetherIIAttributes.SWEEP_RANGE.get(), ItemAttributeModifiers.modifier(BASE_SWEEP_RANGE_ID, 2.0, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, owner -> owner.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        return true;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction itemAbility) {
        return AetherIINeoItemAbilities.DEFAULT_SHORTSWORD_ACTIONS.contains(itemAbility);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    private final java.util.function.Supplier<ItemAttributeModifiers> attributes;

    @Override
    public com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier> getDefaultAttributeModifiers(net.minecraft.world.entity.EquipmentSlot slot) {
        return this.attributes.get().forSlot(slot);
    }

    @Override
    public boolean mineBlock(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, LivingEntity user) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0) {
            stack.hurtAndBreak(2, user, owner -> owner.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        }
        return true;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
        if (state.is(Blocks.COBWEB)) return 15;
        if (state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, new ResourceLocation("sword_instantly_mines")))) return Float.MAX_VALUE;
        return state.is(BlockTags.SWORD_EFFICIENT) ? 1.5F : 1;
    }

    @Override
    public boolean isCorrectToolForDrops(net.minecraft.world.level.block.state.BlockState state) {
        return state.is(Blocks.COBWEB);
    }
}
