package com.aetherteam.aetherii.client.renderer.item.properties.select;

import com.aetherteam.aetherii.client.AetherIIClientExtensions.ClientComponents;

import org.jetbrains.annotations.Nullable;

import com.aetherteam.aetherii.entity.passive.Moa;
import com.aetherteam.aetherii.item.components.MoaEggType;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public interface SelectMoaEggType {
    class FeatherColor {

        @Nullable
        public static Moa.FeatherColor get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i, ItemDisplayContext itemDisplayContext) {
            MoaEggType moaEggType = ClientComponents.get(itemStack, ClientComponents.MOA_EGG_TYPE);
            return moaEggType != null ? moaEggType.featherColor() : null;
        }

    }

    class FeatherShape {

        @Nullable
        public static Moa.FeatherShape get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i, ItemDisplayContext itemDisplayContext) {
            MoaEggType moaEggType = ClientComponents.get(itemStack, ClientComponents.MOA_EGG_TYPE);
            return moaEggType != null ? moaEggType.featherShape() : null;
        }

    }

    class EyeColor {

        @Nullable
        public static Moa.EyeColor get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i, ItemDisplayContext itemDisplayContext) {
            MoaEggType moaEggType = ClientComponents.get(itemStack, ClientComponents.MOA_EGG_TYPE);
            return moaEggType != null ? moaEggType.eyeColor() : null;
        }

    }

    class KeratinColor {

        @Nullable
        public static Moa.KeratinColor get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i, ItemDisplayContext itemDisplayContext) {
            MoaEggType moaEggType = ClientComponents.get(itemStack, ClientComponents.MOA_EGG_TYPE);
            return moaEggType != null ? moaEggType.keratinColor() : null;
        }

    }
}
