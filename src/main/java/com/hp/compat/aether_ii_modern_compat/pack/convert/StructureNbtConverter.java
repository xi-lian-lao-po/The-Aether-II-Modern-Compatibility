package com.hp.compat.aether_ii_modern_compat.pack.convert;

import com.mojang.serialization.JsonOps;
import com.aetherteam.aetherii.compat.forge.ItemComponentsCompat;
import java.util.zip.GZIPInputStream;
import java.io.*;
import java.util.List;
import java.util.concurrent.Semaphore;
import net.minecraft.nbt.*;

public final class StructureNbtConverter {
    public static final int TARGET = 3465;
    private static final Semaphore DECODERS = new Semaphore(2, true);

    public byte[] convert(InputStream source) throws IOException {
        try {
            DECODERS.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Interrupted waiting for structure decoder");
        }
        try {
            CompoundTag root;
            try (var in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(source)))) {
                root = NbtIo.read(in, new NbtAccounter(128L << 20));
            }
            adapt(root);
            var bytes = new ByteArrayOutputStream();
            NbtIo.writeCompressed(root, bytes);
            return bytes.toByteArray();
        } finally {
            DECODERS.release();
        }
    }

    public void adapt(CompoundTag root) throws IOException {
        int version = root.getInt("DataVersion");
        if (version != 3955 && version != 3953 && version != 4440 && version != 4671 && version != 4790 && version != TARGET)
            throw new IOException("Unsupported structure version " + version);
        var palette = root.getList("palette", Tag.TAG_COMPOUND);
        if (palette.isEmpty()) throw new IOException("Missing structure palette");
        for (Tag tag : palette) require((CompoundTag)tag, "Name", Tag.TAG_STRING);
        require(root, "blocks", Tag.TAG_LIST);
        for (Tag tag : root.getList("blocks", Tag.TAG_COMPOUND)) {
            var block = (CompoundTag)tag;
            int state = block.getInt("state");
            if (state < 0 || state >= palette.size() || block.getList("pos", Tag.TAG_INT).size() != 3)
                throw new IOException("Invalid structure block: " + block);
            if (block.contains("nbt")) blockEntity(block.getCompound("nbt"), version);
        }
        for (Tag tag : root.getList("entities", Tag.TAG_COMPOUND)) {
            var entity = ((CompoundTag)tag).getCompound("nbt");
            require(entity, "id", Tag.TAG_STRING);
            if (entity.contains("fall_distance")) entity.putFloat("FallDistance", entity.getFloat("fall_distance"));
            if (entity.contains("attributes")) entity.put("Attributes",entity.get("attributes"));
            entity.remove("attributes");
            for (Tag value : entity.getList("Attributes", Tag.TAG_COMPOUND)) {
                var attr = (CompoundTag)value;
                String id = attr.getString("id");
                if (!id.isEmpty()) {
                    attr.putString("Name",id.replace("minecraft:", "minecraft:generic."));
                    attr.putDouble("Base",attr.getDouble("base"));
                    attr.remove("id");
                    attr.remove("base");
                }
            }
            if ("minecraft:item_frame".equals(entity.getString("id"))) {
                require(entity, "Facing", Tag.TAG_BYTE);
                require(entity.getCompound("Item"), "id", Tag.TAG_STRING);
                if (entity.contains("block_pos")) {
                    int[] pos = entity.getIntArray("block_pos");
                    if (pos.length != 3) throw new IOException("Invalid item frame anchor");
                    entity.putInt("TileX", pos[0]);
                    entity.putInt("TileY", pos[1]);
                    entity.putInt("TileZ", pos[2]);
                }
            }
        }
        for (Tag block : root.getList("blocks", Tag.TAG_COMPOUND))
            convertItems(((CompoundTag)block).getCompound("nbt"),false);
        for (Tag entity : root.getList("entities", Tag.TAG_COMPOUND))
            convertItems(((CompoundTag)entity).getCompound("nbt"),false);
        root.putInt("DataVersion", TARGET);
    }

    private static void convertItems(Tag node, boolean item) {
        if (node instanceof ListTag list) {
            for (Tag child : list) convertItems(child,item);
        } else if (node instanceof CompoundTag obj) {
            if (obj.contains("id",Tag.TAG_STRING) && (item || obj.contains("count",Tag.TAG_ANY_NUMERIC)))
                ItemComponentsCompat.downgradeStack(obj);
            if (obj.contains("components",Tag.TAG_COMPOUND)) {
                obj.merge(ItemComponentsCompat.toTag(obj.getCompound("components")));
                obj.remove("components");
            }
            for (String key : List.copyOf(obj.getAllKeys())) {
                boolean stack = switch (key) {
                    case "Item","item","Items","Inventory","HandItems","ArmorItems","SaddleItem","RecordItem" -> true;
                    default -> false;
                };
                convertItems(obj.get(key),stack);
            }
        }
    }

    private static void blockEntity(CompoundTag tag, int version) throws IOException {
        require(tag, "id", Tag.TAG_STRING);
        switch (tag.getString("id")) {
            case "minecraft:jigsaw" -> {
                for (String key : List.of("name", "target", "joint", "final_state", "pool")) require(tag, key, Tag.TAG_STRING);
                require(tag, "selection_priority", Tag.TAG_INT);
                require(tag, "placement_priority", Tag.TAG_INT);
            }
            case "minecraft:sign" -> {
                for (String key : List.of("front_text", "back_text")) {
                    var side = tag.getCompound(key);
                    require(side, "messages", Tag.TAG_LIST);
                    for (String lines : List.of("messages", "filtered_messages")) if (side.contains(lines)) {
                        var list = (ListTag)side.get(lines);
                        if (list.size() != 4) throw new IOException("Invalid sign text");
                        if (version > 3955) {
                            var flat = new ListTag();
                            for (var message : list)
                                flat.add(StringTag.valueOf(NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, message).toString()));
                            side.put(lines, flat);
                        }
                    }
                }
            }
            case "minecraft:structure_block" -> {
                require(tag, "mode", Tag.TAG_STRING);
                require(tag, "metadata", Tag.TAG_STRING);
                // 原有严格放置标志留在方块实体中供结构放置逻辑读取。
                if (tag.contains("strict")) require(tag, "strict", Tag.TAG_BYTE);
            }
            case "minecraft:barrel" -> require(tag, "LootTable", Tag.TAG_STRING);
            case "aether_ii:holystone_furnace", "aether_ii:holystone_smoker" -> {
                tag.putInt("BurnTime", tag.getInt("lit_time_remaining"));
                tag.putInt("CookTime", tag.getInt("cooking_time_spent"));
                tag.putInt("CookTimeTotal", tag.getInt("cooking_total_time"));
            }
            case "aether_ii:locked_block", "aether_ii:boss_doorway_block", "aether_ii:treasure_doorway_block" ->
                    require(tag, "copy_state", Tag.TAG_COMPOUND);
            case "aether_ii:wall_spawner", "aether_ii:sentry_trap" -> {
                require(tag, "SpawnData", Tag.TAG_COMPOUND);
                require(tag, "SpawnPotentials", Tag.TAG_LIST);
            }
        }
        for (Tag item : tag.getList("Items", Tag.TAG_COMPOUND)) require((CompoundTag)item, "id", Tag.TAG_STRING);
    }

    private static void require(CompoundTag tag, String key, int type) throws IOException {
        if (!tag.contains(key, type)) throw new IOException("Missing or invalid field " + key + " in " + tag.getString("id"));
    }
}
