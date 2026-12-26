package com.aetherteam.aetherii.api;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Predicate;
import java.util.function.Supplier;

public record AdvancementSoundOverride(int priority, Predicate<AdvancementHolder> predicate, Supplier<SoundEvent> sound) {
    /** 检查进度是否满足音效覆盖条件 */
    public boolean matches(AdvancementHolder advancement) {
        return this.predicate.test(advancement);
    }
}

