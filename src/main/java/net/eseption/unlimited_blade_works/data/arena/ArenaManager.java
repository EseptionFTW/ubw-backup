package net.eseption.unlimited_blade_works.data.arena;

import net.eseption.unlimited_blade_works.data.reality.RealityMarbleManager;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleSession;
import net.eseption.unlimited_blade_works.worldgen.teleport.RealityMarbleTeleporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;


import java.util.*;

public class ArenaManager {
    //get arena
    //undo arena
    //lookup arenas

    private static final Map<Integer, ArenaInstance> ACTIVE_ARENAS = new HashMap<>();
    private static final Queue<Integer> FREE_ARENAS = new LinkedList<>();

    private static int NEXT_ARENA_ID = 0;

    private static final int ARENA_SPACING = 2500;
    public static final int ARENA_Y = 104;

    public static ArenaInstance createArena(UUID casterUUID, UBWType ubwType) {

        int arenaID;
        //checks for free arenas
        if (!FREE_ARENAS.isEmpty()) {
            arenaID = FREE_ARENAS.poll();
        } else {
            arenaID = NEXT_ARENA_ID++;
        }

        //creates staring pos
        Vec3 center = new Vec3((arenaID * ARENA_SPACING) + 0.5, ARENA_Y, 0.5);

        //creates arena
        ArenaInstance arenaInstance = new ArenaInstance(arenaID, casterUUID, center, ubwType);

        ACTIVE_ARENAS.put(arenaID, arenaInstance);
        return arenaInstance;
    }

    public static void safeReleaseArena(int arenaID) {

        //checks to ensure arena is there then removes it
        if (ACTIVE_ARENAS.remove(arenaID) != null) {
            FREE_ARENAS.add(arenaID);
        }
    }

    public static ArenaInstance getArena(int arenaID) {
        return ACTIVE_ARENAS.get(arenaID);
    }

    public static Collection<ArenaInstance> getActiveArenas() {
            return ACTIVE_ARENAS.values();
    }

    public static boolean isArenaActive(int arenaID) {
        return ACTIVE_ARENAS.containsKey(arenaID);
    }

    //unused do to managing loop outside
    public static void releaseEntities(int arenaID, ServerLevel originalLevel) {

        ArenaInstance arena = ACTIVE_ARENAS.get(arenaID);
        if (arena == null) return;


        Vec3 center = arena.getCenter();

        double radius = 100;

        List<Entity> entities = originalLevel.getEntities(
                null,
                new AABB(
                        center.x - radius, 0, center.z - radius,
                        center.x + radius, 300, center.z + radius
                )
        );

        for (Entity entity : entities) {

            RealityMarbleSession session = RealityMarbleManager.get(entity);
            if (session == null) continue;

            if (entity instanceof ServerPlayer player) {

                player.changeDimension(
                        originalLevel,
                        new RealityMarbleTeleporter(session.originalPos)
                );

            } else {
                Entity newEntity = entity.changeDimension(originalLevel);
                if (newEntity != null) {
                    newEntity.teleportTo(
                            session.originalPos.x,
                            session.originalPos.y,
                            session.originalPos.z
                    );
                }
            }
        }
    }

    public static void releaseEntity(Entity entity) {

        RealityMarbleSession session = RealityMarbleManager.get(entity);
        if (session == null) return;

        ServerLevel originalLevel = entity.getServer().getLevel(session.originalDim);

        if (originalLevel == null) return;

        if (entity instanceof ServerPlayer player) {

            player.changeDimension(
                    originalLevel,
                    new RealityMarbleTeleporter(session.originalPos)
            );

        } else {

            //creates new entity to move into dimension
            Entity newEntity = entity.getType().create(originalLevel);

            if (newEntity == null) return;

            //get data from entity
            newEntity.restoreFrom(entity);
            newEntity.load(entity.saveWithoutId(new CompoundTag()));

            newEntity.moveTo(session.originalPos.x, session.originalPos.y, session.originalPos.z, entity.getYRot(), entity.getXRot());
            originalLevel.addFreshEntity(newEntity);

            entity.discard();


        }

        RealityMarbleManager.onLeave(entity);
    }
}
