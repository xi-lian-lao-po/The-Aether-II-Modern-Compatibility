package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.Mural;
import com.aetherteam.aetherii.blockentity.MuralSection;
import com.aetherteam.aetherii.client.renderer.blockentity.SentrySpawnerRenderer;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;

import net.minecraft.client.renderer.Sheets;

import net.minecraft.client.renderer.texture.TextureAtlas;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.AtlasSet;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import net.minecraft.client.resources.model.Material;

public class AetherIIAtlases {
    public record SpriteMapper(ResourceLocation atlas, String prefix) {
        public Material apply(ResourceLocation id) {
            return new Material(atlas, id.withPrefix(prefix + "/"));
        }
    }

    public record MultiblockChestResources<T>(T single, T left, T right) {
        public <R> MultiblockChestResources<R> map(java.util.function.Function<T, R> mapper) {
            return new MultiblockChestResources<>(mapper.apply(single), mapper.apply(left), mapper.apply(right));
        }

        public T get(ChestType type) {
            return switch (type) {
                case SINGLE -> single;
                case LEFT -> left;
                case RIGHT -> right;
            };
        }
    }

    public static final SpriteMapper CHEST_MAPPER = new SpriteMapper(Sheets.CHEST_SHEET, "entity/chest");
    public static final ResourceLocation MOA_FEATHER_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "moa_feather");
    public static final ResourceLocation MOA_EYES_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "moa_eyes");
    public static final ResourceLocation MOA_KERATIN_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "moa_keratin");
    public static final ResourceLocation ARMOR_STYLES_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "armor_styles");
    public static final ResourceLocation ALKAHEST_PURIFIER_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "alkahest_purifier");
    public static final ResourceLocation SENTRY_CRATE_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "sentry_crate");
    public static final ResourceLocation SENTRY_SPAWNER_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "sentry_spawner");
    public static final ResourceLocation SAGE_CHEST_ID = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "sage_chest");

    public static final ResourceLocation MOA_FEATHER_SHEET = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/atlas/moa_feather.png");
    public static final ResourceLocation MOA_EYES_SHEET = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/atlas/moa_eyes.png");
    public static final ResourceLocation MOA_KERATIN_SHEET = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/atlas/moa_keratin.png");
    public static final ResourceLocation ARMOR_STYLES_SHEET = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/atlas/armor_styles.png");
    public static final ResourceLocation ALKAHEST_PURIFIER_SHEET = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/atlas/alkahest_purifier.png");
    public static final ResourceLocation SENTRY_CRATE_SHEET = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/atlas/sentry_crate.png");
    public static final ResourceLocation SENTRY_SPAWNER_SHEET = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/atlas/sentry_spawner.png");
    public static final ResourceLocation SAGE_CHEST_SHEET = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/atlas/sage_chest.png");

    public static final SpriteMapper ALKAHEST_PURIFIER_MAPPER = new SpriteMapper(ALKAHEST_PURIFIER_SHEET, "entity/alkahest_purifier");
    public static final SpriteMapper SENTRY_CRATE_MAPPER = new SpriteMapper(SENTRY_CRATE_SHEET, "entity/sentry_crate");
    public static final SpriteMapper SENTRY_SPAWNER_MAPPER = new SpriteMapper(SENTRY_SPAWNER_SHEET, "entity/sentry_spawner");
    public static final SpriteMapper SAGE_CHEST_MAPPER = new SpriteMapper(SAGE_CHEST_SHEET, "entity/sage_chest");
    public static final SpriteMapper MURAL_MAPPER = new SpriteMapper(TextureAtlas.LOCATION_BLOCKS, "entity/mural");

    public static final Material SKYROOT_CHEST_MATERIAL = CHEST_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "skyroot_chest"));
    public static final Material SKYROOT_CHEST_LEFT_MATERIAL = CHEST_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "skyroot_chest_left"));
    public static final Material SKYROOT_CHEST_RIGHT_MATERIAL = CHEST_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "skyroot_chest_right"));

    public static int SENTRY_CRATE_FRAMES = 4;
    public static final Multimap<ChestType, Material> SENTRY_CRATE_MATERIALS = IntStream.rangeClosed(0, (ChestType.values().length * SENTRY_CRATE_FRAMES) - 1)
            .boxed()
            .collect(Multimaps.toMultimap(
                    i -> ChestType.values()[i / SENTRY_CRATE_FRAMES],
                    i -> SENTRY_CRATE_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, ChestType.values()[i / SENTRY_CRATE_FRAMES].getSerializedName() + "/sentry_crate_" + (i % SENTRY_CRATE_FRAMES))),
                    () -> Multimaps.newMultimap(new HashMap<>(), ArrayList::new)
            ));
    public static final Material SENTRY_CRATE_SINGLE_EMISSIVE_LOCATION = AetherIIAtlases.SENTRY_CRATE_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "single/sentry_crate_emissive"));
    public static final Material SENTRY_CRATE_LEFT_EMISSIVE_LOCATION = AetherIIAtlases.SENTRY_CRATE_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "left/sentry_crate_emissive"));
    public static final Material SENTRY_CRATE_RIGHT_EMISSIVE_LOCATION = AetherIIAtlases.SENTRY_CRATE_MAPPER.apply(ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "right/sentry_crate_emissive"));
    public static final Map<MuralSection, Material> MURAL_MATERIALS = Mural.getPieces().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> MURAL_MAPPER.apply(entry.getValue())));
    public static final Map<Integer, Material> SENTRY_SPAWNER_MATERIALS = SentrySpawnerRenderer.getFrames();

    public static final MultiblockChestResources<ResourceLocation> SAGE_CHEST_RESOURCES_IDENTIFIER = AetherIIAtlases.createDefaultChestTextures("sage_chest");
    public static final MultiblockChestResources<Material> SAGE_CHEST_RESOURCES_SPRITE = SAGE_CHEST_RESOURCES_IDENTIFIER.map(SAGE_CHEST_MAPPER::apply);

    public static void registerAtlases() {
        Minecraft minecraft = Minecraft.getInstance();
        AtlasSet target = ObfuscationReflectionHelper.getPrivateValue(ModelManager.class, minecraft.getModelManager(), "f_119398_");
        Map<ResourceLocation, ResourceLocation> sheets = new HashMap<>();
        sheets.put(MOA_FEATHER_SHEET, MOA_FEATHER_ID);
        sheets.put(MOA_EYES_SHEET, MOA_EYES_ID);
        sheets.put(MOA_KERATIN_SHEET, MOA_KERATIN_ID);
        sheets.put(ARMOR_STYLES_SHEET, ARMOR_STYLES_ID);
        sheets.put(ALKAHEST_PURIFIER_SHEET, ALKAHEST_PURIFIER_ID);
        sheets.put(SENTRY_CRATE_SHEET, SENTRY_CRATE_ID);
        sheets.put(SENTRY_SPAWNER_SHEET, SENTRY_SPAWNER_ID);
        sheets.put(SAGE_CHEST_SHEET, SAGE_CHEST_ID);
        // 与原版共用缝合和上传流程，图集由模型管理器统一释放。
        Map<ResourceLocation, Object> entries = ObfuscationReflectionHelper.getPrivateValue(AtlasSet.class, target, "f_244518_");
        sheets.keySet().removeAll(entries.keySet());
        if (!sheets.isEmpty()) {
            var extra = new AtlasSet(sheets, minecraft.getTextureManager());
            Map<ResourceLocation, Object> additions = ObfuscationReflectionHelper.getPrivateValue(AtlasSet.class, extra, "f_244518_");
            entries.putAll(additions);
        }
    }

    private static MultiblockChestResources<ResourceLocation> createDefaultChestTextures(String prefix) {
        return new MultiblockChestResources(
                ResourceLocation.fromNamespaceAndPath(AetherII.MODID, prefix),
                ResourceLocation.fromNamespaceAndPath(AetherII.MODID, prefix + "_left"),
                ResourceLocation.fromNamespaceAndPath(AetherII.MODID, prefix + "_right")
        );
    }
}
