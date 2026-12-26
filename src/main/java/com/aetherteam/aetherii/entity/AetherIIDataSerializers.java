package com.aetherteam.aetherii.entity;

import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import com.aetherteam.aetherii.entity.monster.BladeshroomHunter;
import com.aetherteam.aetherii.entity.passive.Kirrid;
import com.aetherteam.aetherii.entity.passive.Sheepuff;
import com.aetherteam.aetherii.entity.variant.GlitterwingVariant;
import com.aetherteam.aetherii.entity.variant.ShroudwingVariant;
import com.aetherteam.aetherii.entity.variant.SkyrootLizardVariant;
import com.aetherteam.aetherii.entity.vehicle.CloudSkiff;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Objects;
import java.util.Optional;

public class AetherIIDataSerializers {
    public static final DeferredRegister<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = RegistryCompat.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS);

    public static final RegistryObject<EntityDataSerializer<Sheepuff.SheepuffColor>> SHEEPUFF_COLOR = ENTITY_DATA_SERIALIZERS.register("sheepuff_color", () -> EntityDataSerializer.simple(Sheepuff.SheepuffColor.STREAM_CODEC::encode, Sheepuff.SheepuffColor.STREAM_CODEC::decode));
    public static final RegistryObject<EntityDataSerializer<Optional<Kirrid.KirridColor>>> OPTIONAL_KIRRID_COLOR = ENTITY_DATA_SERIALIZERS.register("optional_kirrid_color", () -> EntityDataSerializer.optional(Kirrid.KirridColor.STREAM_CODEC::encode, Kirrid.KirridColor.STREAM_CODEC::decode));
    public static final RegistryObject<EntityDataSerializer<Holder<SkyrootLizardVariant>>> SKYROOT_LIZARD_VARIANT = ENTITY_DATA_SERIALIZERS.register("skyroot_lizard_variant", () -> EntityDataSerializer.simple(SkyrootLizardVariant.STREAM_CODEC::encode, SkyrootLizardVariant.STREAM_CODEC::decode));
    public static final RegistryObject<EntityDataSerializer<Holder<GlitterwingVariant>>> GLITTERWING_VARIANT = ENTITY_DATA_SERIALIZERS.register("glitterwing_variant", () -> EntityDataSerializer.simple(GlitterwingVariant.STREAM_CODEC::encode, GlitterwingVariant.STREAM_CODEC::decode));
    public static final RegistryObject<EntityDataSerializer<Holder<ShroudwingVariant>>> SHROUDWING_VARIANT = ENTITY_DATA_SERIALIZERS.register("shroudwing_variant", () -> EntityDataSerializer.simple(ShroudwingVariant.STREAM_CODEC::encode, ShroudwingVariant.STREAM_CODEC::decode));
    public static final RegistryObject<EntityDataSerializer<BladeshroomHunter.State>> BLADESHROOM_HUNTER_STATE = ENTITY_DATA_SERIALIZERS.register("bladeshroom_hunter_state", () -> EntityDataSerializer.simple(BladeshroomHunter.State.STREAM_CODEC::encode, BladeshroomHunter.State.STREAM_CODEC::decode));
    public static final RegistryObject<EntityDataSerializer<CloudSkiff.SteeringState>> CLOUD_SKIFF_STEERING_STATE = ENTITY_DATA_SERIALIZERS.register("cloud_skiff_steering_state", () -> EntityDataSerializer.simple(CloudSkiff.SteeringState.STREAM_CODEC::encode, CloudSkiff.SteeringState.STREAM_CODEC::decode));
    public static final RegistryObject<EntityDataSerializer<CompoundTag>> COMPOUND_TAG = ENTITY_DATA_SERIALIZERS.register("compound_tag", () -> new EntityDataSerializer<CompoundTag>() {
        public void write(FriendlyByteBuf buf, CompoundTag value) { buf.writeNbt(value); }
        public CompoundTag read(FriendlyByteBuf buf) { return Objects.requireNonNull(buf.readNbt()); }
        public CompoundTag copy(CompoundTag value) { return value.copy(); }
    });
}
