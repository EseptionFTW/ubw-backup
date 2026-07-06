package net.eseption.unlimited_blade_works.entity.sword;

import net.eseption.unlimited_blade_works.entity.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.Optional;
import java.util.UUID;

public class RMSwordEntity extends Entity {

    private boolean isFired = false;
    private Entity target = null;
    private int delay = 2;
    private int age = 20 * 20;
    private int defaultDamage = 10;
    private Vec3 lookDirection;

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

    public RMSwordEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public RMSwordEntity(Level level, Vec3 pos, Player caster, ItemStack stack, Vec3 playerRot, Boolean isGrounded) {
        super(ModEntities.RM_SWORD.get(), level);
        this.setPos(pos);
        //this.lookDirection = this.lookDirection;
        entityData.set(ITEM, stack.copy());
        entityData.set(CASTER_UUID, Optional.of(caster.getUUID()));
        entityData.set(LOOK_X,(float) playerRot.x);
        entityData.set(LOOK_Y,(float) playerRot.y);
        entityData.set(IS_GROUNDED, isGrounded);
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

        if (!isFired) {
            hover();
        } else {
            fireTick();
        }
    }

    //hovering pauses all movement
    private void hover() {}

    public void fire() {
        //particle effect at location
        setIsFired(true);
        setGrounded(false);
    }

    public void fireTick() {
        //shoots at delay and either at set target or in player look direction
        if (delay > 0) {
            delay--;
            return;
        }

        if (target != null) {
            //home in on target
            //force look direction
            //set speed
            //set acceleration
        } else {
            setDeltaMovement(lookDirection.scale(1.2d));
        }

        move(MoverType.SELF, getDeltaMovement());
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
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {

        //reloaded on startup
        entityData.set(ITEM, ItemStack.of(tag.getCompound("Weapon")));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {

        //save on logout
        tag.put("Weapon", getItemStack().save(new CompoundTag()));
    }

    //getters and setters
    public ItemStack getItemStack() {return entityData.get(ITEM);}

    //Setting

    public UUID getCaster() {return entityData.get(CASTER_UUID).orElse(null);}

    public void setCaster(UUID caster) {entityData.set(CASTER_UUID, Optional.of(uuid));}

    public boolean isGrounded() {return entityData.get(IS_GROUNDED);}

    public void setGrounded(boolean isGrounded) {entityData.set(IS_GROUNDED, isGrounded);}

    //Firing

    public boolean getIsFired() {return isFired;}

    public void setIsFired(boolean isFired) {this.isFired = isFired;}

    public void setTarget (Entity target) {this.target = target;}

    public Vec3 getLookDirection() {return this.lookDirection;}

    public void setLookDirection(Vec3 lookDirection) {this.lookDirection = lookDirection;}

    public void setLookX(float x) {entityData.set(LOOK_X, x);}

    public float getLookX() {return entityData.get(LOOK_X);}

    public void setLookY(float y) {entityData.set(LOOK_Y, y);}

    public float getLookY() {return entityData.get(LOOK_Y);}

    public void setLookZ(float z) {entityData.set(LOOK_Z, z);}

    public float getLookZ() {return entityData.get(LOOK_Z);}

    public int getFireDelay () {return this.delay;}

    public void setFireDelay (int delay) {this.delay = delay;}
}
