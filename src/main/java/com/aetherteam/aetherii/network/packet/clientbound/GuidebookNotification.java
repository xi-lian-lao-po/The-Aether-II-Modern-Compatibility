package com.aetherteam.aetherii.network.packet.clientbound;
import net.minecraft.network.FriendlyByteBuf;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.function.IntFunction;

// 保持通知的网络编号和资源标识，绘制只在客户端进行。
public final class GuidebookNotification {
    public enum Type implements StringRepresentable {
        DEFAULT(0, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "toast/guidebook")),
        DISCOVERY(1, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "toast/guidebook_discovery")),
        JOURNAL(2, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "toast/guidebook_journal"));

        public static final IntFunction<Type> BY_ID = ByIdMap.continuous(Type::id, Type.values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<FriendlyByteBuf, Type> STREAM_CODEC = CompatCodecs.VAR_INT.map(BY_ID::apply, Type::id);

        private final int id;
        private final ResourceLocation sprite;

        Type(int id, ResourceLocation sprite) {
            this.id = id;
            this.sprite = sprite;
        }

        public ResourceLocation sprite() {
            return sprite;
        }

        public int id() {
            return this.id;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Icons implements StringRepresentable {
        BESTIARY(0, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "guidebook/icon_bestiary"), "gui.aether_ii.toast.guidebook.bestiary"),
        EFFECTS(1, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "guidebook/icon_effects"), "gui.aether_ii.toast.guidebook.effects"),
        EXPLORATION(2, ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "guidebook/icon_exploration"), "gui.aether_ii.toast.guidebook.exploration");

        public static final IntFunction<Icons> BY_ID = ByIdMap.continuous(Icons::id, Icons.values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<FriendlyByteBuf, Icons> STREAM_CODEC = CompatCodecs.VAR_INT.map(BY_ID::apply, Icons::id);

        private final int id;
        private final ResourceLocation sprite;
        private final String title;

        Icons(int id, ResourceLocation sprite, String title) {
            this.id = id;
            this.sprite = sprite;
            this.title = title;
        }

        public ResourceLocation sprite() {
            return sprite;
        }

        public String title() {
            return title;
        }

        public int id() {
            return this.id;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
