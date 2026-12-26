package com.aetherteam.aetherii.attachment.living;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import net.minecraft.nbt.CompoundTag;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.client.particle.AetherIIParticleTypes;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import com.aetherteam.aetherii.entity.attributes.AetherIIAttributes;
import com.aetherteam.aetherii.integration.AccessoryUtil;
import com.aetherteam.aetherii.inventory.container.AccessoryContainer;
import com.aetherteam.aetherii.item.equipment.weapons.TieredShieldItem;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.AbstractArrowAccessor;
import com.aetherteam.aetherii.network.packet.clientbound.DamageTypeParticlePacket;
import com.aetherteam.aetherii.network.packet.clientbound.ResistanceKnockbackPacket;
import com.google.common.util.concurrent.AtomicDouble;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.INBTSerializable;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;

public class DamageSystemAttachment implements INBTSerializable<CompoundTag> {
    private float criticalDamageModifier = 1.0F;
    private double shieldEndurance = 0;
    private int resistantEntity = -1;

    public static final StreamCodec<FriendlyByteBuf, DamageSystemAttachment> STREAM_CODEC = StreamCodec.of((b, v) -> {
        AetherIIPacketHandler.DOUBLE.encode(b, v.getShieldEndurance());
    }, b -> new DamageSystemAttachment(AetherIIPacketHandler.DOUBLE.decode(b)));

    protected DamageSystemAttachment(double shieldEndurance) {
        this.shieldEndurance = shieldEndurance;
    }

    public DamageSystemAttachment() { }

    public void onJoinLevel(Player player) {
        DamageSystemAttachment attachment = AetherIIAttachments.get(player, AetherIIDataAttachments.DAMAGE_SYSTEM);
        double maxEndurance = AetherIIAttributes.getMaxEndurance(player);
        if (attachment.shieldEndurance == 0) {
            attachment.setShieldEndurance(maxEndurance);
            AetherIIAttachments.sync(player, AetherIIDataAttachments.DAMAGE_SYSTEM);
        }
    }

    public void postTickUpdate(LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {

            this.restoreShieldEndurance(player);
        }
    }

    public void restoreShieldEndurance(Player player) {
        if (!player.level().isClientSide()) {
            DamageSystemAttachment attachment = AetherIIAttachments.get(player, AetherIIDataAttachments.DAMAGE_SYSTEM);
            double maxEndurance = AetherIIAttributes.getMaxEndurance(player);
            double recovery = player.getAttributeValue(AetherIIAttributes.ENDURANCE_RECOVERY.get());
            if (attachment.getShieldEndurance() < maxEndurance && attachment.getShieldEndurance() > 0 && !player.isBlocking()) {
                attachment.setShieldEndurance(Math.min(maxEndurance, attachment.getShieldEndurance() + recovery));
                AetherIIAttachments.sync(player, AetherIIDataAttachments.DAMAGE_SYSTEM);
            }
        }
    }

    public void buildUpShieldStun(LivingEntity entity, Entity source, double damage) {
        if (entity instanceof Player player && player.getUseItem().is(Tags.Items.TOOLS_SHIELDS)) {
            if (source != null && source.getType().is(AetherIITags.EntityTypes.AETHER_MOBS)) {
                double maxEndurance = AetherIIAttributes.getMaxEndurance(player);
                double endurance = player.getAttributeValue(AetherIIAttributes.BLOCKING_STRENGTH.get());

                damage *= 10;
                endurance = damage - (damage * endurance);

                if (!(entity.getUseItem().getItem() instanceof TieredShieldItem)) {
                    endurance = maxEndurance / 2;
                }

                if (!player.level().isClientSide()) {
                    this.setShieldEndurance(Math.max(0, this.getShieldEndurance() - endurance));
                    AetherIIAttachments.sync(player, AetherIIDataAttachments.DAMAGE_SYSTEM);
                }
                if (this.getShieldEndurance() <= 0) {
                    player.level().registryAccess().registryOrThrow(Registries.ITEM).getTagOrEmpty(Tags.Items.TOOLS_SHIELDS).forEach((item) -> player.getCooldowns().addCooldown(item.value(), 300));
                    player.stopUsingItem();
                }
                if (player.level() instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
                    AccessoryUtil.getFirst(player, AccessoryContainer.SlotType.HANDWEAR).ifPresent((stack) -> {
                        ItemStack copyStack = stack.copy();
                        stack.hurtAndBreak(1, serverPlayer, p -> AccessoryUtil.breakAccessory(copyStack.getItem(), copyStack, serverPlayer));
                    });
                }
            }
        }
    }

