package com.aetherteam.aetherii.mixin.mixins.client.accessor;

import com.aetherteam.aetherii.mixin.MixinHooks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(JukeboxBlockEntity.class)
public interface JukeboxSongPlayerAccessor extends MixinHooks.JukeboxPlayback {
    @Accessor("tickCount")
    long aether_ii$getTickCount();

    @Accessor("recordStartedTick")
    void aether_ii$setRecordStartedTick(long tick);

    @Accessor("isPlaying")
    void aether_ii$setPlaying(boolean playing);

    @Invoker("setRecordWithoutPlaying")
    void aether_ii$setSong(ItemStack stack);
}
