package com.example.christmas;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Shift + right-click two points to string a wire; the end becomes the next start. */
public class StringLightsItem extends OrnamentItem {
    private static final String FROM = "From";
    private final int maxLength;
    private final boolean decoratesLeaves;

    public StringLightsItem(int maxLength, boolean decoratesLeaves, Properties properties) {
        super(Decor.LIGHTS, properties);
        this.maxLength = maxLength;
        this.decoratesLeaves = decoratesLeaves;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return decoratesLeaves ? super.useOn(context) : InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = context.getItemInHand();
        BlockPos block = context.getClickedPos();
        Direction face = context.getClickedFace();
        Vec3 point = context.getClickLocation().add(face.getStepX() * 0.06, face.getStepY() * 0.06,
                face.getStepZ() * 0.06);
        String dimension = level.dimension().location().toString();
        CompoundTag from = stack.getTagElement(FROM);
        if (from != null && from.getString("Dim").equals(dimension)) {
            Vec3 start = new Vec3(from.getDouble("X"), from.getDouble("Y"), from.getDouble("Z"));
            double length = start.distanceTo(point);
            if (length > maxLength) {
                player.displayClientMessage(Component.translatable("message.christmas.lights.too_far", maxLength), true);
                return InteractionResult.FAIL;
            }
            if (length < 0.2) {
                return InteractionResult.FAIL;
            }
            StringLightsEntity wire = new StringLightsEntity(ChristmasMod.LIGHTS_ENTITY.get(), level);
            wire.setup(start, point, BlockPos.of(from.getLong("Block")), block, this);
            level.addFreshEntity(wire);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        if (!stack.isEmpty()) {
            CompoundTag next = new CompoundTag();
            next.putDouble("X", point.x);
            next.putDouble("Y", point.y);
            next.putDouble("Z", point.z);
            next.putLong("Block", block.asLong());
            next.putString("Dim", dimension);
            stack.addTagElement(FROM, next);
            player.displayClientMessage(Component.translatable("message.christmas.lights.next"), true);
        }
        level.playSound(null, block, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 0.8F, 1.4F);
        return InteractionResult.SUCCESS;
    }

    /** Shift + right-click the air to stop stringing. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && stack.getTagElement(FROM) != null) {
            stack.removeTagKey(FROM);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.christmas.lights", maxLength).withStyle(ChatFormatting.GRAY));
    }
}
