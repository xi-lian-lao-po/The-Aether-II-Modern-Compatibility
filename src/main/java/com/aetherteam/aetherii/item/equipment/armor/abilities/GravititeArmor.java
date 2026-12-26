package com.aetherteam.aetherii.item.equipment.armor.abilities;

import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;
import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.attachment.player.AbilityBehaviorAttachment;
import com.aetherteam.aetherii.item.equipment.EquipmentUtil;
import com.aetherteam.aetherii.mixin.mixins.common.accessor.LivingEntityAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public interface GravititeArmor {
    ResourceLocation GRAVITITE_FALL_DAMAGE_SUPPRESSION = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "armor_set.ability.gravitite.fall_damage_suppression");

    static void updatePlayerAttributes(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.START) return;
        if (AetherIIAttachments.get(event.player, AetherIIDataAttachments.ABILITY_BEHAVIOR).isGravititeJumpUsed()
                && !EquipmentUtil.hasArmorAbility(event.player, AetherIITags.Items.GRAVITITE_ARMOR)) {
            AetherIIAttachments.get(event.player, AetherIIDataAttachments.ABILITY_BEHAVIOR).setGravititeJumpUsed(false);
            AetherIIAttachments.sync(event.player, AetherIIDataAttachments.ABILITY_BEHAVIOR);
        }
    }

    static void playerFall(LivingFallEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (EquipmentUtil.hasArmorAbility(livingEntity, AetherIITags.Items.GRAVITITE_ARMOR)) {
            if (livingEntity.fallDistance < 8) {
                event.setDistance(0);
            } else {
                event.setDamageMultiplier(event.getDamageMultiplier() * 0.5F);
            }
        }
    }

    static void playerUpdate(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        Player player = event.player;
        LivingEntityAccessor accessor = (LivingEntityAccessor) player;
        AbilityBehaviorAttachment attachment = AetherIIAttachments.get(player, AetherIIDataAttachments.ABILITY_BEHAVIOR);
        boolean isFluid = player.isInWater()  ;
        if (isFluid) {
            accessor.aether$setNoJumpDelay(6);
        }

        if (attachment.isGravititeJumpUsed()) {
            if (isFluid || player.onGround()) {
                attachment.setGravititeJumpUsed(false);
                AetherIIAttachments.sync(player, AetherIIDataAttachments.ABILITY_BEHAVIOR);
            }
        }

        if (!player.onGround() && !isFluid && accessor.aether$isJumping() && accessor.aether$getNoJumpDelay() == 0 && EquipmentUtil.hasArmorAbility(player, AetherIITags.Items.GRAVITITE_ARMOR) && !attachment.isGravititeJumpUsed()) {
            float f = accessor.callGetJumpPower() * 1.25F;
            if (!(f <= 1.0E-5F)) {
                Vec3 vec3 = player.getDeltaMovement();
                player.setDeltaMovement(vec3.x, f, vec3.z);
                if (player.isSprinting()) {
                    float f1 = player.getYRot() * (float) (Math.PI / 180.0);
                    player.addDeltaMovement(new Vec3((double) (-Mth.sin(f1)) * 0.2, 0.0, (double) Mth.cos(f1) * 0.2));
                }
                player.hurtMarked = true;
            }
            accessor.aether$setNoJumpDelay(10);
            attachment.setGravititeJumpUsed(true);
            AetherIIAttachments.sync(player, AetherIIDataAttachments.ABILITY_BEHAVIOR);
        }
    }
}
