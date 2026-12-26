package com.aetherteam.aetherii.item.equipment.weapons.arkenium;

import com.aetherteam.aetherii.AetherIIStats;
import com.aetherteam.aetherii.item.equipment.AetherIIToolMaterials;
import com.aetherteam.aetherii.item.equipment.weapons.TieredCrossbowItem;
import com.aetherteam.aetherii.item.ItemAttributeModifiers.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.aetherteam.aetherii.item.ItemAttributeModifiers;

public class ArkeniumCrossbowItem extends TieredCrossbowItem {
    public ArkeniumCrossbowItem(Properties properties) {
        super(AetherIIToolMaterials.ARKENIUM, ItemAttributeModifiers.apply(properties, () -> AetherIIStats.merge(ArkeniumCrossbowItem.createAttributes(), AetherIIStats.ARKENIUM_CROSSBOW)));
    }

    private static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"), "Weapon modifier", 2.0, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .build();
    }
}
