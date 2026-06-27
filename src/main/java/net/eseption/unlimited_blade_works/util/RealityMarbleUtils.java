package net.eseption.unlimited_blade_works.util;

import net.eseption.unlimited_blade_works.data.RealityMarbleManager;
import net.eseption.unlimited_blade_works.data.RealityMarbleSession;
import net.eseption.unlimited_blade_works.data.arena.ArenaInstance;
import net.eseption.unlimited_blade_works.data.arena.ArenaManager;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.network.packets.RealityMarbleClientEffectsSyncPacket;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.eseption.unlimited_blade_works.worldgen.teleport.RealityMarbleTeleporter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;


import java.util.UUID;

public class RealityMarbleUtils {

    public static void deconstructMarble(ServerPlayer caster) {

        //Collects Session, Arena, Level and Original Level
        RealityMarbleSession session = RealityMarbleManager.get(caster);
        if (session == null) return;
        int arenaID = session.arenaID;
        ArenaInstance arenaInstance = ArenaManager.getArena(arenaID);
        ServerLevel marbleLevel = caster.server.getLevel(ModDimensions.REALITY_MARBLE);
        ServerLevel originalLevel = caster.server.getLevel(session.originalDim);

        //Check Null for Above
        if (arenaInstance == null ||
                marbleLevel == null ||
                originalLevel == null) return;

        //Teleport Entities
        for (UUID entityID : arenaInstance.entitiesInArena) {
            //Check Null
            Entity entity = marbleLevel.getEntity(entityID);
            if (entity != null) {
                if (entity instanceof ServerPlayer player) {
                    returnPlayer(player);
                } else {
                    ArenaManager.releaseEntity(entity);
                }
            }
        }

        //Returns caster
        returnPlayer(caster);

        //Remove Arena
        ArenaManager.safeReleaseArena(arenaID);

        //Clear All Arenas If None Exist
        RealityMarbleManager.clearIfEmpty();
    }

    public static void returnPlayer(ServerPlayer player) {
        //Collects Session, Arena, Level and Original Level
        RealityMarbleSession session = RealityMarbleManager.get(player);
        if (session == null) return;
        ServerLevel originalLevel = player.server.getLevel(session.originalDim);
        //Check Null for Level
        if (originalLevel == null) return;

        //Teleport Player
        player.changeDimension(originalLevel,
                new RealityMarbleTeleporter(session.originalPos)
        );

        //Remove Session
        RealityMarbleManager.onLeave(player);

        //clear capability for caster vs player
        //(deactivate UBW vs deactivate UBW buff)#
        //cooldown high vs cooldown lower e.g 60 vs 40
        //send fog // send packets

        //Fog renderer starts up
        ModMessages.sendToPlayer(
                new RealityMarbleClientEffectsSyncPacket(false, null),
                player
        );
    }
}
