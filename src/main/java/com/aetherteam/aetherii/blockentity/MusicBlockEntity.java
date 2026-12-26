package com.aetherteam.aetherii.blockentity;

import com.aetherteam.aetherii.item.ItemDefaults;
import net.minecraft.nbt.CompoundTag;
import com.aetherteam.aetherii.block.utility.MusicBlock;
import com.aetherteam.aetherii.item.components.EngravedDisc;
import com.aetherteam.aetherii.network.packet.clientbound.MusicBlockPlayPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ContainerSingleItem;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;
import java.util.Optional;

public class MusicBlockEntity extends BlockEntity implements ContainerSingleItem {
    private ItemStack item;
    private final SongPlayer songPlayer;

    public MusicBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(AetherIIBlockEntityTypes.MUSIC_BLOCK.get(), worldPosition, blockState);
        this.item = ItemStack.EMPTY;
        this.songPlayer = new SongPlayer(this::onSongChanged, this.getBlockPos());
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, MusicBlockEntity blockEntity) {
        blockEntity.songPlayer.tick(level, blockState);
    }

    @Override
    public void load(CompoundTag input) {
        super.load(input);
        ItemStack newItem = ItemStack.of(input.getCompound("RecordItem"));
        if (!this.item.isEmpty() && !ItemStack.isSameItemSameTags(newItem, this.item)) {
            this.songPlayer.stop(this.level, this.getBlockState());
        }
        this.item = newItem;
        if (input.contains("ticks_since_song_started")) java.util.Optional.of(input.getLong("ticks_since_song_started")).ifPresent((ticksSinceSongStarted) -> EngravedDisc.getSong(this.item, null).ifPresent((song) -> this.songPlayer.setSongWithoutPlaying(song, ticksSinceSongStarted)));
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        if (!this.getTheItem().isEmpty()) {
            output.put("RecordItem", this.getTheItem().save(new CompoundTag()));
        }
        if (this.songPlayer.getSong() != null) {
            output.putLong("ticks_since_song_started", this.songPlayer.getTicksSinceSongStarted());
        }
    }

    public BlockEntity getContainerBlockEntity() {
        return this;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack itemStack) {
        return ItemDefaults.has(itemStack, ItemDefaults.ENGRAVED_DISC.get()) && this.getItem(slot).isEmpty();
    }

    @Override
    public boolean canTakeItem(Container into, int slot, ItemStack itemStack) {
        return into.hasAnyMatching(ItemStack::isEmpty);
    }

    public ItemStack getTheItem() {
        return this.item;
    }

    public ItemStack splitTheItem(int count) {
        ItemStack retrievedItem = this.item;
        this.setTheItem(ItemStack.EMPTY);
        return retrievedItem;
    }

    public void setTheItem(ItemStack itemStack) {
        this.item = itemStack;
        this.itemChanged();
    }

    private void itemChanged() {
        boolean itemWasInserted = !this.item.isEmpty();
        Optional<RecordItem> maybeSong = EngravedDisc.getSong(this.item, null);
        this.notifyItemChanged(itemWasInserted);
        if (itemWasInserted && maybeSong.isPresent()) {
            this.songPlayer.play(this.level, maybeSong.get());
        } else {
            this.songPlayer.stop(this.level, this.getBlockState());
        }
    }

    private void notifyItemChanged(boolean wasInserted) {
        if (this.level != null && this.level.getBlockState(this.getBlockPos()) == this.getBlockState()) {
            this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(MusicBlock.HAS_RECORD, wasInserted), 2);
            this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));
        }
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    public SongPlayer getSongPlayer() {
        return this.songPlayer;
    }

    public void onSongChanged() {
        this.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
        this.setChanged();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));
        this.level.levelEvent(1011, this.getBlockPos(), 0);
    }

    public void popOutTheItem() {
        if (this.level != null && !this.level.isClientSide()) {
            BlockPos pos = this.getBlockPos();
            ItemStack itemBeforePoppingOut = this.getTheItem();
            if (!itemBeforePoppingOut.isEmpty()) {
                this.removeFirstItem();
                Vec3 itemPos = Vec3.atLowerCornerWithOffset(pos, 0.5F, 1.01, 0.5F).add((this.level.random.nextDouble() - 0.5) * 0.7, 0, (this.level.random.nextDouble() - 0.5) * 0.7);
                ItemStack itemStack = itemBeforePoppingOut.copy();
                ItemEntity entity = new ItemEntity(this.level, itemPos.x(), itemPos.y(), itemPos.z(), itemStack);
                entity.setDefaultPickUpDelay();
                this.level.addFreshEntity(entity);
                this.onSongChanged();
            }
        }
    }

    public int getComparatorOutput() {
        return EngravedDisc.getSong(this.item, null).map(RecordItem::getAnalogOutput).orElse(0);
    }

    @Override public ItemStack getItem(int slot) { return slot == 0 ? item : ItemStack.EMPTY; }
    @Override public ItemStack removeItem(int slot, int count) { return slot == 0 && count > 0 ? splitTheItem(count) : ItemStack.EMPTY; }
    @Override public void setItem(int slot, ItemStack stack) { if (slot == 0) setTheItem(stack); }
    @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    public static class SongPlayer {
        private final BlockPos blockPos;
        private final Runnable onSongChanged;
        private RecordItem song;
        private long ticks;

        public SongPlayer(Runnable onSongChanged, BlockPos blockPos) {
            this.onSongChanged = onSongChanged;
            this.blockPos = blockPos;
        }

        public boolean isPlaying() { return song != null; }
        public RecordItem getSong() { return song; }
        public long getTicksSinceSongStarted() { return ticks; }
        public void setSongWithoutPlaying(RecordItem record, long start) {
            song = record;
            ticks = start;
        }

        public void play(LevelAccessor level, RecordItem record) {
            setSongWithoutPlaying(record, 0L);
            if (level instanceof ServerLevel serverLevel) {
                var effectsPacket = new MusicBlockPlayPacket(record, blockPos);
                for (var recipient : serverLevel.players()) {
                    AetherIINetwork.sendToPlayer(recipient, effectsPacket);
                }
            }
            onSongChanged.run();
        }

        public void stop(Level level, BlockState state) {
            if (song == null) return;
            song = null;
            ticks = 0;
            if (level != null) {
                level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, blockPos, GameEvent.Context.of(state));
                level.levelEvent(1011, blockPos, 0);
                onSongChanged.run();
            }
        }

        public void tick(Level level, BlockState state) {
            if (song == null) return;
            if (ticks >= song.getLengthInTicks() + 20) {
                stop(level, state);
                return;
            }
            if (ticks++ % 20 == 0 && level instanceof ServerLevel server) {
                server.gameEvent(GameEvent.JUKEBOX_PLAY, blockPos, GameEvent.Context.of(state));
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, blockPos.getX() + 0.5, blockPos.getY() + 1.2, blockPos.getZ() + 0.5, 0, server.random.nextInt(4) / 24.0, 0, 0, 1);
            }
        }
    }
}
