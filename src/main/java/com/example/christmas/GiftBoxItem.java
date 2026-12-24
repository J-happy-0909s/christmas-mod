package com.example.christmas;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Empty box: right-click wraps the other hand's stack. Full box: right-click opens it. */
public class GiftBoxItem extends Item {
    private static final String KEY = "Gift";

    public GiftBoxItem(Properties properties) {
        super(properties);
    }

    private static boolean isWrapped(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().contains(KEY);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack box = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack other = player.getItemInHand(otherHand);
        boolean wrapped = isWrapped(box);

        // No boxes inside boxes (gift boxes, shulker boxes).
        if (!wrapped && (other.isEmpty() || other.getItem() instanceof GiftBoxItem
                || !other.getItem().canFitInsideContainerItems())) {
            return InteractionResultHolder.pass(box);
        }
        if (!level.isClientSide) {
            ItemStack result;
            if (wrapped) {
                result = ItemStack.of(box.getTag().getCompound(KEY));
                box.shrink(1);
            } else {
                result = new ItemStack(this);
                result.getOrCreateTag().put(KEY, other.save(new CompoundTag()));
                player.setItemInHand(otherHand, ItemStack.EMPTY);
                box.shrink(1);
            }
            if (!player.getInventory().add(result)) {
                player.drop(result, false);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isWrapped(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String key = isWrapped(stack) ? "tooltip.christmas.gift.full" : "tooltip.christmas.gift.empty";
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }
}
