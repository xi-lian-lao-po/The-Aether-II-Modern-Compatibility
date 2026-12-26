package com.aetherteam.aetherii.mixin.mixins.common;

import com.aetherteam.aetherii.AetherIITags;
import com.aetherteam.aetherii.item.AetherIIItems;
import com.aetherteam.aetherii.item.components.ReinforcementTier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemStack.class)
public class AttributeUtilMixin {
    @Redirect(method = "getTooltipLines", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/MutableComponent;withStyle(Lnet/minecraft/ChatFormatting;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent aetherII$color(MutableComponent instance, ChatFormatting format) {
        ItemStack stack = (ItemStack) (Object) this;
        if (Minecraft.getInstance().level != null && stack.is(AetherIITags.Items.UNIQUE_TOOLTIP_COLOR) && format == ChatFormatting.DARK_GREEN) {
            if (ReinforcementTier.isItemAtMaxTier(Minecraft.getInstance().level.registryAccess(), stack)) {
                return instance.withStyle(AetherIIItems.UPGRADED_WEAPON_COLOR);
            } else {
                return instance.withStyle(AetherIIItems.WEAPON_TOOLTIP_COLOR);
            }
        }
        return instance.withStyle(format);
    }
}
