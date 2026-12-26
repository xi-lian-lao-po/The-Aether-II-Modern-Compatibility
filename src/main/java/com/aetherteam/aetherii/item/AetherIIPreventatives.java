package com.aetherteam.aetherii.item;

import com.aetherteam.aetherii.effect.AetherIIMobEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import java.util.Map;

public class AetherIIPreventatives {
    public static final Map<Holder<MobEffect>, Integer> BANDAGE = Map.ofEntries(
            Map.entry(AetherIIMobEffects.WOUND.getHolder().orElseThrow(), 250),
            Map.entry(AetherIIMobEffects.STUN.getHolder().orElseThrow(), 250),
            Map.entry(AetherIIMobEffects.FRACTURE.getHolder().orElseThrow(), 250)
    );
    public static final Map<Holder<MobEffect>, Integer> WATER_VIAL = Map.ofEntries(
            Map.entry(AetherIIMobEffects.IMMOLATION.getHolder().orElseThrow(), 500)
    );
    public static final Map<Holder<MobEffect>, Integer> ANTITOXIN_VIAL = Map.ofEntries(
            Map.entry(AetherIIMobEffects.TOXIN.getHolder().orElseThrow(), 250)
    );
    public static final Map<Holder<MobEffect>, Integer> ANTIVENOM_VIAL = Map.ofEntries(
            Map.entry(AetherIIMobEffects.VENOM.getHolder().orElseThrow(), 250)
    );
}
