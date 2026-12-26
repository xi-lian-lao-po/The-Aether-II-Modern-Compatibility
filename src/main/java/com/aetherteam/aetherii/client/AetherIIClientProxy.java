package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.client.sound.instance.MergedChannelSoundInstance;
import com.aetherteam.aetherii.client.sound.instance.MusicPlayerSoundInstance;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.LevelEventHandlerAccessor;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.SoundEngineAccessor;
import com.aetherteam.aetherii.mixin.mixins.client.accessor.SoundManagerAccessor;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class AetherIIClientProxy {
    public static boolean isMusicPlayerActive(SoundEvent soundEvent) {
        SoundEngine soundEngine = ((SoundManagerAccessor) Minecraft.getInstance().getSoundManager()).aether_ii$getSoundEngine();
        Map<SoundInstance, ChannelAccess.ChannelHandle> soundInstances = ((SoundEngineAccessor) soundEngine).aether_ii$getInstanceToChannel();
        List<ResourceLocation> sounds = soundInstances.keySet().stream().filter((soundInstance) -> soundInstance instanceof MusicPlayerSoundInstance).map(SoundInstance::getLocation).toList();
        return sounds.contains(soundEvent.getLocation());
    }

    public static void startMusicPlayer(Holder<SoundEvent> sound, SoundSource source, double x, double y, double z, float volume, float pitch, long seed) {
        Minecraft.getInstance().getSoundManager().play(new MusicPlayerSoundInstance(sound.value(), source, volume, pitch, RandomSource.create(seed), x, y, z));
    }

    public static void onMusicPlayerStart(RecordItem song) {
        Minecraft.getInstance().gui.setNowPlaying(song.getDisplayName());
    }

    public static void stopMusicPlayer(SoundEvent soundEvent, SoundSource source) {
        Minecraft.getInstance().getSoundManager().stop(soundEvent.getLocation(), source);
    }

    public static void stopOtherMusicPlayerSound(SoundSource source) {
        SoundEngine soundEngine = ((SoundManagerAccessor) Minecraft.getInstance().getSoundManager()).aether_ii$getSoundEngine();
        Map<SoundInstance, ChannelAccess.ChannelHandle> soundInstances = ((SoundEngineAccessor) soundEngine).aether_ii$getInstanceToChannel();
        soundInstances.keySet().stream().filter((soundInstance) -> soundInstance instanceof MusicPlayerSoundInstance).map(SoundInstance::getLocation).forEach(location -> Minecraft.getInstance().getSoundManager().stop(location, source));
    }

    public static void playMusicBlock(RecordItem song, BlockPos pos) {
        LevelEventHandlerAccessor handler = (LevelEventHandlerAccessor) Minecraft.getInstance().levelRenderer;
        SoundInstance removedInstance = handler.aether_ii$getPlayingJukeboxSongs().remove(pos);
        if (removedInstance != null) {
            Minecraft.getInstance().getSoundManager().stop(removedInstance);
        }
        SoundEvent sound = song.getSound();
        SoundInstance instance = MergedChannelSoundInstance.forSong(sound, Vec3.atCenterOf(pos));
        handler.aether_ii$getPlayingJukeboxSongs().put(pos, instance);
        Minecraft.getInstance().getSoundManager().play(instance);
        Minecraft.getInstance().gui.setNowPlaying(song.getDisplayName());
        for (LivingEntity entity : Minecraft.getInstance().level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0))) {
            entity.setRecordPlayingNearby(pos, true);
        }
    }

    public static boolean isAerbunnyInteractable() {
        return AetherIIKeyMappings.ALLOW_DISMOUNTING_PASSENGER.isDown();
    }

    public static Advancement getAdvancementParent(Advancement advancement) {
        return advancement.getParent();
    }

    public static void setSectionDirty(SectionPos pos) {
        Minecraft.getInstance().levelRenderer.setSectionDirty(pos.x(), pos.y(), pos.z());
    }

    public static Player getClientPlayer() {
        return Minecraft.getInstance().player;
    }

    @Nullable
    public static <T> T getClientPlayerData(AetherIIAttachments.Key<T> holder) {
        if (Minecraft.getInstance().player != null) {
            return AetherIIAttachments.get(Minecraft.getInstance().player, holder);
        } else {
            return null;
        }
    }
}
