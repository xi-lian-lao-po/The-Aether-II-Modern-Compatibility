package com.aetherteam.aetherii.item.miscellaneous.bucket;

import com.aetherteam.aetherii.item.AetherIIItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

public class SkyrootMobBucketItem extends MobBucketItem {
    public SkyrootMobBucketItem(EntityType<? extends Mob> entity, Fluid fluid, SoundEvent sound, Properties properties) {
        super(entity, fluid, sound, properties);
    }

    /** 空桶返回值改为天根木桶 */
    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        net.minecraft.world.InteractionResultHolder<ItemStack> result = super.use(level, player, hand);
        if (result.getResult().consumesAction() && result.getObject().is(Items.BUCKET)) {
            result = net.minecraft.world.InteractionResultHolder.success(new ItemStack(AetherIIItems.SKYROOT_BUCKET.get()));
        }
        return result;
    }
}
