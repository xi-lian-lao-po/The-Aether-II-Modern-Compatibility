package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import net.minecraft.resources.ResourceLocation;

public class AetherIIJukeboxSongs {
    public static final ResourceLocation ASCENDING_DAWN = create("ascending_dawn");
    public static final ResourceLocation AERWHALE = create("aerwhale");
    public static final ResourceLocation APPROACHES = create("approaches");
    public static final ResourceLocation DEMISE = create("demise");
    public static final ResourceLocation CHINCHILLA = create("chinchilla");
    public static final ResourceLocation HIGH = create("high");
    public static final ResourceLocation REVOLUTIONS = create("revolutions");

    private static ResourceLocation create(String name) {
        return com.aetherteam.aetherii.AetherII.id(name);
    }
    public static net.minecraft.world.item.RecordItem record(ResourceLocation key) {
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new ResourceLocation(key.getNamespace(), "engraved_disc_" + key.getPath()));
        return item instanceof net.minecraft.world.item.RecordItem record ? record : null;
    }
}
