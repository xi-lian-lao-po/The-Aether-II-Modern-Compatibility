package com.aetherteam.aetherii.event;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.event.entity.EntityEvent;

import javax.annotation.Nullable;

/** 恐鸟产卵前触发，可取消 */
public class EggLayEvent extends EntityEvent implements ICancellableEvent {
    @Nullable
    private ItemStack item;
    @Nullable
    private SoundEvent sound;
    private float volume;
    private float pitch;

     
    public EggLayEvent(Entity entity, @Nullable SoundEvent sound, float volume, float pitch, @Nullable ItemStack item) {
        super(entity);
        this.sound = sound;
        this.volume = volume;
        this.pitch = pitch;
        this.item = item;
    }

    /** 为空时不产下蛋 */
    @Nullable
    public ItemStack getItem() {
        return this.item;
    }

    /** 替换产下的蛋 */
    public void setItem(@Nullable ItemStack item) {
        this.item = item;
    }

    /** 为空时不播放音效 */
    @Nullable
    public SoundEvent getSound() {
        return this.sound;
    }

    /** 替换产卵音效 */
    public void setSound(@Nullable SoundEvent sound) {
        this.sound = sound;
    }

    /** 产卵音量 */
    public float getVolume() {
        return this.volume;
    }

    /** 设置产卵音量 */
    public void setVolume(float volume) {
        this.volume = volume;
    }

    /** 产卵音调 */
    public float getPitch() {
        return this.pitch;
    }

    /** 设置产卵音调 */
    public void setPitch(float pitch) {
        this.pitch = pitch;
    }
}