package net.eseption.unlimited_blade_works.entity.sword;

import net.eseption.unlimited_blade_works.entity.ModEntities;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.Optional;
import java.util.UUID;

public class RMSwordEntity extends Entity {

    private Entity target = null;
    private int delay = 2;
    private int age = 10 * 20;
    private final int defaultDamage = 12;
    private Vec3 lookDirection = Vec3.ZERO;

    //DataHolders
    private static final EntityDataAccessor<Optional<UUID>> CASTER_UUID =
            SynchedEntityData.defineId(
                    RMSwordEntity.class,
                    EntityDataSerializers.OPTIONAL_UUID
            );
    private static final EntityDataAccessor<ItemStack> ITEM =
            SynchedEntityData.defineId(
                    RMSwordEntity.class,
                    EntityDataSerializers.ITEM_STACK
            );
    private static final EntityDataAccessor<Float> LOOK_X =
            SynchedEntityData.defineId(
                    RMSwordEntity.class,
                    EntityDataSerializers.FLOAT
            );
    private static final EntityDataAccessor<Float> LOOK_Y =
            SynchedEntityData.defineId(
                    RMSwordEntity.class,
                    EntityDataSerializers.FLOAT
            );
    private static final EntityDataAccessor<Float> LOOK_Z =
            SynchedEntityData.defineId(
                    RMSwordEntity.class,
                    EntityDataSerializers.FLOAT
            );
    private static final EntityDataAccessor<Boolean> IS_GROUNDED =
            SynchedEntityData.defineId(
                    RMSwordEntity.class,
                    EntityDataSerializers.BOOLEAN
            );
    private static final EntityDataAccessor<Boolean> IS_FIRED =
            SynchedEntityData.defineId(
                    RMSwordEntity.class,
                    EntityDataSerializers.BOOLEAN
            );

    public RMSwordEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public RMSwordEntity(Level level, Vec3 pos, Player caster, ItemStack stack, Vec3 playerRot, Boolean isGrounded) {
        super(ModEntities.RM_SWORD.get(), level);
        this.setPos(pos);
        entityData.set(ITEM, stack.copy());
        entityData.set(CASTER_UUID, Optional.of(caster.getUUID()));
        entityData.set(LOOK_X,(float) playerRot.x);
        entityData.set(LOOK_Y,(float) playerRot.y);
        entityData.set(LOOK_Z, (float) playerRot.z);
        entityData.set(IS_GROUNDED, isGrounded);
        entityData.set(IS_FIRED, false);
    }

    @Override
    public void tick() {
        super.tick();

        if (!isGrounded()) {
            age--;
        }

        if (age <= 0) {
            discard();
        }

        if (!isFired()) {
            hover();
        } else {
            fireTick();
        }
    }

    //hovering pauses all movement
    private void hover() {this.setDeltaMovement(Vec3.ZERO);}

