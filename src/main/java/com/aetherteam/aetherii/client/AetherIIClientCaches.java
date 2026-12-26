package com.aetherteam.aetherii.client;

import com.aetherteam.aetherii.blockentity.MuralBlockEntity;
import com.aetherteam.aetherii.blockentity.MuralSection;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AetherIIClientCaches {
    public static final Map<MuralBlockEntity.MuralData, List<BakedQuad>> CACHED_MURAL_BLOCK_PARTS = new ConcurrentHashMap<>();
    public static final Map<MuralSection, List<BakedQuad>> CACHED_MURAL_ITEM_PARTS = new ConcurrentHashMap<>();
    public static RecipeManager CLIENT_CACHES;

    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) { // 资源包可能改变纹理坐标，重载时清空缓存
        com.aetherteam.aetherii.client.sprite.AetherIISpriteSourceTypes.registerSpriteSourceTypes();
        AetherIIAtlases.registerAtlases();
        com.aetherteam.aetherii.client.renderer.AetherIIRenderTypes.registerRenderBuffers();
        event.registerReloadListener( (ResourceManagerReloadListener) resourceManager -> {
            com.aetherteam.aetherii.client.renderer.entity.model.FrameModel.reloadAnimations(resourceManager);
            AetherIIClientExtensions.clearModels();
            CACHED_MURAL_BLOCK_PARTS.clear();
            CACHED_MURAL_ITEM_PARTS.clear();
        });
    }

    public static void onDatapackSync(OnDatapackSyncEvent event) { // 清理旧的注册表引用，避免内存泄漏
        CACHED_MURAL_BLOCK_PARTS.clear();
        CACHED_MURAL_ITEM_PARTS.clear();
    }

    public static void onReceiveRecipes(RecipesUpdatedEvent event) {
        CLIENT_CACHES = event.getRecipeManager();
    }
}
