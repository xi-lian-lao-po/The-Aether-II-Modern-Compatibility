package com.aetherteam.aetherii.compat.nitrogen.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

import javax.annotation.Nullable;
import java.util.Optional;

public interface BossMob<T extends Mob & BossMob<T>> {
    TargetingConditions NON_COMBAT = TargetingConditions.forNonCombat();

    @SuppressWarnings("unchecked")
    private T self() {
        return (T) this;
    }

    Component getBossName();

    void setBossName(Component component);

    boolean isBossFight();

    void setBossFight(boolean isFighting);

    @Nullable
    BossRoomTracker getDungeon();

    void setDungeon(@Nullable BossRoomTracker dungeon);

    default void trackDungeon() {
        if (this.getDungeon() != null) {
            this.getDungeon().trackPlayers(this.self());
            if (this.isBossFight() && (this.getDungeon().dungeonPlayers().isEmpty() || !this.getDungeon().isBossWithinRoom(this.self()))) {
                this.reset();
            }
        }
    }

    default void displayTooFarMessage(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("gui.nitrogen_internals.boss.message.far"));
    }

    default void onDungeonPlayerAdded(@Nullable Player player) {
    }

    default void onDungeonPlayerRemoved(@Nullable Player player) {
    }

    void reset();

    default void tearDownRoom() {
        if (this.getDungeon() != null) {
            this.getDungeon().modifyRoom(this.self(), this::convertBlock);
        }
    }

    void closeRoom();

    void openRoom();

    @Nullable
    BlockState convertBlock(Level level, BlockPos blockPos, BlockState oldState);

    default void addBossSaveData(CompoundTag output) {
        var ops = NbtOps.INSTANCE;
        if (getBossName() != null)
            output.put("BossName", CompatCodecs.COMPONENT.encodeStart(ops, getBossName()).getOrThrow(false, error -> { throw new IllegalArgumentException(error); }));
        output.putBoolean("BossFight", isBossFight());
        if (getDungeon() != null)
            output.put("Dungeon", BossRoomTracker.CODEC.encodeStart(ops, getDungeon()).getOrThrow(false, error -> { throw new IllegalArgumentException(error); }));
    }

    default void readBossSaveData(CompoundTag input) {
        var ops = NbtOps.INSTANCE;
        if (input.contains("BossName"))
            setBossName(CompatCodecs.COMPONENT.parse(ops, input.get("BossName")).getOrThrow(false, error -> { throw new IllegalArgumentException(error); }));
        setBossFight(input.getBoolean("BossFight"));
        if (input.contains("Dungeon"))
            setDungeon(BossRoomTracker.CODEC.parse(ops, input.get("Dungeon")).getOrThrow(false, error -> { throw new IllegalArgumentException(error); }));
    }

    default void writeBossSpawnData(FriendlyByteBuf buffer) {
        buffer.writeOptional(Optional.ofNullable(this.getBossName()), (buf, val) -> buf.writeJsonWithCodec(CompatCodecs.COMPONENT, val));
        buffer.writeBoolean(this.isBossFight());
        buffer.writeOptional(Optional.ofNullable(this.getDungeon()), (buf, val) -> buf.writeJsonWithCodec(BossRoomTracker.CODEC, val));
    }

    default void readBossSpawnData(FriendlyByteBuf buffer) {
        buffer.readOptional((buf) -> buf.readJsonWithCodec(CompatCodecs.COMPONENT)).ifPresent(this::setBossName);
        this.setBossFight(buffer.readBoolean());
        buffer.readOptional((buf) -> buf.readJsonWithCodec(BossRoomTracker.CODEC)).ifPresent(this::setDungeon);
    }
}
