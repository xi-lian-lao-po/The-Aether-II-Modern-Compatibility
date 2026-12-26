package com.aetherteam.aetherii.block;

import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import com.aetherteam.aetherii.client.sound.AetherIISoundEvents;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class AetherIIFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES = RegistryCompat.create(ForgeRegistries.Keys.FLUID_TYPES);

    public static final RegistryObject<FluidType> ALKAHEST_TYPE = FLUID_TYPES.register("alkahest", () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.aether_ii.alkahest")
                    .canExtinguish(false)
                    .supportsBoating(false)
                    .pathType(BlockPathTypes.DAMAGE_CAUTIOUS)
                    .adjacentPathType(null)
                    .lightLevel(8)
            ) {
                @Override
                public net.minecraft.sounds.SoundEvent getSound(net.minecraftforge.common.SoundAction action) {
                    if (action == SoundActions.BUCKET_FILL) return AetherIISoundEvents.ITEM_ARKENIUM_CANISTER_FILL_ALKAHEST.get();
                    if (action == SoundActions.BUCKET_EMPTY) return AetherIISoundEvents.ITEM_ARKENIUM_CANISTER_EMPTY_ALKAHEST.get();
                    return super.getSound(action);
                }

                @Override
                public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> consumer) {
                    com.aetherteam.aetherii.client.AetherIIClientExtensions.initializeFluid("alkahest", consumer);
                }
            }
    );
}
