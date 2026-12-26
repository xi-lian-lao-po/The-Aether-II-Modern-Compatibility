package com.aetherteam.aetherii.compat.forge;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class AetherIICapabilities {
    public static final class AetherIILevelData extends AetherIIAttachments.Data {
        public AetherIILevelData(Level level) { super(level); }
    }
    public static final class AetherIIEntityData extends AetherIIAttachments.Data {
        public AetherIIEntityData(Entity entity) { super(entity); }
    }
    public static final Capability<AetherIILevelData> LEVEL = CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<AetherIIEntityData> ENTITY = CapabilityManager.get(new CapabilityToken<>() {});

    public static void init(IEventBus bus) {
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.register(AetherIILevelData.class);
            event.register(AetherIIEntityData.class);
        });
        var forge = MinecraftForge.EVENT_BUS;
        forge.addGenericListener(Level.class,AetherIICapabilities::attachLevel);
        forge.addGenericListener(Entity.class,AetherIICapabilities::attachEntity);
        forge.register(AetherIICapabilities.class);
    }

    private static void attachLevel(AttachCapabilitiesEvent<Level> event) {
        attach(event,"level_data",LEVEL,new AetherIILevelData(event.getObject()));
    }
    private static void attachEntity(AttachCapabilitiesEvent<Entity> event) {
        attach(event,"entity_data",ENTITY,new AetherIIEntityData(event.getObject()));
    }
    private static <T extends AetherIIAttachments.Data> void attach(AttachCapabilitiesEvent<?> event, String name,
                                                                   Capability<T> key, T data) {
        class Provider implements ICapabilitySerializable<CompoundTag> {
            private LazyOptional<T> value = LazyOptional.of(() -> data);
            private void invalidate() { value.invalidate(); }
            public <V> LazyOptional<V> getCapability(Capability<V> cap, Direction side) {
                if (cap != key) return LazyOptional.empty();
                // 玩家克隆时原实体暂时恢复能力，重新包装同一份数据。
                if (!value.isPresent()) value = LazyOptional.of(() -> data);
                return value.cast();
            }
            public CompoundTag serializeNBT() { return data.serializeNBT(); }
            public void deserializeNBT(CompoundTag tag) { data.deserializeNBT(tag); }
        }
        var provider = new Provider();
        event.addCapability(ResourceLocation.fromNamespaceAndPath("aether_ii",name),provider);
        event.addListener(provider::invalidate);
    }
    public static AetherIIAttachments.Data data(ICapabilityProvider owner) {
        if (owner instanceof Level) return owner.getCapability(LEVEL).orElseThrow(IllegalStateException::new);
        return owner.getCapability(ENTITY).orElseThrow(IllegalStateException::new);
    }

    public static AetherIIAttachments.Data dataOrNull(ICapabilityProvider owner) {
        if (owner instanceof Level) return owner.getCapability(LEVEL).resolve().orElse(null);
        return owner.getCapability(ENTITY).resolve().orElse(null);
    }

    @SubscribeEvent public static void clone(PlayerEvent.Clone event) {
        var old = event.getOriginal();
        old.reviveCaps();
        try { AetherIIAttachments.clonePlayer(old,event.getEntity(),event.isWasDeath()); }
        finally { old.invalidateCaps(); }
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) { refresh(event); }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) { refresh(event); }
    @SubscribeEvent public static void change(PlayerEvent.PlayerChangedDimensionEvent event) { refresh(event); }
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) AetherIIAttachments.syncTo(event.getTarget(),player);
    }
    private static void refresh(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AetherIIAttachments.syncTo(player,player);
            AetherIIAttachments.syncTo(player.level(),player);
        }
    }
}
