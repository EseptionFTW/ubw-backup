package net.eseption.unlimited_blade_works.entity.aias;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapability;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.arena.UBWType;
import net.eseption.unlimited_blade_works.entity.ModEntities;
import net.eseption.unlimited_blade_works.util.ManaUsageUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class RhoAiasEntity extends Entity {

    private static final EntityDataAccessor<Integer> MAX_SHIELDS =
            SynchedEntityData.defineId(
                    RhoAiasEntity.class,
                    EntityDataSerializers.INT
            );
    private static final EntityDataAccessor<Integer> CURRENT_SHIELDS =
            SynchedEntityData.defineId(
                    RhoAiasEntity.class,
                    EntityDataSerializers.INT
            );
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(
                    RhoAiasEntity.class,
                    EntityDataSerializers.OPTIONAL_UUID
            );

    private int currentShieldHealth = 50;
    private int aliveTime = 0;
    private UBWType ubwType;

    public RhoAiasEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public RhoAiasEntity(Level level, ServerPlayer player, int maxShields, UBWType ubwType) {
        super(ModEntities.RHO_AIAS.get(), level);

        this.noPhysics = true;

        entityData.set(MAX_SHIELDS, maxShields);
        entityData.set(CURRENT_SHIELDS, maxShields);
        entityData.set(OWNER_UUID, Optional.of(player.getUUID()));
        this.ubwType = ubwType;
    }

    @Override
    public void tick() {
        super.tick();

        if(this.level().isClientSide()) return;

        Optional<UUID> playerUUID = this.entityData.get(OWNER_UUID);
        if (playerUUID.isEmpty()) {
            this.discard();
            return;
        }

        Player player = this.level().getPlayerByUUID(playerUUID.get());

        //discards if player dead/ not shifting or not in level
        if (player == null || !player.isAlive() || !player.isShiftKeyDown() || player.level() != this.level()) {
            this.discard();
            return;
        }

        //move in front of player
        updatePositionRotation(player);

        //projectile damage logic
        blockProjectiles();

        //block and push
        blockMeleeAndPush(player);
    }

    private void updatePositionRotation(Player player) {
        int shields = this.entityData.get(CURRENT_SHIELDS);

        //1 block look vectors
        Vec3 lookVector = player.getLookAngle();
        double targetX = player.getX() + lookVector.x;
        double targetY = player.getY() + player.getEyeHeight() + lookVector.y * 2.0 - 0.5;
        double targetZ = player.getZ() + lookVector.z;

        //set local position and rotation
        this.setPos(targetX, targetY, targetZ);
        this.setXRot(player.getXRot());
        this.setYRot(player.getYRot());

        //bounding box size based on shields
        double length = shields * 0.35;
        double scaleX = targetX + lookVector.x * length;
        double scaleY = targetY + lookVector.y * length;
        double scaleZ = targetZ + lookVector.z * length;

        AABB dynamicHitbox = new AABB(targetX, targetY, targetZ, scaleX, scaleY, scaleZ).inflate(1.5, 1.5, 0.0);
        this.setBoundingBox(dynamicHitbox);
    }

    public void damageShield(int damage) {
        int shields = this.entityData.get(CURRENT_SHIELDS);
        this.currentShieldHealth -= damage;

        Optional<UUID> playerUUID = this.entityData.get(OWNER_UUID);
        if (playerUUID.isEmpty()) {
            this.discard();
            return;
        }

        if (this.currentShieldHealth <=0) {
            shields--;
            this.entityData.set(CURRENT_SHIELDS, shields);
            this.currentShieldHealth = 50;

            //shield break noise

            Player entityOwner = this.level().getPlayerByUUID(playerUUID.get());
            if (entityOwner instanceof ServerPlayer serverPlayer) {
                var ubw = serverPlayer.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
                if (ubw != null) {
                    //High mana cost on break
                    ManaUsageUtil.consumeMana(ubw.getUbwType(), 200, serverPlayer);
                }

                //mana too low
                if (ubw.getCurrentMana() < UBWPlayerCapability.UBW_DESTROY_THRESHOLD) {
                    this.discard();
                }
            }

            //all shields broken
            if (shields <= 0) {

                //final flower break noise

                this.discard();
            }
        }
    }

    private void blockProjectiles() {
        List<Entity> projectiles = this.level().getEntities(this, this.getBoundingBox(), entity -> entity instanceof Projectile);

        for (Entity e : projectiles) {
            Projectile currProje = (Projectile) e;

            //dont block owner attacks
            if(currProje.getOwner() != null && currProje.getOwner().getUUID().equals(this.entityData.get(OWNER_UUID))) {
                continue;
            }

            //calculate damage based on velocity
            double velocity = currProje.getDeltaMovement().length();
            int damage = 1 + Math.max(5, (int) (velocity * 3));

            //discard projectile afterward;
            currProje.discard();

            //damage
            damageShield(damage);
        }
    }

    private void blockMeleeAndPush(Player player) {
        //grab collision boxes
        List<LivingEntity> enemies = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox(),
                entity -> !entity.getUUID().equals(player.getUUID()));

        //push along look vector
        Vec3 pushVector = player.getLookAngle().normalize();

        for (LivingEntity enemy : enemies) {
            //grab attack damage
            double attackDamage = 1.0; //default
            if (enemy.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                attackDamage = enemy.getAttributeValue(Attributes.ATTACK_DAMAGE);
            }

            //Damage shield based on attack value
            damageShield((int) attackDamage);

            //pushback
            double pushStrength = 0.6;
            enemy.setDeltaMovement(pushVector.x * pushStrength, 0.2, pushVector.z * pushStrength);
            enemy.hurtMarked = true; // Tell the server to force-sync movement updates to the client
        }
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(MAX_SHIELDS, 1);
        entityData.define(CURRENT_SHIELDS, 1);
        entityData.define(OWNER_UUID, Optional.empty());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(MAX_SHIELDS, tag.getInt("MaxShields"));
        this.entityData.set(CURRENT_SHIELDS, tag.getInt("CurrentShields"));
        if (tag.contains("OwnerUUID")) this.entityData.set(OWNER_UUID, Optional.of(tag.getUUID("OwnerUUID")));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("MaxShields", this.entityData.get(MAX_SHIELDS));
        tag.putInt("CurrentShields", this.entityData.get(CURRENT_SHIELDS));
        if (this.entityData.get(OWNER_UUID).isPresent()) tag.putUUID("OwnerUUID", Objects.requireNonNull(this.entityData.get(OWNER_UUID).orElse(null)));

    }
}
