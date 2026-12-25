package com.example.christmas;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Calls Santa at night. */
public class SleighBellItem extends Item {
    public SleighBellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server && player instanceof ServerPlayer target) {
            if (!server.dimensionType().natural() || !server.isNight()) {
                player.displayClientMessage(Component.translatable("message.christmas.bell.day"), true);
                return InteractionResultHolder.fail(stack);
            }
            SantaSleigh.launch(server, target);
            player.getCooldowns().addCooldown(this, 20 * 60);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
