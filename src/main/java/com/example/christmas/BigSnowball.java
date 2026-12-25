package com.example.christmas;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** A snowball you push around: it grows on snow, can be carried, stacked and given a face. */
public class BigSnowball extends Entity {
    public static final float MIN = 0.5F;
    public static final float MAX = 1.4F;
    private static final EntityDataAccessor<Float> SIZE =
            SynchedEntityData.defineId(BigSnowball.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FACE =
            SynchedEntityData.defineId(BigSnowball.class, EntityDataSerializers.BOOLEAN);

    public BigSnowball(EntityType<?> type, Level level) {
        super(type, level);
        blocksBuilding = true;
    }

    public float size() {
        return entityData.get(SIZE);
    }

    public void setSize(float size) {
        entityData.set(SIZE, Math.max(MIN, Math.min(MAX, size)));
    }

    public boolean hasFace() {
        return entityData.get(FACE);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(SIZE, MIN);
        entityData.define(FACE, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (SIZE.equals(key)) {
            refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(size() * 0.9F, size() * 0.85F);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        Vec3 push = Vec3.ZERO;
        for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.15, 0, 0.15))) {
            Vec3 away = position().subtract(player.position()).multiply(1, 0, 1).normalize();
            Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
            // Only a player walking towards the ball (and not sneaking) rolls it.
            if (!player.isSpectator() && !player.isShiftKeyDown() && look.dot(away) > 0.5) {
                push = away.scale(0.12);
            }
        }
        Vec3 before = position();
        double fall = onGround() ? -0.04 : Math.max(-0.6, getDeltaMovement().y - 0.04);
        setDeltaMovement(push.x, fall, push.z);
        move(MoverType.SELF, getDeltaMovement());

        double rolled = position().subtract(before).horizontalDistance();
        if (rolled > 0.01 && onSnow() && size() < MAX) {
            setSize(size() + (float) rolled * 0.04F);
            BlockState state = level().getBlockState(blockPosition());
            if (state.is(Blocks.SNOW) && random.nextInt(8) == 0) {
                level().removeBlock(blockPosition(), false);
            }
            if (tickCount % 8 == 0) {
                level().playSound(null, blockPosition(), SoundEvents.SNOW_STEP, SoundSource.BLOCKS, 0.8F, 0.8F);
            }
        }
    }

    private boolean onSnow() {
        BlockPos pos = blockPosition();
        return level().getBlockState(pos).is(Blocks.SNOW) || level().getBlockState(pos.below()).is(Blocks.SNOW_BLOCK);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.CARROT) && !hasFace()) {
            if (!level().isClientSide) {
                entityData.set(FACE, true);
                setYRot(player.getYRot() + 180.0F);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (held.getItem() instanceof BigSnowballItem) {
            if (!level().isClientSide) {
                BigSnowballItem.spawn(level(), new Vec3(getX(), getY() + getBbHeight(), getZ()), held, player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND) {
            if (!level().isClientSide) {
                ItemStack ball = new ItemStack(ChristmasMod.BIG_SNOWBALL_ITEM.get());
                ball.getOrCreateTag().putFloat("Size", size());
                player.setItemInHand(hand, ball);
                if (hasFace()) {
                    spawnAtLocation(new ItemStack(Items.CARROT));
                }
                discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    /** Punching breaks it back into snowballs. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && !isRemoved() && source.getEntity() instanceof Player player && player.mayBuild()) {
            if (!player.getAbilities().instabuild) {
                spawnAtLocation(new ItemStack(Items.SNOWBALL, 4));
            }
            level().playSound(null, blockPosition(), SoundEvents.SNOW_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            discard();
        }
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setSize(tag.getFloat("Size"));
        entityData.set(FACE, tag.getBoolean("Face"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Size", size());
        tag.putBoolean("Face", hasFace());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
