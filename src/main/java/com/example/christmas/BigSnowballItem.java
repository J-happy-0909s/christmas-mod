package com.example.christmas;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class BigSnowballItem extends Item {
    public BigSnowballItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            Vec3 at = Vec3.atBottomCenterOf(new BlockPlaceContext(context).getClickedPos());
            spawn(level, at, context.getItemInHand(), context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void spawn(Level level, Vec3 at, ItemStack stack, Player player) {
        BigSnowball ball = new BigSnowball(ChristmasMod.SNOWBALL_ENTITY.get(), level);
        ball.setSize(stack.getTag() != null ? stack.getTag().getFloat("Size") : 1.0F);
        ball.setPos(at.x, at.y, at.z);
        if (player != null) {
            ball.setYRot(player.getYRot() + 180.0F);
        }
        level.addFreshEntity(ball);
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }
}
