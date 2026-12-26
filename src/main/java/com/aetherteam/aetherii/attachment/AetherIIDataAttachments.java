package com.aetherteam.aetherii.attachment;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments.Key;

import com.aetherteam.aetherii.attachment.entity.DroppedItemAttachment;
import com.aetherteam.aetherii.attachment.level.AlkahestBreakageAttachment;
import com.aetherteam.aetherii.attachment.living.DamageSystemAttachment;
import com.aetherteam.aetherii.attachment.living.EffectsSystemAttachment;
import com.aetherteam.aetherii.attachment.player.*;
import com.aetherteam.aetherii.inventory.container.AccessoryContainer;
import com.mojang.serialization.Codec;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import net.minecraft.world.entity.player.Player;

public final class AetherIIDataAttachments {
    public static void init() {
        // 在玩家和世界创建前主动检查绑定数量。
        if (ALL.size() != 16) throw new IllegalStateException("Incomplete attachment bindings");
    }
    public static final Key<Integer> LOCKED_AGE = AetherIIAttachments.register("locked_age", owner -> 0, Codec.INT, false, false);
    public static final Key<Integer> AGE_PARTICLES = AetherIIAttachments.transientKey("age_particles", owner -> 0);
    public static final Key<AlkahestBreakageAttachment> ALKAHEST_BREAKAGE = AetherIIAttachments.transientKey("alkahest_breakage", owner -> new AlkahestBreakageAttachment());
    public static final Key<Boolean> LASSO_CONNECTION = AetherIIAttachments.register("lasso_connection", owner -> false, Codec.BOOL.fieldOf("lasso_connection").codec(), false, false);
    public static final Key<Boolean> COMPANION = AetherIIAttachments.register("companion", owner -> false, Codec.BOOL.fieldOf("companion").codec(), false, true).network(CompatCodecs.BOOL);
    public static final Key<DroppedItemAttachment> DROPPED_ITEM = AetherIIAttachments.register("dropped_item", owner -> new DroppedItemAttachment(), DroppedItemAttachment.CODEC.codec(), false, false);
    public static final Key<DamageSystemAttachment> DAMAGE_SYSTEM = AetherIIAttachments.serializable("damage_system", owner -> new DamageSystemAttachment(), false, true).network(DamageSystemAttachment.STREAM_CODEC);
    public static final Key<EffectsSystemAttachment> EFFECTS_SYSTEM = AetherIIAttachments.register("effects_system", owner -> new EffectsSystemAttachment(), EffectsSystemAttachment.CODEC.codec(), false, true).network(EffectsSystemAttachment.STREAM_CODEC);
    public static final Key<AccessoryContainer> ACCESSORIES = AetherIIAttachments.register("accessories", owner -> new AccessoryContainer(), AccessoryContainer.CODEC.codec(), true, true).network(AccessoryContainer.STREAM_CODEC);
    public static final Key<AetherIIPlayerAttachment> PLAYER = AetherIIAttachments.register("player", owner -> new AetherIIPlayerAttachment(), AetherIIPlayerAttachment.CODEC.codec(), false, true).network(AetherIIPlayerAttachment.STREAM_CODEC);
    public static final Key<SwetLatchAttachment> SWET_LATCH = AetherIIAttachments.serializable("swet_latch", owner -> new SwetLatchAttachment((Player) owner), false, false);
    public static final Key<AerbunnyMountAttachment> AERBUNNY_MOUNT = AetherIIAttachments.serializable("aerbunny_mount", owner -> new AerbunnyMountAttachment(), false, false);
    public static final Key<AbilityBehaviorAttachment> ABILITY_BEHAVIOR = AetherIIAttachments.register("ability_behavior", owner -> new AbilityBehaviorAttachment(), AbilityBehaviorAttachment.CODEC.codec(), false, true).network(AbilityBehaviorAttachment.STREAM_CODEC);
    public static final Key<CurrencyAttachment> CURRENCY = AetherIIAttachments.register("currency", owner -> new CurrencyAttachment(), CurrencyAttachment.CODEC.codec(), true, true).network(CurrencyAttachment.STREAM_CODEC);
    public static final Key<GuidebookDiscoveryAttachment> GUIDEBOOK_DISCOVERY = AetherIIAttachments.register("guidebook_discovery", owner -> new GuidebookDiscoveryAttachment(), GuidebookDiscoveryAttachment.CODEC.codec(), true, true).network(GuidebookDiscoveryAttachment.STREAM_CODEC);
    public static final Key<OutpostTrackerAttachment> OUTPOST_TRACKER = AetherIIAttachments.register("outpost_tracker", owner -> new OutpostTrackerAttachment(), OutpostTrackerAttachment.CODEC.codec(), true, true).network(OutpostTrackerAttachment.STREAM_CODEC);

    public static final java.util.Set<Key<?>> ALL = java.util.Set.of(
            LOCKED_AGE, AGE_PARTICLES, ALKAHEST_BREAKAGE, LASSO_CONNECTION, COMPANION,
            DROPPED_ITEM, DAMAGE_SYSTEM, EFFECTS_SYSTEM, ACCESSORIES, PLAYER, SWET_LATCH,
            AERBUNNY_MOUNT, ABILITY_BEHAVIOR, CURRENCY, GUIDEBOOK_DISCOVERY, OUTPOST_TRACKER);
}
