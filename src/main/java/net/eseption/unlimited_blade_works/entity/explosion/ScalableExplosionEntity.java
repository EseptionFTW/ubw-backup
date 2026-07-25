package net.eseption.unlimited_blade_works.entity.explosion;

import net.eseption.unlimited_blade_works.entity.ModEntities;
import net.eseption.unlimited_blade_works.entity.sword.RMSwordEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.Collections.shuffle;

public class ScalableExplosionEntity extends Entity {

    private int currentRadius = 1;
    private final int blocksPerTick = 500;
    private BlockPos explosionCenter = null;

    private static final EntityDataAccessor<Integer> MAX_RADIUS =
            SynchedEntityData.defineId(
                    ScalableExplosionEntity.class,
                    EntityDataSerializers.INT
            );
    private static final EntityDataAccessor<Float> MAX_DAMAGE =
            SynchedEntityData.defineId(
                    ScalableExplosionEntity.class,
                    EntityDataSerializers.FLOAT
            );
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(
                    ScalableExplosionEntity.class,
                    EntityDataSerializers.OPTIONAL_UUID
            );

    public ScalableExplosionEntity(EntityType<?> entityType, Level level) {super(entityType, level);}

    //at explosion radius values above 25 devalues positive x block destruction
    public ScalableExplosionEntity(Level level, Player player, int maxRadius, float maxDamage) {
        super(ModEntities.SCALABLE_EXPLOSION.get(), level);

        this.noPhysics = true;
        this.noCulling = true;

        entityData.set(OWNER_UUID, Optional.of(player.getUUID()));
        entityData.set(MAX_RADIUS, maxRadius);
        entityData.set(MAX_DAMAGE, maxDamage);
    }

    @Override
    public void tick() {
        super.tick();

        if(!this.level().isClientSide()) {

            //default final blockPositon
            if (this.explosionCenter == null) {
                this.explosionCenter = this.blockPosition();
            }

            //starting variables for safe block destruction
            BlockPos center = this.explosionCenter;
            boolean canGrief = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);

            if (canGrief) {
                List<BlockPos> blocksToDestroy = new ArrayList<>();

                //destroyLoop:
                for (int x = -currentRadius; x <= currentRadius; x++) {
                    for (int y = -currentRadius; y <= currentRadius; y++) {
                        for (int z = -currentRadius; z <= currentRadius; z++) {

                            //distances and measurements
                            double distanceSquared = (x * x) + (y * y) + (z * z);
                            double currRadiusSquared = (currentRadius * currentRadius);
                            double innerRadiusSquared = (currentRadius - 1) * (currentRadius - 1);

                            //gets block position at outer radius position, no duplicate deletes
                            //sequential radial deletion
                            if (distanceSquared <= currRadiusSquared && distanceSquared > innerRadiusSquared) {

                                BlockPos targetBlock = center.offset(x, y, z);
                                BlockState targetBlockState = this.level().getBlockState(targetBlock);

                                //if not air or blast resistant, set air
                                if (!targetBlockState.isAir() && targetBlockState.getBlock().getExplosionResistance() < 1200f) {
                                    blocksToDestroy.add(targetBlock);
                                }
                            }

                        }
                    }
                    //shuffle
                    shuffle(blocksToDestroy);

                    //actual deletion logic
                    int blocks = Math.min(blocksToDestroy.size(), blocksPerTick);
                    for (int i = 0; i < blocks; i++) {
                        this.level().setBlockAndUpdate(blocksToDestroy.get(i), Blocks.AIR.defaultBlockState());
                    }
                }

            //cangrief
            }

            //Radial damage to all entities
            AABB damageBox = new AABB(center).inflate(currentRadius);
            List<Entity> nearbyEntities = this.level().getEntities(this, damageBox);
            DamageSource explosionDamage = this.damageSources().magic();

            for (Entity entity : nearbyEntities) {
                double distance = entity.position().distanceTo(this.position());

                //if near current explosion wave
                if (distance <= currentRadius + 1) {
                    float calculatedDamage = (float) (this.getMaxDamage() * (1 - (distance / getMaxRadius())));

                    //damage step
                    if (calculatedDamage > 1) {
                        entity.hurt(explosionDamage, calculatedDamage);
                    }
                }
            }

            //move radius every 2 ticks
            if (this.tickCount % 2 == 0) {
                currentRadius++;
            }

            //discard if radius exceeds max
            if (currentRadius > getMaxRadius()) {
                this.discard();
            }
        //is clientside
        }
    //tick
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(OWNER_UUID, Optional.empty());
        entityData.define(MAX_RADIUS, 0);
        entityData.define(MAX_DAMAGE, 20f);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public UUID getPlayerUUID() {return entityData.get(OWNER_UUID).orElse(null);}

    public void setPlayerUUID(UUID playerUUID) {entityData.set(OWNER_UUID, Optional.of(playerUUID));}

    public int getMaxRadius() {return entityData.get(MAX_RADIUS);}

    public void setMaxRadius(int maxRadius) {entityData.set(MAX_RADIUS, maxRadius);}

    public float getMaxDamage() {return entityData.get(MAX_DAMAGE);}

    public void setMaxDamage(float maxDamage) {entityData.set(MAX_DAMAGE, maxDamage);}
}
