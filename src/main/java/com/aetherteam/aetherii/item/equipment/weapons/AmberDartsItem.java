package com.aetherteam.aetherii.item.equipment.weapons;

import com.aetherteam.aetherii.item.ItemDefaults;
import com.aetherteam.aetherii.entity.projectile.AmberDart;
import com.aetherteam.aetherii.item.components.BuildupContents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class AmberDartsItem extends ArrowItem {
    public static final int FULL_AMOUNT = 32;

    public AmberDartsItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity shooter) {
        var weapon = shooter.getMainHandItem();
        if (!(weapon.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem)) weapon = shooter.getOffhandItem();
        return createArrow(level, stack, shooter, weapon);
    }

    public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity shooter, @Nullable ItemStack weaponStack) {
        return new AmberDart(level, shooter, stack.copyWithCount(1), weaponStack);
    }

    @Override
    public Component getName(ItemStack stack) {
        BuildupContents contents = ItemDefaults.get(stack, ItemDefaults.BUILDUP_CONTENTS.get());
        return contents != null ? contents.getName(this.getDescriptionId() + ".effect.") : super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, java.util.List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        BuildupContents contents = ItemDefaults.get(stack, ItemDefaults.BUILDUP_CONTENTS.get());
        if (contents != null) {
            contents.addToTooltip(context, tooltipComponents::add, tooltipFlag);
        }
    }
}
