package com.aetherteam.aetherii.client;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.client.model.Model;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.aetherteam.aetherii.client.AetherIIColorResolvers.ARGB;
import java.util.Map;
import com.google.gson.JsonObject;
import com.aetherteam.aetherii.item.components.*;
import com.aetherteam.aetherii.blockentity.MuralSection;
import com.aetherteam.aetherii.entity.passive.Moa;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData;
import com.aetherteam.aetherii.compat.forge.AetherIIItemData.ComponentKey;

import com.aetherteam.aetherii.client.renderer.item.model.ItemSpecialRenderer;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.item.ItemDefaults;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.*;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class AetherIIClientExtensions {
    private record EquipmentLayer(String texture, boolean dyeable, int color) {}
    private static volatile Map<String, Map<String, EquipmentLayer>> equipment = Map.of();

    public static void loadEquipment(Map<String, JsonObject> assets) {
        var result = new java.util.HashMap<String, Map<String, EquipmentLayer>>();
        assets.forEach((id, json) -> {
            var layers = new java.util.HashMap<String, EquipmentLayer>();
            json.getAsJsonObject("layers").entrySet().forEach(entry -> {
                var layer = entry.getValue().getAsJsonArray().get(0).getAsJsonObject();
                var texture = ResourceLocation.parse(layer.get("texture").getAsString());
                var dye = layer.getAsJsonObject("dyeable");
                String path = texture.withPath(name -> "textures/entity/equipment/" + entry.getKey() + "/" + name + ".png").toString();
                layers.put(entry.getKey(), new EquipmentLayer(path, dye != null,
                        dye != null && dye.has("color_when_undyed") ? dye.get("color_when_undyed").getAsInt() : -1));
            });
            result.put(id, Map.copyOf(layers));
        });
        equipment = Map.copyOf(result);
    }

    private static EquipmentLayer layer(ItemStack stack, EquipmentSlot slot, boolean baby) {
        if (!(stack.getItem() instanceof ArmorItem item)) return null;
        var layers = equipment.get(item.getMaterial().getName());
        if (layers == null) return null;
        if (slot == EquipmentSlot.LEGS) return layers.get("humanoid_leggings");
        return baby ? layers.getOrDefault("humanoid_baby", layers.get("humanoid")) : layers.get("humanoid");
    }

    @Nullable
    public static String armorTexture(ItemStack stack, EquipmentSlot slot, boolean baby) {
        var layer = layer(stack, slot, baby);
        return layer == null ? null : layer.texture();
    }

    private record DyedEquipment(int fallback) implements IClientItemExtensions {
        @Override
        public Model getGenericArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            var layer = layer(stack, slot, wearer.isBaby());
            if (layer != null && !layer.dyeable()) return original;
            int color = dye(stack, fallback != 0 || layer == null ? fallback : layer.color());
            return new Model(original::renderType) {
                private boolean base = true;

                @Override
                public void renderToBuffer(PoseStack pose, VertexConsumer vertices, int light, int overlay,
                                           float r, float g, float b, float a) {
                    // 首次绘制护甲本体，后续纹饰和附魔光效沿用各自的颜色。
                    if (base) {
                        r *= ARGB.redFloat(color);
                        g *= ARGB.greenFloat(color);
                        b *= ARGB.blueFloat(color);
                        base = false;
                    }
                    original.renderToBuffer(pose, vertices, light, overlay, r, g, b, a);
                }
            };
        }
    }

    public static final IClientItemExtensions BEAST_PELT = new DyedEquipment(0xFFCFEEF9);
    public static final IClientItemExtensions BURRUKAI_PLATE = new DyedEquipment(0xFF619CC0);
    public static final IClientItemExtensions MOA_SADDLE = new DyedEquipment(0xFF7D8BA3);

    public static int dye(ItemStack stack, int fallback) {
        var display = stack.getTagElement("display");
        return display != null && display.contains("color", 99) ? display.getInt("color") : fallback;
    }

    public static int defaultDye(ItemStack stack) {
        var extension = IClientItemExtensions.of(stack);
        int fallback = extension instanceof DyedEquipment dyed ? dyed.fallback() : -1;
        return dye(stack, fallback);
    }

    public static final IClientItemExtensions THROWABLE = new IClientItemExtensions() {
        @Nullable
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
            if (entityLiving.getUsedItemHand() == hand && entityLiving.getItemInHand(hand).is(itemStack.getItem()) && entityLiving.isUsingItem()) {
                return HumanoidModel.ArmPose.THROW_SPEAR;
            }
            return IClientItemExtensions.super.getArmPose(entityLiving, hand, itemStack);
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
            if (player.isUsingItem()) {
                int i = arm == HumanoidArm.RIGHT ? 1 : -1;
                poseStack.translate((float)i * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

                boolean flag3 = arm == HumanoidArm.RIGHT;
                int k = flag3 ? 1 : -1;

                poseStack.translate((float)k * -0.2385682F, 0.28344387F, 0.15731531F);
                poseStack.mulPose(Axis.YP.rotationDegrees((float)k * 35.3F));
                poseStack.mulPose(Axis.ZP.rotationDegrees((float)k * -9.785F));
                float f8 = (float)itemInHand.getUseDuration() - ((float)player.getUseItemRemainingTicks() - partialTick + 1.0F);
                float f12 = f8 / 20.0F;
                f12 = (f12 * f12 + f12 * 2.0F) / 3.0F;
                if (f12 > 1.0F) {
                    f12 = 1.0F;
                }

                if (f12 > 0.1F) {
                    float f15 = Mth.sin((f8 - 0.1F) * 1.25F);
                    float f18 = f12 - 0.1F;
                    float f20 = f15 * f18;
                    poseStack.translate(f20 * 0.0F, f20 * 0.004F, f20 * 0.0F);
                }

                poseStack.translate(f12 * 0.0F, f12 * 0.0F, f12 * 0.04F);
                poseStack.mulPose(Axis.YN.rotationDegrees((float)k * 45.0F));
                return true;
            }
            return false;
        }
    };

    public static final IClientItemExtensions DART_SHOOTER = new IClientItemExtensions() {
        @Nullable
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
            if (entityLiving.getUsedItemHand() == hand && entityLiving.getItemInHand(hand).is(itemStack.getItem()) && entityLiving.isUsingItem()) {
                return AetherIIArmPoses.DART_SHOOTER;
            }
            return IClientItemExtensions.super.getArmPose(entityLiving, hand, itemStack);
        }
    };

    public static final IClientItemExtensions GLIDER = new IClientItemExtensions() {
        @Nullable
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
            if (entityLiving.getUsedItemHand() == hand && entityLiving.getItemInHand(hand).is(itemStack.getItem()) && entityLiving.isUsingItem()) {
                return AetherIIArmPoses.GLIDING;
            }
            return IClientItemExtensions.super.getArmPose(entityLiving, hand, itemStack);
        }
    };

    public static final IClientBlockExtensions UNSTABLE_BLOCK = new IClientBlockExtensions() {

        @Override
        public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
            VoxelShape voxelshape = state.getShape(level, pos);
            voxelshape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
                double d1 = Math.min(1.0F, maxX - minX);
                double d2 = Math.min(1.0F, maxY - minY);
                double d3 = Math.min(1.0F, maxZ - minZ);
                int i = Math.max(2, Mth.ceil(d1 / (double) 0.25F));
                int j = Math.max(2, Mth.ceil(d2 / (double) 0.25F));
                int k = Math.max(2, Mth.ceil(d3 / (double) 0.25F));

                for (int l = 0; l < i; ++l) {
                    for (int i1 = 0; i1 < j; ++i1) {
                        for (int j1 = 0; j1 < k; ++j1) {
                            double d4 = ((double)l + (double)0.5F) / (double)i;
                            double d5 = ((double)i1 + (double)0.5F) / (double)j;
                            double d6 = ((double)j1 + (double)0.5F) / (double)k;
                            double d7 = d4 * d1 + minX;
                            double d8 = d5 * d2 + minY;
                            double d9 = d6 * d3 + minZ;
                            if (level.getRandom().nextInt(5) == 0) {
                                manager.add((new TerrainParticle((ClientLevel) level, (double) pos.getX() + d7, (double) pos.getY() + d8, (double) pos.getZ() + d9, d4 - (double) 0.5F, d5 - (double) 0.5F, d6 - (double) 0.5F, state, pos)).updateSprite(state, pos));
                            }
                        }
                    }
                }
            });
            return true;
        }
    };

    public static final IClientFluidTypeExtensions ALKAHEST_FLUID = new IClientFluidTypeExtensions() {
        @Override
        public ResourceLocation getStillTexture() {
            return ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "fluid/alkahest_still");
        }

        @Override
        public ResourceLocation getFlowingTexture() {
            return ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "fluid/alkahest_flow");
        }

        @Override
        public ResourceLocation getOverlayTexture() {
            return ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "fluid/alkahest_overlay");
        }

        @Override
        public ResourceLocation getRenderOverlayTexture(Minecraft mc) {
            return ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "textures/misc/alkahest.png");
        }

        @Override
        public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
            return new Vector3f(170 / 255.0F, 226 / 255.0F, 149 / 255.0F);
        }

        @Override
        public void modifyFogRender(Camera camera, net.minecraft.client.renderer.FogRenderer.FogMode mode, float renderDistance, float partialTick, float start, float end, com.mojang.blaze3d.shaders.FogShape shape) {
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(0F);
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(12F);
        }
    };

    public static final IClientMobEffectExtensions HIDE_EFFECT = new IClientMobEffectExtensions() {
        @Override
        public boolean isVisibleInInventory(MobEffectInstance instance) {
            return false;
        }

        @Override
        public boolean isVisibleInGui(MobEffectInstance instance) {
            return false;
        }
    };

    private static ItemSpecialRenderer renderer;
    public static final IClientItemExtensions SPECIAL = new IClientItemExtensions() {
        @Override
        public ItemSpecialRenderer getCustomRenderer() {
            if (renderer == null) renderer = new ItemSpecialRenderer(Minecraft.getInstance());
            return renderer;
        }
    };

    public static void clearModels() {
        renderer = null;
    }

    // 构造物品时注册表尚未绑定，按注册路径选取扩展。
    public static void initializeItem(String path, java.util.function.Consumer<IClientItemExtensions> consumer) {
        IClientItemExtensions extension = switch (path) {
            case "abandoned_bag",
                "alkahest_purifier",
                "arkenium_shield",
                "beast_pelt_bundle",
                "black_skyroot_bed",
                "blue_skyroot_bed",
                "boss_doorway_block",
                "brexallen_vase",
                "brown_skyroot_bed",
                "burrukai_plate_shield",
                "cyan_skyroot_bed",
                "fungal_cache",
                "gravitite_shield",
                "gray_skyroot_bed",
                "green_skyroot_bed",
                "hammer_of_demolition",
                "holystone_vase",
                "light_blue_skyroot_bed",
                "light_gray_skyroot_bed",
                "lime_skyroot_bed",
                "locked_block",
                "magenta_skyroot_bed",
                "moa_egg",
                "mural_item",
                "music_player",
                "orange_skyroot_bed",
                "pink_skyroot_bed",
                "purple_skyroot_bed",
                "red_skyroot_bed",
                "sage_chest",
                "sentry_crate",
                "sentry_spawner",
                "skyroot_bed",
                "skyroot_chest",
                "skyroot_shield",
                "treasure_doorway_block",
                "veradexian_vase",
                "white_skyroot_bed",
                "yellow_skyroot_bed",
                "zanite_shield" -> SPECIAL;
            case "beast_pelt_helmet", "beast_pelt_chestplate", "beast_pelt_leggings", "beast_pelt_boots", "beast_pelt_gloves" -> BEAST_PELT;
            case "burrukai_plate_helmet", "burrukai_plate_chestplate", "burrukai_plate_leggings", "burrukai_plate_boots", "burrukai_plate_gloves" -> BURRUKAI_PLATE;
            case "moa_saddle" -> MOA_SADDLE;
            case "holystone_rock", "prismallard_egg", "skyroot_pinecone", "arctic_snowball", "lasso" -> THROWABLE;
            case "dart_shooter" -> DART_SHOOTER;
            case "cold_aercloud_glider", "golden_aercloud_glider", "blue_aercloud_glider", "purple_aercloud_glider" -> GLIDER;
            default -> null;
        };
        if (extension != null) consumer.accept(extension);
    }

    public static boolean playBreakSound(BlockState state, Level level, BlockPos pos) {
        return IClientBlockExtensions.of(state.getBlock()) != UNSTABLE_BLOCK || !level.getBlockState(pos.above()).isAir();
    }

    public static final class ClientComponents {
        public static final ComponentKey<ArmorSet> ARMOR_SET = ItemDefaults.ARMOR_SET;
        public static final ComponentKey<ArmorStyle> ARMOR_STYLE = ItemDefaults.ARMOR_STYLE;
        public static final ComponentKey<Moa.FeatherColor> FEATHER_COLOR = ItemDefaults.FEATHER_COLOR;
        public static final ComponentKey<MoaEggType> MOA_EGG_TYPE = ItemDefaults.MOA_EGG_TYPE;
        public static final ComponentKey<MuralSection> MURAL_SECTION = ItemDefaults.MURAL_SECTION;
        public static final ComponentKey<StoredMusic> STORED_MUSIC = ItemDefaults.STORED_MUSIC;
        public static final ComponentKey<BuildupContents> BUILDUP_CONTENTS = ItemDefaults.BUILDUP_CONTENTS;
        public static final ComponentKey<ReinforcementTier> REINFORCEMENT_TIER = ItemDefaults.REINFORCEMENT_TIER;
        public static final ComponentKey<BlockState> BLOCK_STATE = AetherIIDataComponents.BLOCK_STATE;
        public static final ComponentKey<net.minecraft.nbt.CompoundTag> COMPANION_NBT = AetherIIDataComponents.COMPANION_NBT;
        public static final ComponentKey<java.util.UUID> COMPANION_UUID = AetherIIDataComponents.COMPANION_UUID;
        public static final ComponentKey<Integer> HEALING_STONE_CHARGES = AetherIIDataComponents.HEALING_STONE_CHARGES;
        public static final ComponentKey<Integer> DARTS_LOADED = AetherIIDataComponents.DARTS_LOADED;

        public static boolean has(ItemStack stack, ComponentKey<?> key) {
            return ItemDefaults.has(stack, key);
        }

        public static <T> T get(ItemStack stack, ComponentKey<T> key) {
            var level = Minecraft.getInstance().level;
            return level == null || !AetherIIItemData.has(stack, key) ? ItemDefaults.get(stack, key)
                    : AetherIIItemData.get(stack, key, level.registryAccess());
        }
    }

    public static void initializeBlock(String path, java.util.function.Consumer<IClientBlockExtensions> consumer) {
        switch (path) {
            case "unstable_holystone", "unstable_undershale", "fragile_arctic_ice", "unstable_guardian_roots" ->
                    consumer.accept(UNSTABLE_BLOCK);
        }
    }

    public static void initializeFluid(String path, java.util.function.Consumer<IClientFluidTypeExtensions> consumer) {
        if (path.equals("alkahest")) consumer.accept(ALKAHEST_FLUID);
    }

    public static void initializeEffect(String path, java.util.function.Consumer<IClientMobEffectExtensions> consumer) {
        switch (path) {
            case "natural_camouflage", "electric_shock", "carrion_trap", "gravitational_pull", "healing_overflow" ->
                    consumer.accept(HIDE_EFFECT);
        }
    }
}
