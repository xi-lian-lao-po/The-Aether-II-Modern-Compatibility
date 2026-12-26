package com.aetherteam.aetherii.attachment.player;

import net.minecraft.core.HolderLookup;

import com.aetherteam.aetherii.entity.AetherIIEntityTypes;
import com.aetherteam.aetherii.entity.passive.Aerbunny;
import com.aetherteam.aetherii.network.packet.clientbound.RemountAerbunnyPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.Optional;

public class AerbunnyMountAttachment implements INBTSerializable<CompoundTag> {
    @Nullable
    private Aerbunny mountedAerbunny;
    private Optional<CompoundTag> mountedAerbunnyTag = Optional.empty();
    public AerbunnyMountAttachment() { }

    public void login(Player player) {
        this.remountAerbunny(player);
    }

    public void postTickUpdate(Player player) {
        this.checkToRemoveAerbunny(player);
    }

    /** 移除肩上的飞兔并保存实体数据，供重新挂载 */
    public void removeAerbunny() {
        if (this.getMountedAerbunny() != null) {
            CompoundTag valueoutput = new CompoundTag();
            Aerbunny aerbunny = this.getMountedAerbunny();
            aerbunny.saveAsPassenger(valueoutput);
            this.setMountedAerbunnyTag(Optional.of(valueoutput));
            aerbunny.stopRiding();
            aerbunny.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER);

        }
    }

    /** 进入世界时从存档恢复肩上的飞兔 */
    public void remountAerbunny(Player player) {
        if (this.getMountedAerbunnyTag().isPresent()) {
            if (!player.level().isClientSide()) {
                Aerbunny aerbunny = new Aerbunny(AetherIIEntityTypes.AERBUNNY.get(), player.level());
                CompoundTag valueInput = this.getMountedAerbunnyTag().get();
                aerbunny.load(valueInput);
                player.level().addFreshEntity(aerbunny);
                aerbunny.startRiding(player, true);
                this.setMountedAerbunny(aerbunny);
                if (player instanceof ServerPlayer serverPlayer) {
                    PacketDistributor.sendToPlayer(serverPlayer, new RemountAerbunnyPacket(player.getId(), aerbunny.getId()));
                }
            }
            this.setMountedAerbunnyTag(Optional.empty());
        }
    }

    /** 检查是否停止跟踪肩上的飞兔 */
    private void checkToRemoveAerbunny(Player player) {
        if (this.getMountedAerbunny() != null && (!this.getMountedAerbunny().isAlive() || !player.isAlive())) {
            this.setMountedAerbunny(null);
        }
    }

    public void setMountedAerbunny(@Nullable Aerbunny mountedAerbunny) {
        this.mountedAerbunny = mountedAerbunny;
    }

    /** 玩家肩上的飞兔 */
    @Nullable
    public Aerbunny getMountedAerbunny() {
        return this.mountedAerbunny;
    }

    public void setMountedAerbunnyTag(Optional<CompoundTag> mountedAerbunnyTag) {
        this.mountedAerbunnyTag = mountedAerbunnyTag;
    }

    /** 肩上飞兔的存档数据 */
    public Optional<CompoundTag> getMountedAerbunnyTag() {
        return this.mountedAerbunnyTag;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag valueOutput = new CompoundTag();
        if (this.mountedAerbunnyTag.isPresent()) {
            valueOutput.put("mounted_aerbunny", this.mountedAerbunnyTag.get());
        }
        return valueOutput;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag valueInput) {
        this.mountedAerbunnyTag = valueInput.contains("mounted_aerbunny", 10) ? Optional.of(valueInput.getCompound("mounted_aerbunny")) : Optional.empty();
    }
}
