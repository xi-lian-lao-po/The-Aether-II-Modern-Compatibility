package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import javax.annotation.Nullable;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.Mural;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class AetherIIMurals {
    public static final DeferredRegister<Mural> MURALS = RegistryCompat.create(AetherIIRegistries.MURAL);
    public static final java.util.function.Supplier<net.minecraftforge.registries.IForgeRegistry<Mural>> MURALS_REGISTRY = MURALS.makeRegistry(() -> new net.minecraftforge.registries.RegistryBuilder<Mural>().hasTags());

    public static final RegistryObject<Mural> TEST = register("test", 2, 2, "test_mural");
    public static final RegistryObject<Mural> LARGE_TEST = register("large_test", 3, 2, "large_test_mural");
    public static final RegistryObject<Mural> GIANT_TEST = register("giant_test", 4, 4, "giant_test_mural");

    private static RegistryObject<Mural> register(String name, int width, int height, String assetId) {
        return register(name, width, height, assetId, Component.translatable(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name).toLanguageKey("mural", "title")).withStyle(ChatFormatting.YELLOW));
    }

    private static RegistryObject<Mural> register(String name, int width, int height, String assetId, @Nullable Component title) {
        var mural = new Mural(width, height, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, assetId), title);
        var holder = MURALS.register(name, () -> mural);
        return holder;
    }
}
