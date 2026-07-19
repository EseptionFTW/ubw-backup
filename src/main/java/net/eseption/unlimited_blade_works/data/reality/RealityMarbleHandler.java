package net.eseption.unlimited_blade_works.data.reality;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.arena.*;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.network.packets.reality.RealityMarbleClientEffectsSyncPacket;
import net.eseption.unlimited_blade_works.util.ManaUsageUtil;
import net.eseption.unlimited_blade_works.util.RealityMarbleUtils;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.eseption.unlimited_blade_works.worldgen.teleport.RealityMarbleTeleporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public class RealityMarbleHandler {

    private static int NEXT_ARENA_ID = 0;
    private static UBWType ubwType = null;

    public static void activateEnterWithNearbyLiving(ServerPlayer caster) {
        ServerLevel targetLevel = caster.server.getLevel(ModDimensions.REALITY_MARBLE);
        if (targetLevel == null) return;

        var ubw = caster.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;
        ubwType = ubw.getUbwType();

        //mana cost
        ManaUsageUtil.consumeMana(ubwType, 650, caster);

        //creates arena
        ArenaInstance arena = ArenaManager.createArena(
                caster.getUUID(),
                ubwType
        );

        ArenaGenerator.generate(
                targetLevel,
                arena
        );

        //creates session logger
        RealityMarbleSession session = new RealityMarbleSession(
                caster.level().dimension(),
                caster.position(),
                caster.getYRot(),
                caster.getXRot(),
                Vec3.ZERO,
                caster.getUUID()
        );

        session.arenaID = arena.getArenaId();

        //gets caster pos then joins session (caster removed from session)
        Vec3 casterPos = caster.position();
        RealityMarbleManager.onJoin(caster, session);

        //gets list of entities where caster was in level
        List<Entity> entities = getEntitiesInRadius(caster, 30);

        //fog renderer starts up
        ModMessages.sendToPlayer(
                new RealityMarbleClientEffectsSyncPacket(true, arena.ubwType),
                caster
        );

        //teleports caster
        casterEnter(caster, arena.center);

        //Adds to arena (if not will break)
        arena.entitiesInArena.add(caster.getUUID());

        //Weather
        ArenaAtmosphereManager.applyAtmosphere(caster.serverLevel(), arena.ubwType);

        //teleports entities with offset
        for (Entity entity : entities) {
            Vec3 relativeOffset = entity.position().subtract(casterPos);
            Vec3 targeRMtPos = arena.center.add(relativeOffset);

            entityEnter(entity, targetLevel, targeRMtPos, session.arenaID);
        }
    }

    public static List<Entity> getEntitiesInRadius(ServerPlayer caster, double radius) {
        return caster.level().getEntities(
                caster,
                caster.getBoundingBox().inflate(radius),
                entity -> entity.isAlive() && !(entity instanceof ArmorStand)
        );
    }

    public static void casterEnter(ServerPlayer player, Vec3 arenaCenter) {
        //Check Null Level
        ServerLevel targetLevel = player.server.getLevel(ModDimensions.REALITY_MARBLE);
        if (targetLevel == null) return;

        //Teleports Caster
        player.changeDimension(
                targetLevel,
                new RealityMarbleTeleporter(arenaCenter));

        //Sets Capability and default vars
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);

        ubw.setInsideRealityMarble(true);
        ubw.setUbwActive(true);
        ubw.setHasClashBuff(false);
        ubw.setCooldown(5 * 20);
    }

    public static void exit(ServerPlayer player) {

        RealityMarbleUtils.deconstructMarble(player);
    }

    //teleports entity inside UBW while ignoring players
    public static void entityEnter(Entity entity, ServerLevel targetLevel, Vec3 rmPos, int passedArenaID) {

        UUID sessionEntityUUID = entity.getUUID();
        Entity newEntity = entity;

        //collects UUID and assigns data to new created entity
        if (!(entity instanceof  ServerPlayer)) {

            //create entity and check null
            newEntity = entity.getType().create(targetLevel);
            if (newEntity == null) return;

            //copy entity data
            newEntity.restoreFrom(entity);
            newEntity.load(entity.saveWithoutId(new CompoundTag()));
            sessionEntityUUID = newEntity.getUUID();
        }

        // stores session data
        RealityMarbleSession session = new RealityMarbleSession(
                entity.level().dimension(),
                entity.position(),
                entity.getYRot(),
                entity.getXRot(),
                rmPos,
                sessionEntityUUID
        );

        session.arenaID = passedArenaID;

        // 2. Handle player vs non-player separately
        if (entity instanceof ServerPlayer player) {
            ArenaInstance arena = ArenaManager.getArena(passedArenaID);
            if (arena == null) return;

            //fog renderer starts up
            ModMessages.sendToPlayer(
                    new RealityMarbleClientEffectsSyncPacket(true, arena.ubwType),
                    player
            );

            //Join session
            RealityMarbleManager.onJoin(player, session);

            //Enter
            player.changeDimension(
                    targetLevel,
                    new RealityMarbleTeleporter(rmPos)
            );

            //Adds to arena
            arena.entitiesInArena.add(player.getUUID());

        } else {
            ArenaInstance arena = ArenaManager.getArena(passedArenaID);

            //joins manager and moves to dimension
            RealityMarbleManager.onJoin(newEntity, session);

            newEntity.moveTo(rmPos.x, rmPos.y, rmPos.z, entity.getYRot(), entity.getXRot());
            targetLevel.addFreshEntity(newEntity);

            //add to arena instance data
            arena.entitiesInArena.add(newEntity.getUUID());

            entity.discard();
        }
    }

    //temp
    public static void resetArenaId() {
        NEXT_ARENA_ID = 0;
    }
}
