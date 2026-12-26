package com.aetherteam.aetherii.item.equipment.weapons.zanite;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.AetherIIStats;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import com.aetherteam.aetherii.item.equipment.ZaniteBuff;
import com.aetherteam.aetherii.item.equipment.weapons.TieredCrossbowItem;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.AbstractArrowAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import com.aetherteam.aetherii.item.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

public class ZaniteCrossbowItem extends TieredCrossbowItem implements ZaniteBuff {
    public ZaniteCrossbowItem(Properties properties) {
        super(AetherIIToolMaterials.ZANITE, ItemAttributeModifiers.apply(properties, () -> new ItemAttributeModifiers(AetherIIStats.ZANITE_CROSSBOW, true)));
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) { // 待确认是否加入物品提示
        Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, isCrit);
        if (AetherIIAttachments.get(shooter, AetherIIDataAttachments.ABILITY_BEHAVIOR).isCrossbowSpecial()) {
            if (projectile instanceof AbstractArrow arrow) {
                arrow.setBaseDamage(this.calculateZaniteBuff(weapon, ((AbstractArrowAccessor) arrow).aether$getBaseDamage()));
            }
        }
        return projectile;
    }
}
