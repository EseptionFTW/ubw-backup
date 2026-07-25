package net.eseption.unlimited_blade_works.entity;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.entity.aias.RhoAiasEntity;
import net.eseption.unlimited_blade_works.entity.explosion.ScalableExplosionEntity;
import net.eseption.unlimited_blade_works.entity.sword.RMSwordEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Unlimited_blade_works.MODID);

    public static final RegistryObject<EntityType<RMSwordEntity>> RM_SWORD =
            ENTITY_TYPES.register("rm_sword_entity",() -> EntityType.Builder.<RMSwordEntity>of(RMSwordEntity::new, MobCategory.MISC)
                            .sized(0.95f, 0.95f)
                            .fireImmune()
                            .build("rm_sword_entity"));
    public static final RegistryObject<EntityType<ScalableExplosionEntity>> SCALABLE_EXPLOSION =
            ENTITY_TYPES.register("scalable_explosion_entity", () -> EntityType.Builder.<ScalableExplosionEntity>of(ScalableExplosionEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .fireImmune()
                            .build("scalable_explosion_entity"));
    public static final RegistryObject<EntityType<RhoAiasEntity>> RHO_AIAS =
            ENTITY_TYPES.register("rho_aias_entity", () -> EntityType.Builder.<RhoAiasEntity>of(RhoAiasEntity::new, MobCategory.MISC)
                    .sized(3.0f, 3.0f)
                    .fireImmune()
                    .build("rho_aias_entity"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);}

}
