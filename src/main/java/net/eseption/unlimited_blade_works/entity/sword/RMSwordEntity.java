package net.eseption.unlimited_blade_works.entity.sword;

import net.eseption.unlimited_blade_works.entity.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RMSwordEntity extends Entity {

    private ItemStack itemStack;

    public RMSwordEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.itemStack = ItemStack.EMPTY;
    }

    public RMSwordEntity(Level level, Vec3 pos, ItemStack stack) {
        super(ModEntities.RM_SWORD.get(), level);
        this.setPos(pos);
        this.itemStack = stack.copy();
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
