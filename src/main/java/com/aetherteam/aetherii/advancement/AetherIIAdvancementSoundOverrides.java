package com.aetherteam.aetherii.advancement;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.api.AdvancementSoundOverride;
import com.aetherteam.aetherii.api.registries.AetherIIRegistries;
import com.aetherteam.aetherii.client.AetherIIClientProxy;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

public class AetherIIAdvancementSoundOverrides {
    public static final DeferredRegister<AdvancementSoundOverride> ADVANCEMENT_SOUND_OVERRIDES = DeferredRegister.create(AetherIIRegistries.ADVANCEMENT_SOUND_OVERRIDE, AetherII.MODID);
    public static final Registry<AdvancementSoundOverride> ADVANCEMENT_SOUND_OVERRIDE_REGISTRY = ADVANCEMENT_SOUND_OVERRIDES.makeRegistry((builder) -> builder.sync(true).defaultKey(AetherIIRegistries.ADVANCEMENT_SOUND_OVERRIDE.location()));

    public static final DeferredHolder<AdvancementSoundOverride, AdvancementSoundOverride> GENERAL = ADVANCEMENT_SOUND_OVERRIDES.register("general", () -> new AdvancementSoundOverride(0, (advancement) -> checkRoot(advancement, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "the_holy_isles")), AetherIISoundEvents.UI_TOAST_AETHER_GENERAL));
    public static final DeferredHolder<AdvancementSoundOverride, AdvancementSoundOverride> SLIDER = ADVANCEMENT_SOUND_OVERRIDES.register("slider", () -> new AdvancementSoundOverride(1, (advancement) -> checkAdvancement(advancement, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "slider")), AetherIISoundEvents.UI_TOAST_AETHER_SLIDER));
    public static final DeferredHolder<AdvancementSoundOverride, AdvancementSoundOverride> EMPTY = ADVANCEMENT_SOUND_OVERRIDES.register("empty", () -> new AdvancementSoundOverride(10, advancement -> checkAdvancement(advancement, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "enter_holy_isles")), () -> SoundEvents.EMPTY));

    @Nullable
    public static AdvancementSoundOverride get(ResourceLocation location) {
        return ADVANCEMENT_SOUND_OVERRIDE_REGISTRY.get(location);
    }

    /** 查询当前进度的提示音。 */
    @Nullable
    public static SoundEvent retrieveOverride(AdvancementHolder advancement) {
        @Nullable AdvancementSoundOverride usedOverride = null;
        for (AdvancementSoundOverride override : AetherIIAdvancementSoundOverrides.ADVANCEMENT_SOUND_OVERRIDE_REGISTRY) {
            if (override.matches(advancement) && (usedOverride == null || override.priority() > usedOverride.priority())) {
                usedOverride = override;
            }
        }
        return usedOverride == null ? null : usedOverride.sound().get();
    }

    /** 沿父进度逐级查找指定根节点。 */
    public static boolean checkRoot(AdvancementHolder holder, ResourceLocation root) {
        for (AdvancementHolder advancement = holder; advancement != null && advancement.value().parent().isPresent(); advancement = AetherIIClientProxy.getAdvancementParent(advancement)) {
            if (advancement.value().parent().get().equals(root)) {
                return true;
            }
        }
        return false;
    }

    /** 检查进度标识。 */
    public static boolean checkAdvancement(AdvancementHolder holder, ResourceLocation root) {
        return holder.id().equals(root);
    }
}