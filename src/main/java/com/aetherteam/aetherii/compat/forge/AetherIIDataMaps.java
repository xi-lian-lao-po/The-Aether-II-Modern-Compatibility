package com.aetherteam.aetherii.compat.forge;

import com.google.gson.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.server.packs.resources.*;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.*;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class AetherIIDataMaps extends SimpleJsonResourceReloadListener {
    private static final Set<String> NAMES = Set.of("amber_hourglass_fuels","bucket_replacement","infected_blocks",
            "aether_grass_color","compostables","furnace_fuels");
    private static final Map<ItemLike,Float> PREVIOUS = new IdentityHashMap<>();
    private static final Map<ItemLike,Float> APPLIED = new IdentityHashMap<>();
    private static volatile Snapshot current = new Snapshot(new JsonObject());

    private AetherIIDataMaps() { super(new Gson(),"aether_ii_data_maps"); }
    public static void init() { MinecraftForge.EVENT_BUS.register(AetherIIDataMaps.class); }

    private record Match<T>(TagKey<T> tag, JsonElement value) {}
    private static final class Lookup<T> {
        private final Map<ResourceLocation,JsonElement> entries = new HashMap<>();
        private final List<Match<T>> groups = new ArrayList<>();
        Lookup(JsonObject root,String name,ResourceKey<Registry<T>> registry) {
            if (!root.has(name)) return;
            root.getAsJsonObject(name).entrySet().forEach(e -> {
                String key = e.getKey();
                if (key.startsWith("#")) groups.add(new Match<>(TagKey.create(registry,ResourceLocation.parse(key.substring(1))),e.getValue()));
                else entries.put(ResourceLocation.parse(key),e.getValue());
            });
        }
        JsonElement get(Holder<T> holder) {
            JsonElement value = holder.unwrapKey().map(k -> entries.get(k.location())).orElse(null);
            if (value != null) return value;
            for (var match : groups) if (holder.is(match.tag)) return match.value;
            return null;
        }
    }
    private static final class Snapshot {
        final String json;
        final Lookup<Item> amber, buckets, compost, fuels;
        final Lookup<Block> infected;
        final Lookup<Biome> colors;
        Snapshot(JsonObject root) {
            json = root.toString();
            amber = new Lookup<>(root,"amber_hourglass_fuels",Registries.ITEM);
            buckets = new Lookup<>(root,"bucket_replacement",Registries.ITEM);
            compost = new Lookup<>(root,"compostables",Registries.ITEM);
            fuels = new Lookup<>(root,"furnace_fuels",Registries.ITEM);
            infected = new Lookup<>(root,"infected_blocks",Registries.BLOCK);
            colors = new Lookup<>(root,"aether_grass_color",Registries.BIOME);
        }
    }

    @SubscribeEvent public static void add(AddReloadListenerEvent event) { event.addListener(new AetherIIDataMaps()); }
    @Override protected void apply(Map<ResourceLocation,JsonElement> data, ResourceManager resources, ProfilerFiller profiler) {
        JsonObject root = new JsonObject();
        for (String name : NAMES) {
            var file = data.get(ResourceLocation.fromNamespaceAndPath("aether_ii",name));
            if (file == null) throw new JsonParseException("Missing data map " + name);
            root.add(name,file.getAsJsonObject().getAsJsonObject("values"));
        }
        install(new Snapshot(root));
    }

    private static synchronized void install(Snapshot next) {
        var map = ComposterBlock.COMPOSTABLES;
        APPLIED.forEach((item,chance) -> {
            if (Float.compare(map.getFloat(item),chance)!=0) return;
            if (PREVIOUS.containsKey(item)) map.put(item,PREVIOUS.get(item).floatValue());
            else map.removeFloat(item);
        });
        APPLIED.clear();
        PREVIOUS.clear();
        for (Item item : BuiltInRegistries.ITEM) {
            var entry = next.compost.get(item.builtInRegistryHolder());
            if (entry == null) continue;
            float value = entry.getAsJsonObject().get("chance").getAsFloat();
            if (map.containsKey(item)) PREVIOUS.put(item,map.getFloat(item));
            map.put(item,value);
            APPLIED.put(item,value);
        }
        current = next;
    }

    static void receive(String json) {
        if (!current.json.equals(json)) install(new Snapshot(JsonParser.parseString(json).getAsJsonObject()));
    }
    public static void clear() { install(new Snapshot(new JsonObject())); }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event) { clear(); }
    @SubscribeEvent public static void sync(OnDatapackSyncEvent event) {
        var packet = new AetherIINetwork.SyncDataMapsPacket(current.json);
        for (var player : event.getPlayers()) AetherIINetwork.sendToPlayer(player,packet);
    }
    @SubscribeEvent public static void fuel(FurnaceFuelBurnTimeEvent event) {
        int time = furnaceFuel(event.getItemStack());
        if (time > 0) event.setBurnTime(time);
    }
    public static int furnaceFuel(ItemStack stack) {
        var entry = current.fuels.get(stack.getItemHolder());
        return entry == null ? 0 : entry.getAsJsonObject().get("burn_time").getAsInt();
    }
    public static int amberHourglassFuel(ItemStack stack) {
        var entry = current.amber.get(stack.getItemHolder());
        return entry == null ? 0 : entry.getAsJsonObject().get("power_time").getAsInt();
    }
    public static Optional<Item> bucketReplacement(Item item) {
        var entry = current.buckets.get(item.builtInRegistryHolder());
        return entry == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(
                ResourceLocation.parse(entry.getAsJsonObject().get("item").getAsString()));
    }
    public static Optional<Block> infectedBlock(Block block) {
        var entry = current.infected.get(block.builtInRegistryHolder());
        return entry == null ? Optional.empty() : BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.parse(entry.getAsJsonObject().get("block").getAsString()));
    }
    public static int grassColor(Holder<Biome> biome, int fallback) {
        var entry = current.colors.get(biome);
        return entry == null ? fallback : entry.getAsInt();
    }
}
