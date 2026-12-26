package com.aetherteam.aetherii.compat.forge;

import com.google.gson.JsonObject;
import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.*;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;

public final class GuiSpriteHelper implements ResourceManagerReloadListener {
    private static final Map<ResourceLocation,Sprite> CACHE = new ConcurrentHashMap<>();
    private static final MetadataSectionSerializer<JsonObject> GUI = new MetadataSectionSerializer<>() {
        public String getMetadataSectionName() { return "gui"; }
        public JsonObject fromJson(JsonObject object) { return object; }
    };

    public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new GuiSpriteHelper());
    }

    @Override public void onResourceManagerReload(ResourceManager resources) { CACHE.clear(); }

    private record Sprite(ResourceLocation path, String type, int width, int height,
                          int left, int right, int top, int bottom, boolean stretchInner) {}

    private static int number(JsonObject obj, String key, int fallback) {
        return obj.has(key) ? obj.get(key).getAsInt() : fallback;
    }

    private static Sprite load(ResourceLocation id) {
        ResourceLocation path = ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/gui/sprites/" + id.getPath() + ".png");
        try {
            var resource = Minecraft.getInstance().getResourceManager().getResourceOrThrow(path);
            try (var in = new DataInputStream(resource.open())) {
                if (in.readLong()!=0x89504e470d0a1a0aL || in.readInt()!=13 || in.readInt()!=0x49484452)
                    throw new IOException("Invalid sprite header");
                int width = in.readInt(), height = in.readInt();
                var scaling = resource.metadata().getSection(GUI).map(o -> o.getAsJsonObject("scaling")).orElseGet(JsonObject::new);
                String type = scaling.has("type") ? scaling.get("type").getAsString() : "stretch";
                width = number(scaling,"width",width);
                height = number(scaling,"height",height);
                var border = scaling.get("border");
                var sides = border instanceof JsonObject o ? o : new JsonObject();
                int all = border != null && border.isJsonPrimitive() ? border.getAsInt() : 0;
                int l = number(sides,"left",all), r = number(sides,"right",all);
                int t = number(sides,"top",all), b = number(sides,"bottom",all);
                if (width <= 0 || height <= 0 || Math.min(Math.min(l,r),Math.min(t,b)) < 0
                        || (long)l+r >= width || (long)t+b >= height) throw new IOException("Invalid sprite bounds");
                return new Sprite(path,type,width,height,l,r,t,b,scaling.has("stretch_inner") && scaling.get("stretch_inner").getAsBoolean());
            }
        } catch (IOException | RuntimeException error) {
            com.mojang.logging.LogUtils.getLogger().warn("Cannot read GUI sprite {}", path, error);
            return new Sprite(path,"stretch",16,16,0,0,0,0,false);
        }
    }

    public static void blitSprite(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h) {
        blitSprite(g,id,w,h,0,0,x,y,w,h);
    }

    public static void blitSprite(GuiGraphics g, ResourceLocation id, int width, int height, int u, int v,
                                  int x, int y, int w, int h) {
        if (w<=0 || h<=0 || width<=0 || height<=0) return;
        Sprite s = CACHE.computeIfAbsent(id,GuiSpriteHelper::load);
        if (s.type.equals("stretch")) {
            g.blit(s.path,x,y,(float)u,(float)v,w,h,width,height);
            return;
        }
        boolean clip = u!=0 || v!=0 || width!=w || height!=h;
        if (clip) g.enableScissor(x,y,x+w,y+h);
        try {
            if (s.type.equals("tile")) {
                region(g,s,x-u,y-v,width,height,0,0,s.width,s.height,false);
            } else {
                int l = Math.min(s.left,width/2), r = Math.min(s.right,width/2);
                int t = Math.min(s.top,height/2), b = Math.min(s.bottom,height/2);
                int[] xs = {0,l,width-r,width}, ys = {0,t,height-b,height};
                int[] us = {0,l,s.width-r,s.width}, vs = {0,t,s.height-b,s.height};
                for (int i=0; i<3; i++) for (int j=0; j<3; j++) {
                    region(g,s,x-u+xs[i],y-v+ys[j],xs[i+1]-xs[i],ys[j+1]-ys[j],
                            us[i],vs[j],us[i+1]-us[i],vs[j+1]-vs[j],s.stretchInner);
                }
            }
        } finally {
            if (clip) g.disableScissor();
        }
    }

    private static void region(GuiGraphics g, Sprite s, int x, int y, int w, int h,
                               int u, int v, int sw, int sh, boolean stretch) {
        if (w<=0 || h<=0 || sw<=0 || sh<=0) return;
        if (stretch) {
            g.blit(s.path,x,y,w,h,(float)u,(float)v,sw,sh,s.width,s.height);
            return;
        }
        for (int dx=0; dx<w; dx+=sw) for (int dy=0; dy<h; dy+=sh)
            g.blit(s.path,x+dx,y+dy,(float)u,(float)v,Math.min(sw,w-dx),Math.min(sh,h-dy),s.width,s.height);
    }
}
