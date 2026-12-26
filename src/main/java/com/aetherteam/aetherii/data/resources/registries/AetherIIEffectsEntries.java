package com.aetherteam.aetherii.data.resources.registries;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.guidebook.EffectsEntry;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import com.aetherteam.aetherii.item.AetherIIItems;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import java.util.List;
import java.util.Map;

public class AetherIIEffectsEntries {
    public static final ResourceKey<EffectsEntry> VULNERABILITY = createKey("vulnerability");
    public static final ResourceKey<EffectsEntry> WOUND = createKey("wound");
    public static final ResourceKey<EffectsEntry> STUN = createKey("stun");
    public static final ResourceKey<EffectsEntry> FRACTURE = createKey("fracture");
    public static final ResourceKey<EffectsEntry> AMBROSIUM_POISONING = createKey("ambrosium_poisoning");
    public static final ResourceKey<EffectsEntry> TOXIN = createKey("toxin");
    public static final ResourceKey<EffectsEntry> VENOM = createKey("venom");
    public static final ResourceKey<EffectsEntry> CHARGED = createKey("charged");
    public static final ResourceKey<EffectsEntry> WEBBED = createKey("webbed");
    public static final ResourceKey<EffectsEntry> IMMOLATION = createKey("immolation");
    public static final ResourceKey<EffectsEntry> FROSTBITE = createKey("frostbite");
    public static final ResourceKey<EffectsEntry> FUNGAL_ROT = createKey("fungal_rot");
    public static final ResourceKey<EffectsEntry> CRYSTALLIZED = createKey("crystallized");
    public static final ResourceKey<EffectsEntry> SATURATION_BOOST = createKey("saturation_boost");

    public static final List<Holder<MobEffect>> ENTRY_ORDER = List.of(
            AetherIIMobEffects.VULNERABILITY.getHolder().orElseThrow(),
            AetherIIMobEffects.WOUND.getHolder().orElseThrow(),
            AetherIIMobEffects.STUN.getHolder().orElseThrow(),
            AetherIIMobEffects.FRACTURE.getHolder().orElseThrow(),
            AetherIIMobEffects.AMBROSIUM_POISONING.getHolder().orElseThrow(),
            AetherIIMobEffects.TOXIN.getHolder().orElseThrow(),
            AetherIIMobEffects.VENOM.getHolder().orElseThrow(),
            AetherIIMobEffects.CHARGED.getHolder().orElseThrow(),
            AetherIIMobEffects.WEBBED.getHolder().orElseThrow(),
            AetherIIMobEffects.IMMOLATION.getHolder().orElseThrow(),
            AetherIIMobEffects.FROSTBITE.getHolder().orElseThrow(),
            AetherIIMobEffects.FUNGAL_ROT.getHolder().orElseThrow(),
            AetherIIMobEffects.CRYSTALLIZED.getHolder().orElseThrow(),
            AetherIIMobEffects.SATURATION_BOOST.getHolder().orElseThrow()
    );

    public static final Map<ResourceKey<EffectsEntry>, Holder<MobEffect>> EFFECTS = Map.ofEntries(
            Map.entry(VULNERABILITY, AetherIIMobEffects.VULNERABILITY.getHolder().orElseThrow()),
            Map.entry(WOUND, AetherIIMobEffects.WOUND.getHolder().orElseThrow()),
            Map.entry(STUN, AetherIIMobEffects.STUN.getHolder().orElseThrow()),
            Map.entry(FRACTURE, AetherIIMobEffects.FRACTURE.getHolder().orElseThrow()),
            Map.entry(AMBROSIUM_POISONING, AetherIIMobEffects.AMBROSIUM_POISONING.getHolder().orElseThrow()),
            Map.entry(TOXIN, AetherIIMobEffects.TOXIN.getHolder().orElseThrow()),
            Map.entry(VENOM, AetherIIMobEffects.VENOM.getHolder().orElseThrow()),
            Map.entry(CHARGED, AetherIIMobEffects.CHARGED.getHolder().orElseThrow()),
            Map.entry(WEBBED, AetherIIMobEffects.WEBBED.getHolder().orElseThrow()),
            Map.entry(IMMOLATION, AetherIIMobEffects.IMMOLATION.getHolder().orElseThrow()),
            Map.entry(FROSTBITE, AetherIIMobEffects.FROSTBITE.getHolder().orElseThrow()),
            Map.entry(FUNGAL_ROT, AetherIIMobEffects.FUNGAL_ROT.getHolder().orElseThrow()),
            Map.entry(CRYSTALLIZED, AetherIIMobEffects.CRYSTALLIZED.getHolder().orElseThrow()),
            Map.entry(SATURATION_BOOST, AetherIIMobEffects.SATURATION_BOOST.getHolder().orElseThrow())
    );

    public static final Map<Holder<MobEffect>, List<Holder<Item>>> ITEMS = Map.ofEntries(
            Map.entry(AetherIIMobEffects.VULNERABILITY.getHolder().orElseThrow(), List.of()),
            Map.entry(AetherIIMobEffects.WOUND.getHolder().orElseThrow(), List.of(AetherIIItems.BANDAGE.getHolder().orElseThrow())),
            Map.entry(AetherIIMobEffects.STUN.getHolder().orElseThrow(), List.of(AetherIIItems.BANDAGE.getHolder().orElseThrow())),
            Map.entry(AetherIIMobEffects.FRACTURE.getHolder().orElseThrow(), List.of(AetherIIItems.BANDAGE.getHolder().orElseThrow(), AetherIIItems.SPLINT.getHolder().orElseThrow())),
            Map.entry(AetherIIMobEffects.AMBROSIUM_POISONING.getHolder().orElseThrow(), List.of()),
            Map.entry(AetherIIMobEffects.TOXIN.getHolder().orElseThrow(), List.of(AetherIIItems.ANTITOXIN_VIAL.getHolder().orElseThrow())),
            Map.entry(AetherIIMobEffects.VENOM.getHolder().orElseThrow(), List.of(AetherIIItems.ANTIVENOM_VIAL.getHolder().orElseThrow())),
            Map.entry(AetherIIMobEffects.CHARGED.getHolder().orElseThrow(), List.of()),
            Map.entry(AetherIIMobEffects.WEBBED.getHolder().orElseThrow(), List.of()),
            Map.entry(AetherIIMobEffects.IMMOLATION.getHolder().orElseThrow(), List.of()),
            Map.entry(AetherIIMobEffects.FROSTBITE.getHolder().orElseThrow(), List.of()),
            Map.entry(AetherIIMobEffects.FUNGAL_ROT.getHolder().orElseThrow(), List.of()),
            Map.entry(AetherIIMobEffects.CRYSTALLIZED.getHolder().orElseThrow(), List.of()),
            Map.entry(AetherIIMobEffects.SATURATION_BOOST.getHolder().orElseThrow(), List.of())
    );

    private static ResourceKey<EffectsEntry> createKey(String name) {
        return ResourceKey.create(AetherIIRegistries.EFFECTS_ENTRY, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, name));
    }

    public static Registry<EffectsEntry> getRegistry(RegistryAccess registryAccess) {
        return registryAccess.registryOrThrow(AetherIIRegistries.EFFECTS_ENTRY);
    }
}
