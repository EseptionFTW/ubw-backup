package net.eseption.unlimited_blade_works.data;

import net.eseption.unlimited_blade_works.data.arena.ArenaInstance;
import net.eseption.unlimited_blade_works.data.arena.ArenaManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RealityMarbleManager {

    public static final Map<UUID, RealityMarbleSession> REALITY_MARBLE_SESSION_MAP = new HashMap<>();

    public static void onJoin(Entity entity, RealityMarbleSession session) {
        REALITY_MARBLE_SESSION_MAP.put(entity.getUUID(), session);
    }

    public static RealityMarbleSession get(Entity entity) {
        return REALITY_MARBLE_SESSION_MAP.get(entity.getUUID());
    }

    public static boolean isInside(Entity entity) {
        return REALITY_MARBLE_SESSION_MAP.containsKey(entity.getUUID());
    }

    //temp
    public static void clearIfEmpty() {
        if (REALITY_MARBLE_SESSION_MAP.isEmpty()) {
            RealityMarbleHandler.resetArenaId();
        }
    }

    public static boolean isOwner(Entity entity) {

        RealityMarbleSession session = get(entity);
        if (session == null) return false;

        ArenaInstance arena = ArenaManager.getArena(session.arenaID);
        if (arena == null) return false;

        return arena.getCasterUUID().equals(entity.getUUID());
    }


    public static void onLeave(Entity entity) {
        REALITY_MARBLE_SESSION_MAP.remove(entity.getUUID());
    }

}


