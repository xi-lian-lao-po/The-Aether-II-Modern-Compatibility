package com.aetherteam.aetherii.item.equipment.weapons.zanite;

import com.aetherteam.aetherii.AetherIIStats;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import com.aetherteam.aetherii.item.equipment.weapons.TieredHammerItem;
import com.aetherteam.aetherii.item.equipment.weapons.abilities.ZaniteWeapon;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class ZaniteHammerItem extends TieredHammerItem implements ZaniteWeapon {
    public ZaniteHammerItem(Properties properties) {
        super(AetherIIToolMaterials.ZANITE, applyWeaponProperties(properties, AetherIIToolMaterials.ZANITE, 3, -2.4F, () -> AetherIIStats.ZANITE_HAMMER));
    }

    @Override
    public Attribute getDamageType() {
        return AetherIIAttributes.IMPACT_DAMAGE.get();
    }
}
