package com.aetherteam.aetherii.advancement.trigger;

public class AetherIIAdvancementTriggers {
    public static final java.util.function.Supplier<ItemBreakBlockTrigger> ITEM_BREAK_BLOCK = com.google.common.base.Suppliers.memoize(ItemBreakBlockTrigger::new);
    public static final java.util.function.Supplier<FallOnGroundTrigger> FALL_ON_GROUND = com.google.common.base.Suppliers.memoize(FallOnGroundTrigger::new);
    public static final java.util.function.Supplier<OutpostCampfireTrigger> OUTPOST_CAMPFIRE = com.google.common.base.Suppliers.memoize(OutpostCampfireTrigger::new);
    public static final java.util.function.Supplier<CurrencyTrigger> CURRENCY = com.google.common.base.Suppliers.memoize(CurrencyTrigger::new);
    public static final java.util.function.Supplier<SleptInBedrollTrigger> SLEPT_IN_BEDROLL = com.google.common.base.Suppliers.memoize(SleptInBedrollTrigger::new);
    public static final java.util.function.Supplier<IncubationTrigger> INCUBATION = com.google.common.base.Suppliers.memoize(IncubationTrigger::new);
    public static final java.util.function.Supplier<FeedMoaTrigger> FEED_MOA = com.google.common.base.Suppliers.memoize(FeedMoaTrigger::new);
    public static final java.util.function.Supplier<EffectBuildupTrigger> EFFECT_BUILDUP = com.google.common.base.Suppliers.memoize(EffectBuildupTrigger::new);
    public static final java.util.function.Supplier<ForgingCharmTrigger> FORGING_CHARM = com.google.common.base.Suppliers.memoize(ForgingCharmTrigger::new);

    public static void register() {
        com.aetherteam.aetherii.advancement.predicate.AetherIIEntitySubPredicates.register();
        net.minecraft.advancements.CriteriaTriggers.register(ITEM_BREAK_BLOCK.get());
        net.minecraft.advancements.CriteriaTriggers.register(FALL_ON_GROUND.get());
        net.minecraft.advancements.CriteriaTriggers.register(OUTPOST_CAMPFIRE.get());
        net.minecraft.advancements.CriteriaTriggers.register(CURRENCY.get());
        net.minecraft.advancements.CriteriaTriggers.register(SLEPT_IN_BEDROLL.get());
        net.minecraft.advancements.CriteriaTriggers.register(INCUBATION.get());
        net.minecraft.advancements.CriteriaTriggers.register(FEED_MOA.get());
        net.minecraft.advancements.CriteriaTriggers.register(EFFECT_BUILDUP.get());
        net.minecraft.advancements.CriteriaTriggers.register(FORGING_CHARM.get());
    }
}
