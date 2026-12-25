package com.example.christmas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

/** One wire of lights. The entity sits at the start; END is the offset to the other end. */
public class StringLightsEntity extends Entity {
    private static final EntityDataAccessor<Vector3f> END =
            SynchedEntityData.defineId(StringLightsEntity.class, EntityDataSerializers.VECTOR3);
    private BlockPos startBlock = BlockPos.ZERO;
    private BlockPos endBlock = BlockPos.ZERO;
    private String itemId = "christmas:string_lights";

    public StringLightsEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void setup(Vec3 start, Vec3 end, BlockPos from, BlockPos to, Item item) {
        setPos(start.x, start.y, start.z);
        entityData.set(END, end.subtract(start).toVector3f());
        startBlock = from;
        endBlock = to;
        itemId = BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public Vec3 offset() {
        return new Vec3(entityData.get(END));
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(END, new Vector3f());
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount % 20 == 0 && (gone(startBlock) || gone(endBlock))) {
            drop();
        }
    }

    private boolean gone(BlockPos pos) {
        return level().isLoaded(pos) && level().getBlockState(pos).isAir();
    }

    private void drop() {
        spawnAtLocation(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(itemId))));
        discard();
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    /** Punching the start point takes the wire down. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && !isRemoved() && source.getEntity() instanceof Player player
                && player.mayBuild()) {
            if (player.getAbilities().instabuild) {
                discard();
            } else {
                drop();
            }
        }
        return true;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        Vec3 start = position();
        return new AABB(start, start.add(offset())).inflate(1.0);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96.0 * 96.0;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(END, new Vector3f(tag.getFloat("EndX"), tag.getFloat("EndY"), tag.getFloat("EndZ")));
        startBlock = BlockPos.of(tag.getLong("StartBlock"));
        endBlock = BlockPos.of(tag.getLong("EndBlock"));
        itemId = tag.getString("Item");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        Vector3f end = entityData.get(END);
        tag.putFloat("EndX", end.x);
        tag.putFloat("EndY", end.y);
        tag.putFloat("EndZ", end.z);
        tag.putLong("StartBlock", startBlock.asLong());
        tag.putLong("EndBlock", endBlock.asLong());
        tag.putString("Item", itemId);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
