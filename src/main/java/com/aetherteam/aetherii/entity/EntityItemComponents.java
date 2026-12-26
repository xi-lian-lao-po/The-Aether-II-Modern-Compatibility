package com.aetherteam.aetherii.entity;

import com.aetherteam.aetherii.compat.forge.AetherIIItemData.ComponentKey;
import com.aetherteam.aetherii.entity.passive.Moa;
import com.aetherteam.aetherii.item.components.*;

import java.util.List;

public final class EntityItemComponents {
    private EntityItemComponents() {}

    public static final ComponentKey<Moa.FeatherColor> FEATHER_COLOR = AetherIIDataComponents.FEATHER_COLOR.bind(Moa.FeatherColor.CODEC);
    public static final ComponentKey<MoaEggType> MOA_EGG_TYPE = AetherIIDataComponents.MOA_EGG_TYPE.bind(MoaEggType.CODEC);
    public static final ComponentKey<MoaVariant> MOA_VARIANT = AetherIIDataComponents.MOA_VARIANT.bind(MoaVariant.CODEC);
    public static final ComponentKey<BuildupContents> BUILDUP_CONTENTS = AetherIIDataComponents.BUILDUP_CONTENTS.bind(BuildupContents.CODEC);
    public static final ComponentKey<List<GuidebookEntryData>> GUIDEBOOK_ENTRY_DATA = AetherIIDataComponents.GUIDEBOOK_ENTRY_DATA.bind(GuidebookEntryData.CODEC.listOf());
}
