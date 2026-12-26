package com.aetherteam.aetherii.advancement.predicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.EntitySubPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public record AndPredicate(EntitySubPredicate first, EntitySubPredicate second) implements EntitySubPredicate {
    public static final MapCodec<AndPredicate> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            net.minecraft.util.ExtraCodecs.JSON.xmap(EntitySubPredicate::fromJson, EntitySubPredicate::serialize).fieldOf("first").forGetter(AndPredicate::first),
            net.minecraft.util.ExtraCodecs.JSON.xmap(EntitySubPredicate::fromJson, EntitySubPredicate::serialize).fieldOf("second").forGetter(AndPredicate::second)
    ).apply(instance, AndPredicate::new));

    @Override
    public EntitySubPredicate.Type type() {
        return AetherIIEntitySubPredicates.AND;
    }

    @Override
    public com.google.gson.JsonObject serializeCustomData() {
        return com.aetherteam.aetherii.compat.forge.CompatCodecs.require(CODEC.codec()
                .encodeStart(com.mojang.serialization.JsonOps.INSTANCE, this)).getAsJsonObject();
    }

    @Override
    public boolean matches(Entity entity, ServerLevel level, @Nullable Vec3 position) {
        return this.first().matches(entity, level, position) && this.second().matches(entity, level, position);
    }
}
