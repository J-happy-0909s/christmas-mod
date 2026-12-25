package com.example.christmas;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** Flies across the sky once, dropping one wrapped gift near each player it passes. */
public class SantaSleigh extends Entity {
    private static final double SPEED = 0.45;
    private static final int LIFE = 260;
    private final java.util.Set<java.util.UUID> served = new java.util.HashSet<>();

    public SantaSleigh(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Starts a flight that passes above the target about halfway through. */
    public static void launch(ServerLevel level, ServerPlayer target) {
        float yaw = level.random.nextFloat() * 360.0F;
        Vec3 direction = Vec3.directionFromRotation(0, yaw);
        Vec3 start = target.position().subtract(direction.scale(SPEED * LIFE / 2)).add(0, 22, 0);
        SantaSleigh sleigh = new SantaSleigh(ChristmasMod.SANTA_ENTITY.get(), level);
        sleigh.moveTo(start.x, start.y, start.z, yaw, 0);
        level.addFreshEntity(sleigh);
        for (ServerPlayer player : level.players()) {
            player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.AMBIENT, 1.0F, 1.2F);
        }
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 direction = Vec3.directionFromRotation(0, getYRot());
        setPos(getX() + direction.x * SPEED, getY(), getZ() + direction.z * SPEED);
        if (!(level() instanceof ServerLevel level)) {
            level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, -0.02, 0);
            return;
        }
        if (tickCount % 6 == 0) {
            level.playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.AMBIENT, 3.0F, 1.6F);
        }
        for (ServerPlayer player : level.players()) {
            double dx = player.getX() - getX();
            double dz = player.getZ() - getZ();
            if (dx * dx + dz * dz < 36.0 && served.add(player.getUUID())) {
                drop(level);
            }
        }
        if (tickCount > LIFE) {
            discard();
        }
    }

    private void drop(ServerLevel level) {
        Item[] gifts = {Items.DIAMOND, Items.EMERALD, Items.GOLDEN_APPLE, Items.NAME_TAG, Items.EXPERIENCE_BOTTLE,
                ChristmasMod.HOT_COCOA.get(), Items.COOKIE, Items.MUSIC_DISC_CHIRP};
        ItemStack gift = new ItemStack(gifts[level.random.nextInt(gifts.length)]);
        gift.setCount(gift.getMaxStackSize() == 1 ? 1 : 1 + level.random.nextInt(4));
        ItemStack box = new ItemStack(ChristmasMod.GIFT_BOX.get());
        box.getOrCreateTag().put("Gift", gift.save(new CompoundTag()));
        ItemEntity item = new ItemEntity(level, getX(), getY() - 1, getZ(), box, 0, 0, 0);
        item.setGlowingTag(true);
        level.addFreshEntity(item);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(8.0);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160.0 * 160.0;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
