package com.aetherteam.aetherii.attachment;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.attachment.entity.DroppedItemAttachment;
import com.aetherteam.aetherii.attachment.level.AlkahestBreakageAttachment;
import com.aetherteam.aetherii.attachment.living.DamageSystemAttachment;
import com.aetherteam.aetherii.attachment.living.EffectsSystemAttachment;
import com.aetherteam.aetherii.attachment.player.*;
import com.aetherteam.aetherii.inventory.container.AccessoryContainer;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class AetherIIDataAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, AetherII.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> LOCKED_AGE = ATTACHMENTS.register("locked_age", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> AGE_PARTICLES = ATTACHMENTS.register("age_particles", () -> AttachmentType.builder(() -> 0).build());

    // 世界
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AlkahestBreakageAttachment>> ALKAHEST_BREAKAGE = ATTACHMENTS.register("alkahest_breakage", () -> AttachmentType.builder(AlkahestBreakageAttachment::new).build());

    // 实体
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> LASSO_CONNECTION = ATTACHMENTS.register("lasso_connection", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("lasso_connection").codec()).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> COMPANION = ATTACHMENTS.register("companion", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("companion").codec()).sync(ByteBufCodecs.BOOL).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<DroppedItemAttachment>> DROPPED_ITEM = ATTACHMENTS.register("dropped_item", () -> AttachmentType.builder(DroppedItemAttachment::new).serialize(DroppedItemAttachment.CODEC.codec()).build());

    // 生物
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<DamageSystemAttachment>> DAMAGE_SYSTEM = ATTACHMENTS.register("damage_system", () -> AttachmentType.serializable(DamageSystemAttachment::new).sync(DamageSystemAttachment.STREAM_CODEC).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<EffectsSystemAttachment>> EFFECTS_SYSTEM = ATTACHMENTS.register("effects_system", () -> AttachmentType.builder(EffectsSystemAttachment::new).serialize(EffectsSystemAttachment.CODEC.codec()).sync(EffectsSystemAttachment.STREAM_CODEC).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AccessoryContainer>> ACCESSORIES = ATTACHMENTS.register("accessories", () -> AttachmentType.builder(AccessoryContainer::new).serialize(AccessoryContainer.CODEC.codec()).sync(AccessoryContainer.STREAM_CODEC).copyOnDeath().build());

    // 玩家
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AetherIIPlayerAttachment>> PLAYER = ATTACHMENTS.register("player", () -> AttachmentType.builder(AetherIIPlayerAttachment::new).serialize(AetherIIPlayerAttachment.CODEC.codec()).sync(AetherIIPlayerAttachment.STREAM_CODEC).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SwetLatchAttachment>> SWET_LATCH = ATTACHMENTS.register("swet_latch", () -> AttachmentType.serializable((entity) -> new SwetLatchAttachment((Player) entity)).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AerbunnyMountAttachment>> AERBUNNY_MOUNT = ATTACHMENTS.register("aerbunny_mount", () -> AttachmentType.serializable(AerbunnyMountAttachment::new).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AbilityBehaviorAttachment>> ABILITY_BEHAVIOR = ATTACHMENTS.register("ability_behavior", () -> AttachmentType.builder(AbilityBehaviorAttachment::new).serialize(AbilityBehaviorAttachment.CODEC.codec()).sync(AbilityBehaviorAttachment.STREAM_CODEC).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CurrencyAttachment>> CURRENCY = ATTACHMENTS.register("currency", () -> AttachmentType.builder(CurrencyAttachment::new).serialize(CurrencyAttachment.CODEC.codec()).sync(CurrencyAttachment.STREAM_CODEC).copyOnDeath().build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<GuidebookDiscoveryAttachment>> GUIDEBOOK_DISCOVERY = ATTACHMENTS.register("guidebook_discovery", () -> AttachmentType.builder(GuidebookDiscoveryAttachment::new).serialize(GuidebookDiscoveryAttachment.CODEC.codec()).sync(GuidebookDiscoveryAttachment.STREAM_CODEC).copyOnDeath().build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<OutpostTrackerAttachment>> OUTPOST_TRACKER = ATTACHMENTS.register("outpost_tracker", () -> AttachmentType.builder(OutpostTrackerAttachment::new).serialize(OutpostTrackerAttachment.CODEC.codec()).sync(OutpostTrackerAttachment.STREAM_CODEC).copyOnDeath().build());
}