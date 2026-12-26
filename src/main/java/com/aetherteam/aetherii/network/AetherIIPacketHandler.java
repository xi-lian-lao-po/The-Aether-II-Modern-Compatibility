package com.aetherteam.aetherii.network;

import com.aetherteam.aetherii.compat.forge.*;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import com.aetherteam.aetherii.network.packet.clientbound.*;
import com.aetherteam.aetherii.network.packet.serverbound.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import java.util.*;

public final class AetherIIPacketHandler {
    public static final StreamCodec<FriendlyByteBuf, Integer> INT = StreamCodec.of(FriendlyByteBuf::writeInt, FriendlyByteBuf::readInt);
    public static final StreamCodec<FriendlyByteBuf, Float> FLOAT = StreamCodec.of(FriendlyByteBuf::writeFloat, FriendlyByteBuf::readFloat);
    public static final StreamCodec<FriendlyByteBuf, Double> DOUBLE = StreamCodec.of(FriendlyByteBuf::writeDouble, FriendlyByteBuf::readDouble);
    public static final StreamCodec<FriendlyByteBuf, UUID> UUID_CODEC = StreamCodec.of(FriendlyByteBuf::writeUUID, FriendlyByteBuf::readUUID);
    public static final StreamCodec<FriendlyByteBuf, Component> TEXT = StreamCodec.of(FriendlyByteBuf::writeComponent, FriendlyByteBuf::readComponent);
    public static final StreamCodec<FriendlyByteBuf, BlockPos> POS = StreamCodec.of(FriendlyByteBuf::writeBlockPos, FriendlyByteBuf::readBlockPos);
    public static final StreamCodec<FriendlyByteBuf, Direction> DIRECTION = StreamCodec.of(FriendlyByteBuf::writeEnum, b -> b.readEnum(Direction.class));
    public static final StreamCodec<FriendlyByteBuf, ResourceKey<Level>> DIMENSION = StreamCodec.of(FriendlyByteBuf::writeResourceKey, b -> b.readResourceKey(Registries.DIMENSION));
    public static final StreamCodec<FriendlyByteBuf, org.joml.Vector3f> VECTOR3F = StreamCodec.of(FriendlyByteBuf::writeVector3f, FriendlyByteBuf::readVector3f);
    public static final StreamCodec<FriendlyByteBuf, net.minecraft.nbt.CompoundTag> COMPOUND_TAG = StreamCodec.of(FriendlyByteBuf::writeNbt, FriendlyByteBuf::readNbt);
    public static final StreamCodec<FriendlyByteBuf, Vec3> VEC = StreamCodec.of((b, v) -> {
        b.writeDouble(v.x);
        b.writeDouble(v.y);
        b.writeDouble(v.z);
    }, b -> new Vec3(b.readDouble(), b.readDouble(), b.readDouble()));
    public static final StreamCodec<FriendlyByteBuf, RecordItem> RECORD = registry(BuiltInRegistries.ITEM).map(item -> (RecordItem) item, item -> item);

    public static <T> StreamCodec<FriendlyByteBuf, T> registry(Registry<T> registry) {
        return StreamCodec.of((b, v) -> b.writeResourceLocation(Objects.requireNonNull(registry.getKey(v))),
                b -> registry.getOptional(b.readResourceLocation()).orElseThrow());
    }

    public static <K, V> StreamCodec<FriendlyByteBuf, Map<K,V>> map(StreamCodec<FriendlyByteBuf,K> keys, StreamCodec<FriendlyByteBuf,V> values) {
        return StreamCodec.of((b, m) -> b.writeMap(m, keys::encode, values::encode), b -> b.readMap(keys::decode, values::decode));
    }

    public static <T> StreamCodec<FriendlyByteBuf, Holder<T>> holder(ResourceKey<? extends Registry<T>> key) {
        return holder(key, null);
    }

    public static <T> StreamCodec<FriendlyByteBuf, Holder<T>> holder(ResourceKey<? extends Registry<T>> key, StreamCodec<FriendlyByteBuf,T> direct) {
        return StreamCodec.of((b, value) -> {
            var ref = value.unwrapKey();
            b.writeBoolean(ref.isPresent());
            if (ref.isPresent()) b.writeResourceKey(ref.get());
            else Objects.requireNonNull(direct).encode(b, value.value());
        }, b -> {
            if (!b.readBoolean()) return Holder.direct(Objects.requireNonNull(direct).decode(b));
            return access().registryOrThrow(key).getHolderOrThrow(b.readResourceKey(key));
        });
    }

    private static RegistryAccess access() {
        if (net.minecraftforge.fml.util.thread.EffectiveSide.get().isServer())
            return net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer().registryAccess();
        return Client.access();
    }

    private static final class Client {
        static RegistryAccess access() {
            return Objects.requireNonNull(net.minecraft.client.Minecraft.getInstance().getConnection()).registryAccess();
        }
    }

    public static <T> List<T> validateUpgrades(List<T> values) {
        if (values.size() > 4) throw new IllegalArgumentException("Too many upgrades");
        return values;
    }