    public void fire(Entity targetEntity, Vec3 lookVec) {
        this.target = targetEntity;
        this.lookDirection = lookVec;
        setIsFired(true);
        setGrounded(false);

        //particle effect at location
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 10, 0.2, 0.2, 0.2, 0.1);
        }
    }

    public void fireTick() {
        //shoots at delay and either at set target or in player look direction
        if (delay > 0) {
            delay--;
            return;
        }

        Vec3 movementVecDir;

        if (target != null && target.isAlive()) {

            //track target location of center of bounding box
            Vec3 targetPos = this.target.position().add(0, this.target.getBbHeight() / 2, 0);
            movementVecDir = targetPos.subtract(this.position()).normalize();

            //look at entity
            this.lookAt(EntityAnchorArgument.Anchor.EYES, targetPos);
        } else {
            //move in straight line
            movementVecDir = this.lookDirection.normalize();

            //look in movement direction
            this.lookAt(EntityAnchorArgument.Anchor.EYES, this.position().add(movementVecDir.scale(10)));
        }

        //temp checkers
        this.setYRot(this.getYRot());
        this.setXRot(this.getXRot());

        this.setYHeadRot(this.getYRot());
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();

        //the glitch is it keeps going to default -90 90 so it needs to be set properly and universally
        //bypass rotation somehow or calculate from setting look then immediately set lookX and LookY

        //sets blade rotation for renderer update
        float currentYaw = this.getYRot();
        float currentPitch = this.getXRot();

        //System.out.println( currentYaw +" X_Y "+ currentPitch);

        if (!(currentYaw < -89.9) || !(currentPitch > 89.9)) {
            this.entityData.set(LOOK_X, currentPitch - 45);
            this.entityData.set(LOOK_Y, currentYaw + 90);
            //System.out.println( currentYaw +" X_Y "+ currentPitch);
        }

        //set move speed
        this.setDeltaMovement(movementVecDir.scale(1.2d));
        this.move(MoverType.SELF, movementVecDir);
        this.hasImpulse = true;

        //stop on block collision
        if(this.horizontalCollision || this.verticalCollision) {
            this.setIsFired(false);
            this.setDeltaMovement(Vec3.ZERO);
            age-= 80;
            return;
        }

        //Hitbox detection (dont detect while stationary)
        if (!this.level().isClientSide()  && this.getDeltaMovement().lengthSqr() > 0.01d) {
            checkCollisions();
        }
    }

    private void checkCollisions() {
        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);

        if (hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHitResult = (EntityHitResult) hitResult;
            Entity targetHit = entityHitResult.getEntity();

            //hurt then discard
            targetHit.hurt(this.damageSources().magic(), defaultDamage);
            this.discard();
        }
    }

    //checks if sword entity can hit target
    protected boolean canHitEntity(Entity target) {
        if (target.isSpectator() || !target.isAlive() || !target.isPickable()) return false;
        //cant hurt caster or friends(teams)/pets
        return this.getOwner() == null || !this.getOwner().isAlliedTo(target);
    }

    public Entity getOwner() {
        return this.entityData.get(CASTER_UUID).map(uuid -> this.level().getPlayerByUUID(uuid)).orElse(null);
    }

    private float getWeaponDamage() {
        Item weapon = getItemStack().getItem();
        return defaultDamage;
    }

    //tells forge how to spawn this entity
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected void defineSynchedData() {
        //Default Stack
        entityData.define(ITEM, ItemStack.EMPTY);
        entityData.define(CASTER_UUID, Optional.empty());
        entityData.define(LOOK_X, 0f);
        entityData.define(LOOK_Y, 0f);
        entityData.define(LOOK_Z, 0f);
        entityData.define(IS_GROUNDED, Boolean.TRUE);
        entityData.define(IS_FIRED, Boolean.FALSE);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {

        //reloaded on startup
        entityData.set(ITEM, ItemStack.of(tag.getCompound("Weapon")));
        //
        this.entityData.set(LOOK_X, tag.getFloat("LookX"));
        this.entityData.set(LOOK_Y, tag.getFloat("LookY"));
        this.entityData.set(LOOK_Z, tag.getFloat("LookZ"));
        this.setGrounded(tag.getBoolean("Grounded"));
        this.setIsFired(tag.getBoolean("Fired"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {

        //save on logout
        tag.put("Weapon", getItemStack().save(new CompoundTag()));
        //
        tag.putFloat("LookX", getLookX());
        tag.putFloat("LookY", getLookY());
        tag.putFloat("LookZ", getLookZ());
        tag.putBoolean("Grounded", isGrounded());
        tag.putBoolean("Fired", isFired());
    }

    //getters and setters
    public ItemStack getItemStack() {return entityData.get(ITEM);}

    //Setting

    public UUID getCaster() {return entityData.get(CASTER_UUID).orElse(null);}

    public void setCaster(UUID caster) {entityData.set(CASTER_UUID, Optional.of(uuid));}

    public boolean isGrounded() {return entityData.get(IS_GROUNDED);}

    public void setGrounded(boolean isGrounded) {entityData.set(IS_GROUNDED, isGrounded);}

    //Firing

    public boolean isFired() {return entityData.get(IS_FIRED);}

    public void setIsFired(boolean isFired) {entityData.set(IS_FIRED, isFired);}

    public void setTarget (Entity target) {this.target = target;}

    //public Vec3 getLookDirection() {return this.lookDirection;}

    //public void setLookDirection(Vec3 lookDirection) {this.lookDirection = lookDirection;}

    public void setLookX(float x) {entityData.set(LOOK_X, x);}

    public float getLookX() {return entityData.get(LOOK_X);}

    public void setLookY(float y) {entityData.set(LOOK_Y, y);}

    public float getLookY() {return entityData.get(LOOK_Y);}

    public void setLookZ(float z) {entityData.set(LOOK_Z, z);}

    public float getLookZ() {return entityData.get(LOOK_Z);}

    public int getFireDelay () {return this.delay;}

    public void setFireDelay (int delay) {this.delay = delay;}
}
