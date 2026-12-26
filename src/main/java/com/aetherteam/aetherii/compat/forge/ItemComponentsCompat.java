package com.aetherteam.aetherii.compat.forge;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;

public final class ItemComponentsCompat {
    private static final String ROOT = AetherIIItemData.ROOT;
    private static final Map<String,String> DIRECT = Map.ofEntries(
            Map.entry("damage","Damage"), Map.entry("repair_cost","RepairCost"),
            Map.entry("custom_model_data","CustomModelData"), Map.entry("block_entity_data","BlockEntityTag"),
            Map.entry("entity_data","EntityTag"), Map.entry("trim","Trim"), Map.entry("map_id","map"),
            Map.entry("block_state","BlockStateTag"), Map.entry("instrument","instrument"),
            Map.entry("fireworks","Fireworks"), Map.entry("firework_explosion","Explosion"),
            Map.entry("debug_stick_state","DebugProperty"), Map.entry("recipes","Recipes"));

    public static CompoundTag toTag(JsonObject components) {
        CompoundTag tag = new CompoundTag();
        components.entrySet().forEach(e -> write(tag,e.getKey(),fromJson(e.getValue())));
        return tag;
    }

    public static CompoundTag toTag(CompoundTag components) {
        CompoundTag tag = new CompoundTag();
        for (String id : components.getAllKeys()) write(tag,id,components.get(id).copy());
        return tag;
    }

    private static Tag fromJson(JsonElement value) {
        if (value instanceof JsonObject obj) {
            CompoundTag result = new CompoundTag();
            obj.entrySet().forEach(e -> result.put(e.getKey(),fromJson(e.getValue())));
            return result;
        }
        if (value instanceof JsonArray arr) {
            ListTag list = new ListTag();
            for (var el : arr) if (!list.add(fromJson(el))) throw new JsonParseException("Mixed component list");
            return list;
        }
        var p = value.getAsJsonPrimitive();
        if (p.isBoolean()) return ByteTag.valueOf(p.getAsBoolean());
        if (p.isString()) return StringTag.valueOf(p.getAsString());
        try { return IntTag.valueOf(p.getAsBigDecimal().intValueExact()); }
        catch (ArithmeticException ex) { return DoubleTag.valueOf(p.getAsDouble()); }
    }

    private static CompoundTag child(CompoundTag tag, String key) {
        if (!tag.contains(key,Tag.TAG_COMPOUND)) tag.put(key,new CompoundTag());
        return tag.getCompound(key);
    }

