package com.aetherteam.aetherii.data;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.block.FreezingBlock;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

import java.util.Map;

public class ReloadListeners {
    public static ResourceLocation RECIPE_CACHING = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "recipe_caching");

     
    public static void registerReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new RecipeReloadListener());
    }

    public static class RecipeReloadListener extends SimpleJsonResourceReloadListener {
        public RecipeReloadListener() {
            super(new com.google.gson.Gson(), "recipe");
        }

        /** 重置冻结配方方块缓存 */
        @Override
        protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
            FreezingBlock.cachedBlocks.clear();
            FreezingBlock.cachedResults.clear();
        }
    }
}