    public float getDamageTypeModifiedValue(LivingEntity target, DamageSource source, double damage) {
        if (source.typeHolder().is(AetherIITags.DamageTypes.TYPED)) {
            Entity directEntity = source.getDirectEntity();

            double slashDefense = target.getAttributes().hasAttribute(AetherIIAttributes.SLASH_RESISTANCE.get()) ? target.getAttributeValue(AetherIIAttributes.SLASH_RESISTANCE.get()) : 0.0;
            double impactDefense = target.getAttributes().hasAttribute(AetherIIAttributes.IMPACT_RESISTANCE.get()) ? target.getAttributeValue(AetherIIAttributes.IMPACT_RESISTANCE.get()) : 0.0;
            double pierceDefense = target.getAttributes().hasAttribute(AetherIIAttributes.PIERCE_RESISTANCE.get()) ? target.getAttributeValue(AetherIIAttributes.PIERCE_RESISTANCE.get()) : 0.0;

            double baseDamage = Attributes.ATTACK_DAMAGE.getDefaultValue();
            AtomicDouble slashDamage = new AtomicDouble(0);
            AtomicDouble impactDamage = new AtomicDouble(0);
            AtomicDouble pierceDamage = new AtomicDouble(0);

            if (slashDefense != 0 || impactDefense != 0 || pierceDefense != 0) {
                if (source.getDirectEntity() instanceof LivingEntity livingEntity && !livingEntity.getMainHandItem().isEmpty()) {
                    baseDamage = livingEntity.getAttributeValue(Attributes.ATTACK_DAMAGE);
                    AttributeInstance damageAttribute = livingEntity.getAttribute(Attributes.ATTACK_DAMAGE);
                    if (damageAttribute != null) {
                        AttributeModifier damageModifier = damageAttribute.getModifier(java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"));
                        if (damageModifier != null) {
                            baseDamage -= damageModifier.getAmount();
                        }
                    }
                    slashDamage.set(livingEntity.getAttributes().hasAttribute(AetherIIAttributes.SLASH_DAMAGE.get()) ? livingEntity.getAttributeValue(AetherIIAttributes.SLASH_DAMAGE.get()) : 0.0);
                    impactDamage.set(livingEntity.getAttributes().hasAttribute(AetherIIAttributes.IMPACT_DAMAGE.get()) ? livingEntity.getAttributeValue(AetherIIAttributes.IMPACT_DAMAGE.get()) : 0.0);
                    pierceDamage.set(livingEntity.getAttributes().hasAttribute(AetherIIAttributes.PIERCE_DAMAGE.get()) ? livingEntity.getAttributeValue(AetherIIAttributes.PIERCE_DAMAGE.get()) : 0.0);
                } else if (source.getDirectEntity() instanceof AbstractArrow abstractArrow && source.getEntity() instanceof LivingEntity && abstractArrow.getPersistentData().contains("aether_ii:weapon")) {
                    ItemStack weapon = ItemStack.of(abstractArrow.getPersistentData().getCompound("aether_ii:weapon"));
                    var modifiers = weapon.getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                    baseDamage = ((AbstractArrowAccessor) abstractArrow).aether$getBaseDamage();
                    modifiers.forEach( (attribute, modifier) -> {
                        if (attribute != null) {
                            if (AetherIIAttributes.SLASH_RANGED_DAMAGE.get() == attribute) {
                                slashDamage.set(modifier.getAmount());
                            } else if (AetherIIAttributes.IMPACT_RANGED_DAMAGE.get() == attribute) {
                                impactDamage.set(modifier.getAmount());
                            } else if (AetherIIAttributes.PIERCE_RANGED_DAMAGE.get() == attribute) {
                                pierceDamage.set(modifier.getAmount());
                            }
                        }
                    });
                }
                if (slashDamage.get() != 0 || impactDamage.get() != 0 || pierceDamage.get() != 0) {
                    this.createFeedback(directEntity, target, slashDamage.get(), slashDefense, AetherIIParticleTypes.SLASH_DAMAGE.get(), AetherIISoundEvents.PLAYER_SLASH_DAMAGE_CORRECT.get(), AetherIISoundEvents.PLAYER_SLASH_DAMAGE_INCORRECT.get());
                    this.createFeedback(directEntity, target, impactDamage.get(), impactDefense, AetherIIParticleTypes.IMPACT_DAMAGE.get(), AetherIISoundEvents.PLAYER_IMPACT_DAMAGE_CORRECT.get(), AetherIISoundEvents.PLAYER_IMPACT_DAMAGE_INCORRECT.get());
                    this.createFeedback(directEntity, target, pierceDamage.get(), pierceDefense, AetherIIParticleTypes.PIERCE_DAMAGE.get(), AetherIISoundEvents.PLAYER_PIERCE_DAMAGE_CORRECT.get(), AetherIISoundEvents.PLAYER_PIERCE_DAMAGE_INCORRECT.get());

                    double slashCalculation = slashDamage.get() > 0.0 ? Math.max(slashDamage.get() - slashDefense, 0.0) : 0.0;
                    double impactCalculation = impactDamage.get() > 0.0 ? Math.max(impactDamage.get() - impactDefense, 0.0) : 0.0;
                    double pierceCalculation = pierceDamage.get() > 0.0 ? Math.max(pierceDamage.get() - pierceDefense, 0.0) : 0.0;

                    damage = Math.max(baseDamage + slashCalculation + impactCalculation + pierceCalculation, baseDamage);

                    if (directEntity instanceof Player player) {
                        damage *= AetherIIAttachments.get(player, AetherIIDataAttachments.DAMAGE_SYSTEM).getCriticalDamageModifier();
                        damage *= player.getAttackStrengthScale(0.5F);

                        AetherIIAttachments.get(player, AetherIIDataAttachments.DAMAGE_SYSTEM).setCriticalDamageModifier(1.0F);
                    }
                } else {
                    double defense = Math.max(slashDefense, Math.max(impactDefense, pierceDefense));
                    damage = Math.max(damage - defense, baseDamage);
                }
            }
        }
        return (float) damage;
    }

    private void createFeedback(Entity source, Entity target, double damage, double defense, SimpleParticleType particleType, SoundEvent correct, SoundEvent incorrect) {
        if (damage > 0) {
            if (defense > 0) {
                this.resistantEntity = target.getId();
                if (source instanceof ServerPlayer serverPlayer) {
                    AetherIINetwork.sendToPlayer(serverPlayer, new ResistanceKnockbackPacket(serverPlayer.getId(), target.getId()));
                }
                source.level().playSound(null, source.getX(), source.getY(), source.getZ(), incorrect, source.getSoundSource(), 1.0F, 1.0F);
            } else if (defense < 0) {
                this.resistantEntity = -1;
                if (source.level() instanceof ServerLevel serverLevel) {
                    for (ServerPlayer viewer : serverLevel.players()) {
                    if (viewer.distanceToSqr(source) < 225.0) AetherIINetwork.sendToPlayer(viewer, new DamageTypeParticlePacket(target.getId(), particleType));
                }
                }
                source.level().playSound(null, source.getX(), source.getY(), source.getZ(), correct, source.getSoundSource(), 1.0F, 1.0F);
            }
        }
    }

    public boolean cancelKnockback(LivingEntity entity) {
        if (entity.getId() == this.resistantEntity) {
            this.resistantEntity = -1;
            return true;
        }
        return false;

    }

    public void setCriticalDamageModifier(float criticalDamageModifier) {
        this.criticalDamageModifier = criticalDamageModifier;
    }

    public float getCriticalDamageModifier() {
        return this.criticalDamageModifier;
    }

    public void setShieldEndurance(double shieldEndurance) {
        this.shieldEndurance = shieldEndurance;
    }

    public double getShieldEndurance() {
        return this.shieldEndurance;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag valueOutput = new CompoundTag();
        valueOutput.putDouble("shield_endurance", this.shieldEndurance);
        return valueOutput;
    }

    @Override
    public void deserializeNBT(CompoundTag valueInput) {
        this.setShieldEndurance(valueInput.getDouble("shield_endurance"));
    }
}
