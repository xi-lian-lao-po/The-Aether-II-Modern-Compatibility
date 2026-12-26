package com.aetherteam.aetherii.attachment.player;
import com.aetherteam.aetherii.network.AetherIIPacketHandler;
import com.aetherteam.aetherii.compat.forge.AetherIIAttachments;

import com.aetherteam.aetherii.AetherII;
import com.aetherteam.aetherii.AetherIIConfig;
import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.attachment.AetherIIDataAttachments;
import com.aetherteam.aetherii.block.portal.AetherPortalForcer;
import com.aetherteam.aetherii.block.portal.PortalClientUtil;
import com.aetherteam.aetherii.data.resources.registries.AetherIIDimensions;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.miscellaneous.ToggleItem;
import com.aetherteam.aetherii.network.packet.serverbound.MovementDataPacket;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.*;
import com.aetherteam.aetherii.compat.forge.CompatCodecs;
import com.aetherteam.aetherii.compat.forge.CompatCodecs.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.BlockUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import com.aetherteam.aetherii.compat.forge.AetherIINetwork;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AetherIIPlayerAttachment {
    private static final ResourceLocation LOGOMARKS = ResourceLocation.fromNamespaceAndPath(AetherII.MODID, "logomarks");
    private static final Style INFO = Style.EMPTY.withColor(0x56C1EF).withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/aether_ii_info")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Open Info Screen")));
    private static final Style PATREON = Style.EMPTY.withColor(16728653).withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://www.patreon.com/TheAetherTeam")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("https://www.patreon.com/TheAetherTeam")));
    private static final Style MAKESHIP = Style.EMPTY.withColor(0x506AB9).withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://www.makeship.com/products/aerwhale-jumbo-plushie")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("https://www.makeship.com/products/aerwhale-jumbo-plushie")));

    private boolean isMovingHorizontally;
    private boolean isMovingOverall;
    private boolean isJumping;
    private boolean useToggled = false;

    private boolean canGetPortal = true;
    private boolean canSpawnInAether = true;

    public float portalIntensity;
    public float oPortalIntensity;

    public List<EntityType<?>> stuckProjectiles = new ArrayList<>();
    public int removeStuckProjectileTime = 0;

    public static final MapCodec<AetherIIPlayerAttachment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.fieldOf("is_moving_horizontally").forGetter(AetherIIPlayerAttachment::isMovingHorizontally),
            Codec.BOOL.fieldOf("is_moving_overall").forGetter(AetherIIPlayerAttachment::isMovingOverall),
            Codec.BOOL.fieldOf("is_jumping").forGetter(AetherIIPlayerAttachment::isJumping),
            Codec.BOOL.fieldOf("can_get_portal").forGetter(AetherIIPlayerAttachment::canGetPortal),
            Codec.BOOL.fieldOf("can_spawn_in_aether").forGetter(AetherIIPlayerAttachment::canSpawnInAether)
    ).apply(instance, AetherIIPlayerAttachment::new));
    public static final StreamCodec<FriendlyByteBuf, AetherIIPlayerAttachment> STREAM_CODEC = StreamCodec.of((b, v) -> {
        CompatCodecs.BOOL.encode(b, v.isMovingHorizontally());
        CompatCodecs.BOOL.encode(b, v.isMovingOverall());
        CompatCodecs.BOOL.encode(b, v.isJumping());
        CompatCodecs.BOOL.encode(b, v.canGetPortal());
        CompatCodecs.BOOL.encode(b, v.canSpawnInAether());
        CompatCodecs.list(AetherIIPacketHandler.registry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE)).encode(b, v.getStuckProjectiles());
    }, b -> new AetherIIPlayerAttachment(CompatCodecs.BOOL.decode(b), CompatCodecs.BOOL.decode(b), CompatCodecs.BOOL.decode(b), CompatCodecs.BOOL.decode(b), CompatCodecs.BOOL.decode(b), CompatCodecs.list(AetherIIPacketHandler.registry(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE)).decode(b)));

    private boolean shouldSyncBetweenClients;

    protected AetherIIPlayerAttachment(boolean isMovingHorizontally, boolean isMovingOverall, boolean isJumping, boolean canGetPortal, boolean canSpawnInAether) {
        this.isMovingHorizontally = isMovingHorizontally;
        this.isMovingOverall = isMovingOverall;
        this.isJumping = isJumping;
        this.canGetPortal = canGetPortal;
        this.canSpawnInAether = canSpawnInAether;
    }

    protected AetherIIPlayerAttachment(boolean isMovingHorizontally, boolean isMovingOverall, boolean isJumping, boolean canGetPortal, boolean canSpawnInAether, List<EntityType<?>> stuckProjectiles) {
        this.isMovingHorizontally = isMovingHorizontally;
        this.isMovingOverall = isMovingOverall;
        this.isJumping = isJumping;
        this.canGetPortal = canGetPortal;
        this.canSpawnInAether = canSpawnInAether;
        this.stuckProjectiles = new ArrayList<>(stuckProjectiles);
    }

    public AetherIIPlayerAttachment() { }

    /** 玩家离开世界时处理 */
    public void logout(Player player) {

    }

    /** 玩家进入世界时处理 */
    public void login(Player player) {
        this.handleGivePortal(player);
        this.startInAether(player);
    }

    public void onJoinLevel(Player player) {

    }

    public void changeDimension(Player player, ResourceKey<Level> to) {
        if (to == AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL) {
            if (player instanceof ServerPlayer serverPlayer && AetherIIConfig.COMMON.show_alpha_message.get()) {
                MutableComponent thanksMessage = Component.literal("Thank you for checking out ").withStyle(style -> style.withColor(0xE5E5FF));
                thanksMessage.append(Component.literal("The Aether II's public alpha test").withStyle(style -> style.withColor(0x56C1EF)));
                thanksMessage.append(Component.literal("!").withStyle(style -> style.withColor(0xE5E5FF)));
                serverPlayer.sendSystemMessage(thanksMessage.append(CommonComponents.NEW_LINE));

                serverPlayer.sendSystemMessage(Component.literal("The mod is incomplete and in active development, so some features are missing or unfinished.").withStyle(style -> style.withColor(0xE5E5FF)).append(CommonComponents.NEW_LINE));

                MutableComponent hereMessage = Component.literal("Check ").withStyle(style -> style.withColor(0xE5E5FF));
                hereMessage.append(Component.literal("* ").setStyle(INFO.withFont(LOGOMARKS))).append(Component.literal("here").setStyle(INFO));
                hereMessage.append(Component.literal(" for an overview of the state of the mod and what to expect from future updates.").withStyle(style -> style.withColor(0xE5E5FF)));
                serverPlayer.sendSystemMessage(hereMessage.append(CommonComponents.NEW_LINE));

                MutableComponent linkMessage = Component.literal("You can support our ongoing development on ").withStyle(style -> style.withColor(0xE5E5FF));
                linkMessage.append(Component.literal(", ").setStyle(PATREON.withFont(LOGOMARKS))).append(Component.literal("Patreon").setStyle(PATREON));
                linkMessage.append(Component.literal(".").withStyle(style -> style.withColor(0xE5E5FF)));
                serverPlayer.sendSystemMessage(linkMessage.append(CommonComponents.NEW_LINE));

                AetherIIConfig.COMMON.show_alpha_message.set(false);
            }
        }
    }

    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = "aether_ii_modern_compat", value = net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static final class InfoDialog {
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void register(net.minecraftforge.client.event.RegisterClientCommandsEvent event) {
            event.getDispatcher().register(net.minecraft.commands.Commands.literal("aether_ii_info").executes(context -> {
                var minecraft = net.minecraft.client.Minecraft.getInstance();
                var previous = minecraft.screen;
                minecraft.setScreen(new net.minecraft.client.gui.screens.AlertScreen(() -> minecraft.setScreen(previous),
                        Component.literal("The Aether II Public Alpha Info"),
                        Component.literal("The mod is incomplete and in active development, so some features are missing or unfinished.")));
                return 1;
            }));
        }
    }

    /** 每刻更新玩家状态 */
    public void postTickUpdate(Player player) {
        this.handleAetherPortal(player);
        this.removeStuckProjectiles(player);
    }

    /** 根据玩家是否处于传送门中增减计时 */
    private void handleAetherPortal(Player player) {
        if (player.level().isClientSide()) {
            PortalClientUtil.handleAetherPortal(player, this);
        }
    }

    public void removeStuckProjectiles(Player player) {
        if (!player.level().isClientSide()) {
            int i = this.getStuckProjectiles().size();
            if (i > 0) {
                if (this.removeStuckProjectileTime <= 0) {
                    this.removeStuckProjectileTime = 20 * (30 - i);
                }
                this.removeStuckProjectileTime--;
                if (this.removeStuckProjectileTime <= 0) {
                    this.getStuckProjectiles().remove(this.getStuckProjectiles().size() - 1);
                    AetherIIAttachments.sync(player, AetherIIDataAttachments.PLAYER);
                }
            }
        }
    }

    public void mouseInput(Player player, boolean isUseItem, int action) {
        if (isUseItem && action == 1) {
            if (!player.isUsingItem() && player.isHolding((stack) -> stack.getItem() instanceof ToggleItem)) {
                this.useToggled = true;
            } else if (player.isUsingItem() && player.getUseItem().getItem() instanceof ToggleItem) {
                this.useToggled = false;
            }
        }
    }

    public void movementInput(Player player, boolean isJumping, boolean isMovingHorizontally) {
        boolean sync = false;
        if (isJumping != this.isJumping()) {
            this.setJumping(isJumping);
            sync = true;
        }
        if (isMovingHorizontally != this.isMovingHorizontally()) {
            this.setMovingHorizontally(isMovingHorizontally);
            sync = true;
        }
        boolean isMovingOverall = isJumping || isMovingHorizontally || player.isFallFlying();
        if (isMovingOverall != this.isMovingOverall()) {
            this.setMovingOverall(isMovingOverall);
            sync = true;
        }
        if (sync) {
            AetherIINetwork.sendToServer(new MovementDataPacket(isJumping, isMovingHorizontally, isMovingOverall));
        }
    }

    /** 按配置在登录时发放传送门框架 */
    private void handleGivePortal(Player player) {
        if (AetherIIConfig.COMMON.start_with_portal.get()) {
            this.givePortalItem(player);
        } else {
            this.setCanGetPortal(false);
        }
    }

    /** 给予传送门框架 */
    private void givePortalItem(Player player) {
        if (this.canGetPortal()) {
            player.addItem(new ItemStack(AetherIIItems.AETHER_PORTAL_FRAME.get()));
            this.setCanGetPortal(false);
        }
    }

    public void startInAether(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            var aetherIIPlayer = AetherIIAttachments.get(player, AetherIIDataAttachments.PLAYER);
            if (AetherIIConfig.COMMON.spawn_in_aether.get()) {
                if (aetherIIPlayer.canSpawnInAether()) { // 检查是否在天境出生
                    MinecraftServer server = serverPlayer.level().getServer();
                    ServerLevel aetherLevel = server.getLevel(AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL);
                    if (aetherLevel != null && serverPlayer.level().dimension() != AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL) {
                        AetherPortalForcer portal = new AetherPortalForcer(aetherLevel);
                        double scale = DimensionType.getTeleportationScale(aetherLevel.dimensionType(), aetherLevel.dimensionType());
                        BlockPos startPos = aetherLevel.getWorldBorder().clampToBounds(serverPlayer.getX() * scale, serverPlayer.getY() + 64, serverPlayer.getZ() * scale);
                        Optional<BlockUtil.FoundRectangle> portalDestination = portal.createPortal(startPos, Direction.Axis.X, false);
                        if (portalDestination.isPresent()) {
                            BlockPos finalPos = portalDestination.get().minCorner;
                            Vec3 destination = Vec3.atBottomCenterOf(finalPos);
                            serverPlayer.teleportTo(aetherLevel, destination.x, destination.y, destination.z, 0, 0);
                            serverPlayer.setDeltaMovement(Vec3.ZERO);
                            serverPlayer.setRespawnPosition(AetherIIDimensions.AETHER_HOLY_ISLES_LEVEL, finalPos, 0.0F, true, false);
                            aetherIIPlayer.setCanSpawnInAether(false); // 标记已在天境出生
                        } else {
                            com.mojang.logging.LogUtils.getLogger().error("Unable to create a portal, likely target out of worldborder");
                        }
                    }
                }
            } else {
                aetherIIPlayer.setCanSpawnInAether(false);
            }
        }
    }

    public void stickProjectile(Projectile projectile, Player player) {
        EntityType<?> entityType = projectile.getType();
        if (projectile.getType().is(AetherIITags.EntityTypes.STICKABLE_PROJECTILES)) {
            this.stuckProjectiles.add(entityType);
            AetherIIAttachments.sync(player, AetherIIDataAttachments.PLAYER);
        }
    }

    public void setMovingHorizontally(boolean isMovingHorizontally) {
        this.isMovingHorizontally = isMovingHorizontally;
    }

    /** 玩家是否移动 */
    public boolean isMovingHorizontally() {
        return this.isMovingHorizontally;
    }

    public void setMovingOverall(boolean isMoving) {
        this.isMovingOverall = isMoving;
    }

    /** 玩家是否移动 */
    public boolean isMovingOverall() {
        return this.isMovingOverall;
    }

    public void setJumping(boolean isJumping) {
        this.isJumping = isJumping;
    }

    /** 玩家是否跳跃 */
    public boolean isJumping() {
        return this.isJumping;
    }

    public boolean isUseToggled() {
        return this.useToggled;
    }

    public void setCanGetPortal(boolean canGetPortal) {
        this.canGetPortal = canGetPortal;
    }

    /** 是否仍可领取传送门框架 */
    public boolean canGetPortal() {
        return this.canGetPortal;
    }

    public void setCanSpawnInAether(boolean canSpawnInAether) {
        this.canSpawnInAether = canSpawnInAether;
    }

    /** 首次加入时是否在天境出生 */
    public boolean canSpawnInAether() {
        return this.canSpawnInAether;
    }

    public float getPortalIntensity() {
        return this.portalIntensity;
    }

    public float getOldPortalIntensity() {
        return this.oPortalIntensity;
    }

    public List<EntityType<?>> getStuckProjectiles() {
        return this.stuckProjectiles;
    }

    /** 是否向附近客户端同步服务端数据 */
    private boolean shouldSyncBetweenClients() {
        return this.shouldSyncBetweenClients;
    }

    private void setShouldSyncBetweenClients(boolean shouldSyncBetweenClients) {
        this.shouldSyncBetweenClients = shouldSyncBetweenClients;
    }
}