    public static void register() {
        AetherIINetwork.register(2, AerbunnyMessagePacket.class, NetworkDirection.PLAY_TO_CLIENT, AerbunnyMessagePacket.STREAM_CODEC, AerbunnyMessagePacket::execute);
        AetherIINetwork.register(3, AlkahestFizzPacket.class, NetworkDirection.PLAY_TO_CLIENT, AlkahestFizzPacket.STREAM_CODEC, AlkahestFizzPacket::execute);
        AetherIINetwork.register(4, AlkahestItemSmokePacket.class, NetworkDirection.PLAY_TO_CLIENT, AlkahestItemSmokePacket.STREAM_CODEC, AlkahestItemSmokePacket::execute);
        AetherIINetwork.register(5, AltarParticlesPacket.class, NetworkDirection.PLAY_TO_CLIENT, AltarParticlesPacket.STREAM_CODEC, AltarParticlesPacket::execute);
        AetherIINetwork.register(6, AttackShockParticlePacket.class, NetworkDirection.PLAY_TO_CLIENT, AttackShockParticlePacket.STREAM_CODEC, AttackShockParticlePacket::execute);
        AetherIINetwork.register(7, AttackStabParticlePacket.class, NetworkDirection.PLAY_TO_CLIENT, AttackStabParticlePacket.STREAM_CODEC, AttackStabParticlePacket::execute);
        AetherIINetwork.register(8, BossInfoPacket.Display.class, NetworkDirection.PLAY_TO_CLIENT, BossInfoPacket.Display.STREAM_CODEC, BossInfoPacket.Display::execute);
        AetherIINetwork.register(9, BossInfoPacket.Remove.class, NetworkDirection.PLAY_TO_CLIENT, BossInfoPacket.Remove.STREAM_CODEC, BossInfoPacket.Remove::execute);
        AetherIINetwork.register(10, BreakItemPacket.class, NetworkDirection.PLAY_TO_CLIENT, BreakItemPacket.STREAM_CODEC, BreakItemPacket::execute);
        AetherIINetwork.register(11, ClientGrabItemPacket.class, NetworkDirection.PLAY_TO_CLIENT, ClientGrabItemPacket.STREAM_CODEC, ClientGrabItemPacket::execute);
        AetherIINetwork.register(12, FlushGuidebookDataPacket.class, NetworkDirection.PLAY_TO_CLIENT, FlushGuidebookDataPacket.STREAM_CODEC, FlushGuidebookDataPacket::execute);
        AetherIINetwork.register(13, ForgeSoundPacket.class, NetworkDirection.PLAY_TO_CLIENT, ForgeSoundPacket.STREAM_CODEC, ForgeSoundPacket::execute);
        AetherIINetwork.register(14, FreezingParticlePacket.class, NetworkDirection.PLAY_TO_CLIENT, FreezingParticlePacket.STREAM_CODEC, FreezingParticlePacket::execute);
        AetherIINetwork.register(15, HestveilExplosionEffectsPacket.class, NetworkDirection.PLAY_TO_CLIENT, HestveilExplosionEffectsPacket.STREAM_CODEC, HestveilExplosionEffectsPacket::execute);
        AetherIINetwork.register(16, GuidebookToastPacket.class, NetworkDirection.PLAY_TO_CLIENT, GuidebookToastPacket.STREAM_CODEC, GuidebookToastPacket::execute);
        AetherIINetwork.register(17, DamageTypeParticlePacket.class, NetworkDirection.PLAY_TO_CLIENT, DamageTypeParticlePacket.STREAM_CODEC, DamageTypeParticlePacket::execute);
        AetherIINetwork.register(18, PortalTravelSoundPacket.class, NetworkDirection.PLAY_TO_CLIENT, PortalTravelSoundPacket.STREAM_CODEC, PortalTravelSoundPacket::execute);
        AetherIINetwork.register(19, HourglassFinishParticlesPacket.class, NetworkDirection.PLAY_TO_CLIENT, HourglassFinishParticlesPacket.STREAM_CODEC, HourglassFinishParticlesPacket::execute);
        AetherIINetwork.register(20, HourglassProcessParticlesPacket.class, NetworkDirection.PLAY_TO_CLIENT, HourglassProcessParticlesPacket.STREAM_CODEC, HourglassProcessParticlesPacket::execute);
        AetherIINetwork.register(21, MusicBlockPlayPacket.class, NetworkDirection.PLAY_TO_CLIENT, MusicBlockPlayPacket.STREAM_CODEC, MusicBlockPlayPacket::execute);
        AetherIINetwork.register(22, RemountAerbunnyPacket.class, NetworkDirection.PLAY_TO_CLIENT, RemountAerbunnyPacket.STREAM_CODEC, RemountAerbunnyPacket::execute);
        AetherIINetwork.register(23, ResistanceKnockbackPacket.class, NetworkDirection.PLAY_TO_CLIENT, ResistanceKnockbackPacket.STREAM_CODEC, ResistanceKnockbackPacket::execute);
        AetherIINetwork.register(24, SetAccessoriesPacket.class, NetworkDirection.PLAY_TO_CLIENT, SetAccessoriesPacket.STREAM_CODEC, SetAccessoriesPacket::execute);
        AetherIINetwork.register(25, SetVehiclePacket.class, NetworkDirection.PLAY_TO_CLIENT, SetVehiclePacket.STREAM_CODEC, SetVehiclePacket::execute);
        AetherIINetwork.register(26, SwetSyncPacket.class, NetworkDirection.PLAY_TO_CLIENT, SwetSyncPacket.STREAM_CODEC, SwetSyncPacket::execute);
        AetherIINetwork.register(27, GrassTintSyncPacket.class, NetworkDirection.PLAY_TO_CLIENT, GrassTintSyncPacket.STREAM_CODEC, GrassTintSyncPacket::execute);
        AetherIINetwork.register(28, BundleSelectionPacket.class, NetworkDirection.PLAY_TO_SERVER, BundleSelectionPacket.STREAM_CODEC, BundleSelectionPacket::execute);
        AetherIINetwork.register(29, CheckBestiaryEntryPacket.class, NetworkDirection.PLAY_TO_SERVER, CheckBestiaryEntryPacket.STREAM_CODEC, CheckBestiaryEntryPacket::execute);
        AetherIINetwork.register(30, CheckEffectsEntryPacket.class, NetworkDirection.PLAY_TO_SERVER, CheckEffectsEntryPacket.STREAM_CODEC, CheckEffectsEntryPacket::execute);
        AetherIINetwork.register(31, ClearAccessoriesPacket.class, NetworkDirection.PLAY_TO_SERVER, ClearAccessoriesPacket.STREAM_CODEC, ClearAccessoriesPacket::execute);
        AetherIINetwork.register(32, ClearCurrencyPacket.class, NetworkDirection.PLAY_TO_SERVER, ClearCurrencyPacket.STREAM_CODEC, ClearCurrencyPacket::execute);
        AetherIINetwork.register(33, ClearItemPacket.class, NetworkDirection.PLAY_TO_SERVER, ClearItemPacket.STREAM_CODEC, ClearItemPacket::execute);
        AetherIINetwork.register(34, DiscardCompanionPacket.class, NetworkDirection.PLAY_TO_SERVER, DiscardCompanionPacket.STREAM_CODEC, DiscardCompanionPacket::execute);
        AetherIINetwork.register(35, ForgeRenamePacket.class, NetworkDirection.PLAY_TO_SERVER, ForgeRenamePacket.STREAM_CODEC, ForgeRenamePacket::execute);
        AetherIINetwork.register(36, ForgeSlotCharmsPacket.class, NetworkDirection.PLAY_TO_SERVER, ForgeSlotCharmsPacket.STREAM_CODEC, ForgeSlotCharmsPacket::execute);
        AetherIINetwork.register(37, ForgeTriggerSoundPacket.class, NetworkDirection.PLAY_TO_SERVER, ForgeTriggerSoundPacket.STREAM_CODEC, ForgeTriggerSoundPacket::execute);
        AetherIINetwork.register(38, ForgeUpgradePacket.class, NetworkDirection.PLAY_TO_SERVER, ForgeUpgradePacket.STREAM_CODEC, ForgeUpgradePacket::execute);
        AetherIINetwork.register(39, MoaFlyModeChangePacket.class, NetworkDirection.PLAY_TO_SERVER, MoaFlyModeChangePacket.STREAM_CODEC, MoaFlyModeChangePacket::execute);
        AetherIINetwork.register(40, MountJumpedPacket.class, NetworkDirection.PLAY_TO_SERVER, MountJumpedPacket.STREAM_CODEC, MountJumpedPacket::execute);
        AetherIINetwork.register(41, MovementDataPacket.class, NetworkDirection.PLAY_TO_SERVER, MovementDataPacket.STREAM_CODEC, MovementDataPacket::execute);
        AetherIINetwork.register(42, OpenGuidebookPacket.class, NetworkDirection.PLAY_TO_SERVER, OpenGuidebookPacket.STREAM_CODEC, OpenGuidebookPacket::execute);
        AetherIINetwork.register(43, OpenInventoryPacket.class, NetworkDirection.PLAY_TO_SERVER, OpenInventoryPacket.STREAM_CODEC, OpenInventoryPacket::execute);
        AetherIINetwork.register(44, OutpostRespawnPacket.class, NetworkDirection.PLAY_TO_SERVER, OutpostRespawnPacket.STREAM_CODEC, OutpostRespawnPacket::execute);
        AetherIINetwork.register(45, SkiffParticlesPacket.class, NetworkDirection.PLAY_TO_SERVER, SkiffParticlesPacket.STREAM_CODEC, SkiffParticlesPacket::execute);
        AetherIINetwork.register(46, SkiffSteeringPacket.class, NetworkDirection.PLAY_TO_SERVER, SkiffSteeringPacket.STREAM_CODEC, SkiffSteeringPacket::execute);
        // 参考工程通过独立订阅注册的创造模式选取消息。
        AetherIINetwork.register(47, PickEntityPacket.class, NetworkDirection.PLAY_TO_SERVER, PickEntityPacket.STREAM_CODEC, PickEntityPacket::execute);
    }
}
