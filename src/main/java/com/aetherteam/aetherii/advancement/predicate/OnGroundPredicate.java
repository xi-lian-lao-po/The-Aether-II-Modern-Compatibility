package com.aetherteam.aetherii.advancement.predicate;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.critereon.EntitySubPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public record OnGroundPredicate() implements EntitySubPredicate {
    public static final MapCodec<OnGroundPredicate> CODEC = MapCodec.unit(new OnGroundPredicate());

    @Override
    public EntitySubPredicate.Type type() {
        return AetherIIEntitySubPredicates.ON_GROUND;
    }

    @Override
    public com.google.gson.JsonObject serializeCustomData() {
        return com.aetherteam.aetherii.compat.forge.CompatCodecs.require(CODEC.codec()
                .encodeStart(com.mojang.serialization.JsonOps.INSTANCE, this)).getAsJsonObject();
    }

    @Override
    public boolean matches(Entity entity, ServerLevel level, @Nullable Vec3 position) {
        return entity.onGround();
    }
}
