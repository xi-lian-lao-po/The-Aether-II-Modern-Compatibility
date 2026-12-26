package com.hp.compat.aether_ii_modern_compat.pack.convert;

import com.google.gson.*;
import java.util.*;
import java.util.function.Function;

public final class ItemDefinitionCompiler {
    public record Property(String id, JsonObject parameters) {}
    public record Case(List<String> values, Node node) {}
    public record Threshold(float value, Node node) {}

    // 属性由实时渲染上下文提供，属性附加参数包含组件、时间格式和默认值策略。
    public interface Values {
        boolean condition(Property property);
        String select(Property property);
        float number(Property property);
    }

    public sealed interface Node permits Layer, Composite, Condition, Select, Range {
        List<Layer> resolve(Values values);
        void collect(Set<String> models);
    }

    public record Layer(String kind, String model, JsonArray tints, JsonObject renderer) implements Node {
        public List<Layer> resolve(Values values) { return List.of(this); }
        public void collect(Set<String> models) { if (model != null) models.add(model); }
        public JsonObject tint(int index) {
            return index >= 0 && index < tints.size() ? tints.get(index).getAsJsonObject() : null;
        }
    }

    public record Composite(List<Node> children) implements Node {
        public List<Layer> resolve(Values values) {
            var layers = new ArrayList<Layer>();
            for (Node child : children) layers.addAll(child.resolve(values));
            return List.copyOf(layers);
        }
        public void collect(Set<String> models) { children.forEach(n -> n.collect(models)); }
    }

    public record Condition(Property property, Node yes, Node no) implements Node {
        public List<Layer> resolve(Values values) { return (values.condition(property) ? yes : no).resolve(values); }
        public void collect(Set<String> models) { yes.collect(models); no.collect(models); }
    }

    public record Select(Property property, List<Case> cases, Node fallback) implements Node {
        public List<Layer> resolve(Values values) {
            String key = values.select(property);
            if (key != null) for (Case c : cases) if (c.values.contains(key)) return c.node.resolve(values);
            return fallback.resolve(values);
        }
        public void collect(Set<String> models) {
            cases.forEach(c -> c.node.collect(models));
            fallback.collect(models);
        }
    }

    public record Range(Property property, float scale, List<Threshold> entries, Node fallback) implements Node {
        public List<Layer> resolve(Values values) {
            float value = values.number(property) * scale;
            Node match = fallback;
            for (Threshold e : entries) {
                if (value < e.value || Float.isNaN(value)) break;
                match = e.node;
            }
            return match.resolve(values);
        }
        public void collect(Set<String> models) {
            entries.forEach(e -> e.node.collect(models));
            fallback.collect(models);
        }
    }

    public record Definition(Node root, Set<String> dependencies) {
        // 简单阈值交给原版覆盖表，复杂条件和多层绘制使用同一棵树求值。
        public JsonObject modelJson() {
            var result = new JsonObject();
            result.addProperty("parent", base(root));
            JsonArray overrides = new JsonArray();
            if (root instanceof Condition c && c.yes instanceof Layer yes && c.no instanceof Layer)
                override(overrides, c.property.id, 1, yes);
            if (root instanceof Range r && r.scale > 0 && r.fallback instanceof Layer
                    && r.entries.stream().allMatch(e -> e.node instanceof Layer))
                for (var e : r.entries) override(overrides, r.property.id, e.value / r.scale, (Layer)e.node);
            if (!overrides.isEmpty()) result.add("overrides", overrides);
            return result;
        }

        private static String base(Node node) {
            return switch (node) {
                case Layer l -> l.model != null ? l.model : "minecraft:builtin/entity";
                case Condition c -> base(c.no);
                case Range r -> base(r.fallback);
                case Select s -> base(s.fallback);
                case Composite group -> "minecraft:builtin/entity";
            };
        }

        private static void override(JsonArray list, String id, float threshold, Layer layer) {
            if (layer.model == null) return;
            var entry = new JsonObject();
            var predicate = new JsonObject();
            predicate.addProperty(id, threshold);
            entry.add("predicate", predicate);
            entry.addProperty("model", layer.model);
            list.add(entry);
        }
    }

    private final Function<String, String> redirect;

    public ItemDefinitionCompiler(Function<String, String> redirect) { this.redirect = redirect; }

    public Definition compile(JsonObject input) {
        Node root = node(input.getAsJsonObject("model"));
        var models = new LinkedHashSet<String>();
        root.collect(models);
        return new Definition(root, Collections.unmodifiableSet(models));
    }

    private static Property property(JsonObject input) {
        var parameters = new JsonObject();
        input.entrySet().forEach(e -> {
            if (!Set.of("property","type","fallback","on_true","on_false","entries","cases","scale").contains(e.getKey()))
                parameters.add(e.getKey(), e.getValue());
        });
        return new Property(input.get("property").getAsString(), parameters);
    }

    private Node node(JsonObject input) {
        String type = input.get("type").getAsString();
        return switch (type) {
            case "minecraft:model" -> new Layer(type, redirect.apply(input.get("model").getAsString()),
                    input.has("tints") ? input.getAsJsonArray("tints") : new JsonArray(), null);
            case "minecraft:special" -> new Layer(type, redirect.apply(input.get("base").getAsString()),
                    new JsonArray(), input.getAsJsonObject("model"));
            case "aether_ii:shield" -> {
                String parent = redirect.apply(input.get("parent").getAsString());
                input.addProperty("parent", parent);
                yield new Layer(type, parent, new JsonArray(), input);
            }
            case "minecraft:bundle/selected_item", "aether_ii:music_player_disc" ->
                    new Layer(type, null, new JsonArray(), input);
            case "minecraft:composite" -> {
                var children = new ArrayList<Node>();
                for (var child : input.getAsJsonArray("models")) children.add(node(child.getAsJsonObject()));
                yield new Composite(List.copyOf(children));
            }
            case "minecraft:condition" -> new Condition(property(input), node(input.getAsJsonObject("on_true")),
                    node(input.getAsJsonObject("on_false")));
            case "minecraft:select" -> {
                var cases = new ArrayList<Case>();
                for (var element : input.getAsJsonArray("cases")) {
                    var entry = element.getAsJsonObject();
                    var keys = new ArrayList<String>();
                    var when = entry.get("when");
                    if (when.isJsonArray()) when.getAsJsonArray().forEach(key -> keys.add(key.getAsString()));
                    else keys.add(when.getAsString());
                    cases.add(new Case(List.copyOf(keys), node(entry.getAsJsonObject("model"))));
                }
                yield new Select(property(input), List.copyOf(cases), node(input.getAsJsonObject("fallback")));
            }
            case "minecraft:range_dispatch" -> {
                var entries = new ArrayList<Threshold>();
                for (var element : input.getAsJsonArray("entries")) {
                    var entry = element.getAsJsonObject();
                    entries.add(new Threshold(entry.get("threshold").getAsFloat(), node(entry.getAsJsonObject("model"))));
                }
                entries.sort(Comparator.comparingDouble(Threshold::value));
                yield new Range(property(input), input.has("scale") ? input.get("scale").getAsFloat() : 1,
                        List.copyOf(entries), node(input.getAsJsonObject("fallback")));
            }
            default -> throw new JsonParseException("Unsupported item node: " + type);
        };
    }
}
