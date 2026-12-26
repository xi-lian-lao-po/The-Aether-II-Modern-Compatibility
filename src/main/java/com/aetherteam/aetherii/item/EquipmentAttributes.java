package com.aetherteam.aetherii.item;

import java.util.List;
import java.util.ArrayList;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerPlayer;
import com.aetherteam.aetherii.compat.forge.RegistryCompat;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.*;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class EquipmentAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES = RegistryCompat.create(ForgeRegistries.ATTRIBUTES);
    public static final RegistryObject<Attribute> MINING_EFFICIENCY = attribute("mining_efficiency", 1024);
    public static final RegistryObject<Attribute> EXPLOSION_KNOCKBACK_RESISTANCE = attribute("explosion_knockback_resistance", 1);
    public static final RegistryObject<Attribute> OXYGEN_BONUS = attribute("oxygen_bonus", 1024);

    private static RegistryObject<Attribute> attribute(String name, int max) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute("attribute.name.generic." + name, 0, 0, max).setSyncable(true));
    }

    public static void register(IEventBus bus) {
        ATTRIBUTES.register(bus);
        bus.addListener(EquipmentAttributes::attach);
    }

    private static void attach(EntityAttributeModificationEvent event) {
        for (var type : event.getTypes()) {
            for (var attribute : ATTRIBUTES.getEntries()) event.add(type, attribute.get());
        }
    }

    public static void breathe(LivingBreatheEvent event) {
        if (event.getConsumeAirAmount() <= 0) return;
        var entity = event.getEntity();
        double oxygen = entity.getAttributeValue(OXYGEN_BONUS.get());
        if (oxygen > 0 && entity.getRandom().nextDouble() < oxygen / (oxygen + 1)) event.setConsumeAirAmount(0);
    }

    public static void mine(PlayerEvent.BreakSpeed event) {
        if (event.getOriginalSpeed() > 1) {
            event.setNewSpeed(event.getNewSpeed() + (float) event.getEntity().getAttributeValue(MINING_EFFICIENCY.get()));
        }
    }

    private record Blast(Explosion explosion, ServerPlayer player, double resistance) {}
    private static final List<Blast> pendingBlasts = new ArrayList<>();

    public static void onDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) return;
        for (var target : event.getAffectedEntities()) {
            if (target instanceof ServerPlayer player) {
                double resistance = player.getAttributeValue(EXPLOSION_KNOCKBACK_RESISTANCE.get());
                if (resistance > 0) pendingBlasts.add(new Blast(event.getExplosion(), player, resistance));
            }
        }
    }

    public static void applyBlastResistance(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || pendingBlasts.isEmpty()) return;
        // 爆炸事件先于原版击退计算。使用原版最终记录的向量，避免再次计算遮挡和爆炸保护。
        for (Blast blast : pendingBlasts) {
            ServerPlayer player = blast.player();
            var impulse = blast.explosion().getHitPlayers().get(player);
            if (impulse != null && !player.isRemoved()) {
                player.setDeltaMovement(player.getDeltaMovement().subtract(impulse.scale(blast.resistance())));
                player.hurtMarked = true;
            }
        }
        pendingBlasts.clear();
    }
}
