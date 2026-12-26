package com.aetherteam.aetherii.item.miscellaneous.bucket;

import com.aetherteam.aetherii.item.AetherIIItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

import java.util.Map;

public class SkyrootSolidBucketItem extends SolidBucketItem {
    public SkyrootSolidBucketItem(Block block, SoundEvent placeSound, Properties properties) {
        super(block, placeSound, properties);
    }

    /** 使用后返回天根木桶 */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        InteractionResult interactionResult = super.useOn(context);
        Player player = context.getPlayer();
        if (interactionResult.consumesAction() && player != null && !player.isCreative()) {
            InteractionHand interactionHand = context.getHand();
            player.setItemInHand(interactionHand, new ItemStack(AetherIIItems.SKYROOT_BUCKET.get()));
        }
        return interactionResult;
    }

    /** 处理方块与物品的映射 */
    @Override
    public void registerBlocks(Map<Block, Item> blockToItemMap, Item item) { }
}
