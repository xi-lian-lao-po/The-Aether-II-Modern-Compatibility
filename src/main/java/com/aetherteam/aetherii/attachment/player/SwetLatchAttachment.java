package com.aetherteam.aetherii.attachment.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;

import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.entity.EntityUtil;
import com.aetherteam.aetherii.entity.monster.Swet;
import com.aetherteam.aetherii.network.packet.clientbound.SwetSyncPacket;
import com.google.common.collect.Lists;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.portal.DimensionTransition;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Iterator;
import java.util.List;

public class SwetLatchAttachment implements INBTSerializable<CompoundTag> {
    public static final ResourceLocation DEBUFFED_MOVEMENT_SPEED = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "player.debuff.swet_movement_speed");
    public static final int MAX_SWET_COUNT = 3;


    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag valueOutput = new CompoundTag();
        ListTag output = new ListTag();
        valueOutput.put("swets", output);
        try {
            for (Swet swet : this.getLatchedSwets()) {
                String id = swet.getEncodeId();
                if (id != null) {
                    CompoundTag element = new CompoundTag();
                    output.add(element);
                    element.putString("id", id);
                    swet.saveWithoutId(element);
                }
            }
        } catch (Throwable throwable) {
            CrashReport crashreport = CrashReport.forThrowable(throwable, "Saving entity NBT");
            CrashReportCategory crashreportcategory = crashreport.addCategory("Entity being saved");
            this.player.fillCrashReportCategory(crashreportcategory);
            throw new ReportedException(crashreport);
        }
        return valueOutput;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag valueInput) {
        ListTag list = valueInput.getList("swets", Tag.TAG_COMPOUND);

        this.getLatchedSwets().clear();
        list.forEach(element -> EntityType.create((CompoundTag) element, this.player.level()).ifPresent((entity) -> {
            if (entity instanceof Swet swet) {
                this.getLatchedSwets().add(swet);
                this.syncToClient = true;
            }
        }));
    }
    private final Player player;
    private final List<Swet> swets = Lists.newArrayList();
    private boolean syncToClient = false;

    public SwetLatchAttachment(Player player) {
        this.player = player;
    }

    public void postTickUpdate() {
        if (this.syncToClient) {
            if (!this.player.level().isClientSide()) {
                PacketDistributor.sendToAllPlayers(new SwetSyncPacket(this.player.getId(), this.serializeNBT(this.player.registryAccess())));


            }
            this.syncToClient = false;
        }
        this.handleSwetTick();
    }

    public void handleSwetTick() {
        AttributeInstance movementSpeedAttribute = this.player.getAttribute(Attributes.MOVEMENT_SPEED);
        double value = -0.15 * this.swets.size();
        if (movementSpeedAttribute != null) {
            if (!movementSpeedAttribute.hasModifier(DEBUFFED_MOVEMENT_SPEED) || movementSpeedAttribute.getModifier(DEBUFFED_MOVEMENT_SPEED).amount() != value) {
                if (value != 0.0F) {
                    movementSpeedAttribute.addOrUpdateTransientModifier(new AttributeModifier(DEBUFFED_MOVEMENT_SPEED, value, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                } else if (movementSpeedAttribute.hasModifier(DEBUFFED_MOVEMENT_SPEED)) {
                    movementSpeedAttribute.removeModifier(DEBUFFED_MOVEMENT_SPEED);
                }
            }
        }

        if (!this.getLatchedSwets().isEmpty()) {
            if (this.player.tickCount % 20 == 0) {
                this.player.level().playLocalSound(this.player, AetherIISoundEvents.ENTITY_SWET_LEECH.get(), SoundSource.HOSTILE, 1.0F, ((this.player.getRandom().nextFloat() - this.player.getRandom().nextFloat()) * 0.2F + 1.0F) * 0.8F);
            }
        }

        if (this.player.isInWater()) {
            this.detachSwets();
        }
        for (Iterator<Swet> iterator = this.getLatchedSwets().iterator(); iterator.hasNext(); ) {
            Swet swet = iterator.next();
            if (swet.processSucking(this.player)) {
                iterator.remove();
                this.spawnSwet(swet);
            }
        }
    }

    public void detachSwets() {
        if (!this.player.level().isClientSide()) {
            for (final Swet swet : this.getLatchedSwets()) {
                swet.setFoodSaturation(0);
                this.spawnSwet(swet);
            }
        }
        this.getLatchedSwets().clear();
        this.syncToClient = true;
    }

    public void detachSwet(final Swet swet) {
        this.getLatchedSwets().remove(swet);
        this.spawnSwet(swet);
        this.syncToClient = true;
    }

    public void spawnSwet(final Swet swet) {
        if (this.player.level() instanceof ServerLevel serverLevel) {
            // 从存档恢复时需校正实体所在维度
            if (swet.level() != serverLevel) {
                swet.changeDimension(new DimensionTransition(serverLevel, this.player.position(), this.player.getDeltaMovement(), this.player.getYRot(), this.player.getXRot(), DimensionTransition.DO_NOTHING));
            } else {
                swet.setPos(this.player.position());
                this.player.level().addFreshEntity(swet);
            }
        }
    }

    public void latchSwet(final Swet swet) {
        if (this.canLatchOn()) {
            this.getLatchedSwets().add(EntityUtil.clone(swet));
            swet.discard();
            this.syncToClient = true;
        }
    }

    public boolean canLatchOn() {
        return this.getLatchedSwets().size() < MAX_SWET_COUNT;
    }

    public List<Swet> getLatchedSwets() {
        return this.swets;
    }

}