    private static String text(Tag tag) {
        if (tag instanceof StringTag) {
            String value = tag.getAsString();
            if (value.startsWith("{") || value.startsWith("[") || value.startsWith("\"")) return value;
        }
        return NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE,tag).toString();
    }

    private static void write(CompoundTag tag, String id, Tag raw) {
        if (!id.startsWith("minecraft:")) {
            child(tag,ROOT).put(id,raw);
            return;
        }
        String key = id.substring(10);
        CompoundTag obj = raw instanceof CompoundTag c ? c : new CompoundTag();
        if (DIRECT.containsKey(key)) {
            if (key.equals("block_entity_data") && tag.contains("BlockEntityTag"))
                child(tag,"BlockEntityTag").merge(obj);
            else tag.put(DIRECT.get(key),raw);
        } else switch (key) {
            case "custom_data" -> tag.merge(obj);
            case "item_name","custom_name" -> {
                var display = child(tag,"display");
                if (key.equals("custom_name") || !display.contains("Name")) display.putString("Name",text(raw));
                if (key.equals("item_name")) child(tag,ROOT).put(id,raw);
            }
            case "lore" -> {
                ListTag lines = new ListTag();
                for (Tag line : (ListTag)raw) lines.add(StringTag.valueOf(text(line)));
                child(tag,"display").put("Lore",lines);
            }
            case "dyed_color" -> child(tag,"display").putInt("color", raw instanceof NumericTag n ? n.getAsInt() : obj.getInt("rgb"));
            case "unbreakable" -> tag.putBoolean("Unbreakable",true);
            case "enchantments","stored_enchantments" -> {
                var levels = obj.contains("levels") ? obj.getCompound("levels") : obj;
                ListTag list = new ListTag();
                for (String name : levels.getAllKeys()) {
                    CompoundTag e = new CompoundTag();
                    e.putString("id",name);
                    e.putShort("lvl",levels.getShort(name));
                    list.add(e);
                }
                tag.put(key.equals("enchantments") ? "Enchantments" : "StoredEnchantments",list);
            }
            case "attribute_modifiers" -> {
                var modifiers = raw instanceof ListTag l ? l : obj.getList("modifiers",Tag.TAG_COMPOUND);
                ListTag legacy = new ListTag();
                for (Tag entry : modifiers) {
                    CompoundTag m = (CompoundTag)entry;
                    String type = m.getString("type");
                    if (type.startsWith("minecraft:") && !type.contains(".")) type = "minecraft:generic." + type.substring(10);
                    String slot = m.getString("slot");
                    List<String> slots = switch (slot) {
                        case "hand" -> List.of("mainhand","offhand");
                        case "armor" -> List.of("feet","legs","chest","head");
                        default -> List.of(slot);
                    };
                    for (String part : slots) {
                        CompoundTag attr = new CompoundTag();
                        attr.putString("AttributeName",type);
                        attr.putString("Name",m.getString("id"));
                        attr.putUUID("UUID", m.hasUUID("aether_ii_uuid") ? m.getUUID("aether_ii_uuid") : UUID.nameUUIDFromBytes((m.getString("id") + "/" + part).getBytes(StandardCharsets.UTF_8)));
                        attr.putDouble("Amount",m.getDouble("amount"));
                        attr.putInt("Operation", switch (m.getString("operation")) {
                            case "add_value" -> 0;
                            case "add_multiplied_base" -> 1;
                            case "add_multiplied_total" -> 2;
                            default -> throw new IllegalArgumentException("Invalid operation " + m);
                        });
                        if (!part.isEmpty() && !part.equals("any")) attr.putString("Slot",part);
                        legacy.add(attr);
                    }
                }
                tag.put("AttributeModifiers",legacy);
            }
            case "charged_projectiles","bundle_contents","container" -> {
                ListTag stacks = new ListTag();
                for (Tag value : (ListTag)raw) {
                    CompoundTag stack = (CompoundTag)value;
                    if (key.equals("container")) {
                        stack = stack.getCompound("item");
                        stack.putByte("Slot",((CompoundTag)value).getByte("slot"));
                    }
                    downgradeStack(stack);
                    stacks.add(stack);
                }
                if (key.equals("container")) child(tag,"BlockEntityTag").put("Items",stacks);
                else if (key.equals("charged_projectiles")) {
                    tag.put("ChargedProjectiles",stacks);
                    tag.putBoolean("Charged",!stacks.isEmpty());
                } else tag.put("Items",stacks);
            }
            case "potion_contents" -> {
                if (raw instanceof StringTag) tag.put("Potion",raw);
                if (obj.contains("potion")) tag.put("Potion",obj.get("potion"));
                if (obj.contains("custom_color")) tag.put("CustomPotionColor",obj.get("custom_color"));
                if (obj.contains("custom_effects")) {
                    ListTag effects = new ListTag();
                    for (Tag effect : obj.getList("custom_effects",Tag.TAG_COMPOUND)) effects.add(effect((CompoundTag)effect));
                    tag.put("CustomPotionEffects",effects);
                }
            }
            case "written_book_content","writable_book_content" -> {
                ListTag pages = new ListTag();
                for (Tag page : (ListTag)obj.get("pages")) {
                    Tag value = page instanceof CompoundTag c && c.contains("raw") ? c.get("raw") : page;
                    pages.add(StringTag.valueOf(key.startsWith("written") ? text(value) : value.getAsString()));
                }
                tag.put("pages",pages);
                for (String field : List.of("author","generation","resolved","title")) if (obj.contains(field))
                    tag.put(field,obj.contains(field,Tag.TAG_COMPOUND) ? obj.getCompound(field).get("raw") : obj.get(field));
            }
            case "hide_additional_tooltip" -> tag.putInt("HideFlags",tag.getInt("HideFlags") | 32);
            case "hide_tooltip" -> {
                tag.putInt("HideFlags",255);
                child(tag,ROOT).put(id,raw);
            }
            default -> child(tag,ROOT).put(id,raw);
        }
        if (obj.contains("show_in_tooltip") && !obj.getBoolean("show_in_tooltip")) {
            int flag = switch (key) {
                case "enchantments" -> 1;
                case "attribute_modifiers" -> 2;
                case "unbreakable" -> 4;
                case "can_break" -> 8;
                case "can_place_on" -> 16;
                case "stored_enchantments" -> 32;
                case "dyed_color" -> 64;
                case "trim" -> 128;
                default -> 0;
            };
            tag.putInt("HideFlags",tag.getInt("HideFlags") | flag);
        }
    }

    private static CompoundTag effect(CompoundTag data) {
        var result = new CompoundTag();
        var effect = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(
                net.minecraft.resources.ResourceLocation.parse(data.getString("id")));
        result.putInt("Id",net.minecraft.world.effect.MobEffect.getId(Objects.requireNonNull(effect)));
        result.putByte("Amplifier",data.getByte("amplifier"));
        result.putInt("Duration",data.getInt("duration"));
        result.putBoolean("Ambient",data.getBoolean("ambient"));
        result.putBoolean("ShowParticles",!data.contains("show_particles") || data.getBoolean("show_particles"));
        result.putBoolean("ShowIcon",!data.contains("show_icon") || data.getBoolean("show_icon"));
        if (data.contains("hidden_effect")) result.put("HiddenEffect",effect(data.getCompound("hidden_effect")));
        return result;
    }

    public static void downgradeStack(CompoundTag stack) {
        int count = stack.contains("count") ? stack.getInt("count") : stack.contains("Count") ? stack.getInt("Count") : 1;
        stack.putByte("Count",(byte)count);
        stack.remove("count");
        if (stack.contains("components")) {
            child(stack,"tag").merge(toTag(stack.getCompound("components")));
            stack.remove("components");
        }
    }

    public static CompoundTag read(ItemStack stack) {
        return stack.hasTag() ? fromTag(stack.getTag()) : new CompoundTag();
    }

    private static CompoundTag upgradeStack(CompoundTag old) {
        CompoundTag result = new CompoundTag();
        result.putString("id",old.getString("id"));
        result.putInt("count",old.contains("Count") ? old.getByte("Count") : 1);
        if (old.contains("tag")) result.put("components",fromTag(old.getCompound("tag")));
        return result;
    }

    private static CompoundTag upgradeEffect(CompoundTag old) {
        var result = new CompoundTag();
        var effect = net.minecraft.world.effect.MobEffect.byId(old.getInt("Id"));
        result.putString("id",Objects.requireNonNull(net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getKey(effect)).toString());
        result.putInt("duration",old.getInt("Duration"));
        result.putInt("amplifier",Byte.toUnsignedInt(old.getByte("Amplifier")));
        result.putBoolean("ambient",old.getBoolean("Ambient"));
        result.putBoolean("show_particles",!old.contains("ShowParticles") || old.getBoolean("ShowParticles"));
        result.putBoolean("show_icon",!old.contains("ShowIcon") || old.getBoolean("ShowIcon"));
        if (old.contains("HiddenEffect")) result.put("hidden_effect",upgradeEffect(old.getCompound("HiddenEffect")));
        return result;
    }

    private static void move(CompoundTag src, String key, CompoundTag dst, String target) {
        if (!src.contains(key)) return;
        dst.put(target,src.get(key));
        src.remove(key);
    }

    public static CompoundTag fromTag(CompoundTag source) {
        var data = source.copy();
        var result = data.getCompound(ROOT);
        data.remove(ROOT);
        var display = data.getCompound("display");
        if (display.contains("Name") && (!result.contains("minecraft:item_name")
                || !text(result.get("minecraft:item_name")).equals(display.getString("Name"))))
            result.put("minecraft:custom_name",display.get("Name"));
        display.remove("Name");
        move(display,"Lore",result,"minecraft:lore");
        move(display,"color",result,"minecraft:dyed_color");
        if (display.isEmpty()) data.remove("display");
        if (data.getBoolean("Unbreakable")) result.put("minecraft:unbreakable",new CompoundTag());
        data.remove("Unbreakable");
        for (String key : List.of("Enchantments","StoredEnchantments")) if (data.contains(key)) {
            var levels = new CompoundTag();
            for (Tag t : data.getList(key,Tag.TAG_COMPOUND)) {
                var e = (CompoundTag)t;
                levels.putInt(e.getString("id"),e.getInt("lvl"));
            }
            var enchantments = new CompoundTag();
            enchantments.put("levels",levels);
            result.put(key.equals("Enchantments") ? "minecraft:enchantments" : "minecraft:stored_enchantments",enchantments);
            data.remove(key);
        }
        if (data.contains("AttributeModifiers")) {
            var modifiers = new ListTag();
            for (Tag t : data.getList("AttributeModifiers",Tag.TAG_COMPOUND)) {
                CompoundTag old = (CompoundTag)t;
                CompoundTag m = new CompoundTag();
                m.putString("type",old.getString("AttributeName"));
                m.putString("id",old.getString("Name"));
                if (old.hasUUID("UUID")) m.putUUID("aether_ii_uuid",old.getUUID("UUID"));
                m.putDouble("amount",old.getDouble("Amount"));
                m.putString("operation",switch (old.getInt("Operation")) {
                    case 0 -> "add_value";
                    case 1 -> "add_multiplied_base";
                    case 2 -> "add_multiplied_total";
                    default -> throw new IllegalArgumentException("Invalid modifier " + old);
                });
                if (old.contains("Slot")) m.put("slot",old.get("Slot"));
                modifiers.add(m);
            }
            var component = new CompoundTag();
            component.put("modifiers",modifiers);
            result.put("minecraft:attribute_modifiers",component);
            data.remove("AttributeModifiers");
        }
        for (String key : List.of("charged_projectiles","bundle_contents","container")) {
            var holder = key.equals("container") ? data.getCompound("BlockEntityTag") : data;
            String field = key.equals("charged_projectiles") ? "ChargedProjectiles" : "Items";
            if (!holder.contains(field)) continue;
            var values = new ListTag();
            for (Tag t : holder.getList(field,Tag.TAG_COMPOUND)) {
                var stack = upgradeStack((CompoundTag)t);
                if (key.equals("container")) {
                    var slot = new CompoundTag();
                    slot.putInt("slot",Byte.toUnsignedInt(((CompoundTag)t).getByte("Slot")));
                    slot.put("item",stack);
                    values.add(slot);
                } else values.add(stack);
            }
            result.put("minecraft:" + key,values);
            holder.remove(field);
            if (key.equals("charged_projectiles")) data.remove("Charged");
        }
        var potion = new CompoundTag();
        move(data,"Potion",potion,"potion");
        move(data,"CustomPotionColor",potion,"custom_color");
        if (data.contains("CustomPotionEffects")) {
            ListTag effects = new ListTag();
            for (var effect : data.getList("CustomPotionEffects",Tag.TAG_COMPOUND)) effects.add(upgradeEffect((CompoundTag)effect));
            potion.put("custom_effects",effects);
            data.remove("CustomPotionEffects");
        }
        if (!potion.isEmpty()) result.put("minecraft:potion_contents",potion);
        if (data.contains("pages")) {
            var book = new CompoundTag();
            for (String field : List.of("pages","author","title","generation","resolved")) move(data,field,book,field);
            result.put(book.contains("author") ? "minecraft:written_book_content" : "minecraft:writable_book_content",book);
        }
        DIRECT.forEach((name,key) -> move(data,key,result,"minecraft:" + name));
        int flags = data.getInt("HideFlags");
        if ((flags & 32) != 0) result.put("minecraft:hide_additional_tooltip",new CompoundTag());
        for (var entry : Map.of("enchantments",1,"attribute_modifiers",2,"unbreakable",4,"stored_enchantments",32,
                "dyed_color",64,"trim",128).entrySet()) {
            String name = "minecraft:" + entry.getKey();
            if ((flags & entry.getValue()) == 0 || !result.contains(name)) continue;
            if (name.equals("minecraft:dyed_color")) {
                var rgb = new CompoundTag();
                rgb.putInt("rgb",result.getInt(name));
                result.put(name,rgb);
            }
            result.getCompound(name).putBoolean("show_in_tooltip",false);
        }
        // 未被原生字段消费的扩展及隐藏标记仍保留在自定义数据中。
        if (!data.isEmpty()) result.put("minecraft:custom_data",data);
        return result;
    }

    public static void apply(ItemStack stack, CompoundTag components) {
        stack.getOrCreateTag().merge(toTag(components));
    }
}
