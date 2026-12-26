package com.aetherteam.aetherii.client.sound.instance;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

public class MergedChannelSoundInstance extends SimpleSoundInstance {
    public MergedChannelSoundInstance(ResourceLocation location, SoundSource source, float volume, float pitch, RandomSource random, boolean looping, int delay, Attenuation attenuation, double x, double y, double z, boolean relative) {
        super(location, source, volume, pitch, random, looping, delay, attenuation, x, y, z, relative);
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
        return super.getStream(soundBuffers, sound, looping).thenApply(stream -> {
            AudioFormat format = stream.getFormat();
            return format.getChannels() == 2 && format.getSampleSizeInBits() == 16
                    && format.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED)
                    ? new MergedChannelSampleSource(stream) : stream;
        });
    }

    public static MergedChannelSoundInstance forSong(SoundEvent sound, Vec3 pos) {
        return new MergedChannelSoundInstance(sound.getLocation(), SoundSource.RECORDS, 4.0F, 1.0F, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.LINEAR, pos.x, pos.y, pos.z, false);
    }

    private record MergedChannelSampleSource(AudioStream delegate) implements AudioStream {
        @Override
        public java.nio.ByteBuffer read(int bytes) throws IOException {
            var order = delegate.getFormat().isBigEndian() ? java.nio.ByteOrder.BIG_ENDIAN : java.nio.ByteOrder.LITTLE_ENDIAN;
            var stereo = delegate.read(bytes * 2).order(order);
            var mono = java.nio.ByteBuffer.allocateDirect(stereo.remaining() / 2).order(order);
            while (stereo.remaining() >= 4) {
                mono.putShort((short) ((stereo.getShort() + stereo.getShort()) / 2));
            }
            return mono.flip();
        }

        @Override
        public AudioFormat getFormat() {
            AudioFormat format = delegate.getFormat();
            return new AudioFormat(format.getSampleRate(), 16, 1, true, format.isBigEndian());
        }

        @Override
        public void close() throws IOException {
            this.delegate.close();
        }
    }
}
