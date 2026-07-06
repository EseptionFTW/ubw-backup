package net.eseption.unlimited_blade_works.util;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleManager;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleSession;
import net.eseption.unlimited_blade_works.data.arena.ArenaInstance;
import net.eseption.unlimited_blade_works.data.arena.ArenaManager;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.network.packets.reality.RealityMarbleClientEffectsSyncPacket;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.eseption.unlimited_blade_works.worldgen.teleport.RealityMarbleTeleporter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;


import java.util.UUID;

//correct deloading of caster sword entities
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

        //before caster to ensure no deloads
        //Gets all remaining entities and discards (delete using caster UUID and entity typing)

        //was broken due to duplicate UBW PlayerLogouts, will check later
        try {
            for (Entity entity : marbleLevel.getAllEntities()) {
                if (entity == null) return;
                //check entity type
                //get entity data == caster.UUID
                entity.discard();
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            return;
            //throw new RuntimeException(e);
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

        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);

        if (ubw.isUbwActive() || ubw.isHasClashBuff()) {
            switch (ubw.getUbwType()) {

                //Change Archers After Testing
                case ARCHER -> {
                    ubw.setCooldown(15 * 20);
                    ubw.setDuration(60 * 20);
                }
                case SHIROU -> {
                    ubw.setCooldown(90 * 20);
                    ubw.setDuration(60 * 20);
                }
                case OATH_UNDER_SNOW -> {
                    ubw.setCooldown(75 * 20);
                    ubw.setDuration(60 * 20);
                }
            }
        }

        ubw.setInsideRealityMarble(false);
        ubw.setUbwActive(false);
        ubw.setHasClashBuff(false);

        //send packets

        //Fog renderer starts up
        ModMessages.sendToPlayer(
                new RealityMarbleClientEffectsSyncPacket(false, null),
                player
        );
    }
}
