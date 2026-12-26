package com.aetherteam.aetherii.item;

import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import com.aetherteam.aetherii.item.consumeeffect.ReduceStatusEffectConsumeEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.UseAnim;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record AetherIIConsumables(UseAnim animation, int ticks, ReduceStatusEffectConsumeEffect reduction,
                                  Holder<MobEffect> removal, MobEffectInstance application) {
    public static final AetherIIConsumables WATER_VIAL = new AetherIIConsumables(UseAnim.DRINK, 32, new ReduceStatusEffectConsumeEffect(AetherIIPreventatives.WATER_VIAL), null, null);
    public static final AetherIIConsumables BANDAGE = new AetherIIConsumables(UseAnim.BOW, 26, new ReduceStatusEffectConsumeEffect(AetherIIPreventatives.BANDAGE), null, null);
    public static final AetherIIConsumables SPLINT = new AetherIIConsumables(UseAnim.BOW, 26, null, AetherIIMobEffects.FRACTURE.getHolder().orElseThrow(), null);
    public static final AetherIIConsumables ANTITOXIN_VIAL = new AetherIIConsumables(UseAnim.DRINK, 26, new ReduceStatusEffectConsumeEffect(AetherIIPreventatives.ANTITOXIN_VIAL), null, null);
    public static final AetherIIConsumables ANTIVENOM_VIAL = new AetherIIConsumables(UseAnim.DRINK, 26, new ReduceStatusEffectConsumeEffect(AetherIIPreventatives.ANTIVENOM_VIAL), null, null);
    public static final AetherIIConsumables VALKYRIE_TEA = new AetherIIConsumables(UseAnim.DRINK, 26, null, null, new MobEffectInstance(AetherIIMobEffects.SATURATION_BOOST.get(), 1000, 0, false, true, true));

    public void apply(Level level, ItemStack stack, LivingEntity entity) {
        if (reduction != null) reduction.apply(level, stack, entity);
        if (removal != null) entity.removeEffect(removal.value());
        if (application != null) entity.addEffect(new MobEffectInstance(application));
    }
}
