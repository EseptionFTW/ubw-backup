package net.eseption.unlimited_blade_works.event;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.RealityMarbleManager;
import net.eseption.unlimited_blade_works.data.RealityMarbleSession;
import net.eseption.unlimited_blade_works.data.arena.ArenaInstance;
import net.eseption.unlimited_blade_works.data.arena.ArenaManager;
import net.eseption.unlimited_blade_works.data.arena.UBWType;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.network.packets.RealityMarbleClientEffectsSyncPacket;
import net.eseption.unlimited_blade_works.util.RealityMarbleUtils;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.eseption.unlimited_blade_works.worldgen.teleport.RealityMarbleTeleporter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID)
public class PlayerRealityMarbleEvents {


    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {

            //Get Check Session And Arena
            RealityMarbleSession session = RealityMarbleManager.get(player);
            if (session == null) return;
            ArenaInstance arena = ArenaManager.getArena(session.arenaID);
            if (arena == null) return;

            //Arena Caster Death, Arena Player RETURN
            if (arena.getCasterUUID().equals(player.getUUID())) {
                if (arena.ubwType == UBWType.OATH_UNDER_SNOW) {
                    RealityMarbleUtils.deconstructMarble(player);
                    //player capability deactivate UBW
                    event.cancel();
                    player.setHealth(4.0F);
                } else {
                    RealityMarbleUtils.deconstructMarble(player);
                    //player capability deactivate UBW
                }
            } else {
                RealityMarbleUtils.returnPlayer(player);
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {

        }
        if (event.getEntity() instanceof ServerPlayer player) {
            //Get Check Session And Arena
            RealityMarbleSession session = RealityMarbleManager.get(player);
            if (session == null) return;
            ArenaInstance arena = ArenaManager.getArena(session.arenaID);
            if (arena == null) return;

            if (arena.getCasterUUID().equals(player.getUUID())) {
                RealityMarbleUtils.deconstructMarble(player);
                //player capability deactivate UBW
            }
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        //Player Should Never Log Into The Reality Marble Without A Session.
        if (player.level().dimension() != ModDimensions.REALITY_MARBLE) return;
        if (RealityMarbleManager.REALITY_MARBLE_SESSION_MAP.containsKey(player.getUUID())) return;

        ServerLevel overworld = player.server.overworld();

        //Teleport To Bed Or World Spawn
        BlockPos respawnPos = player.getRespawnPosition();
        Vec3 targetPos;

        if (respawnPos != null) {
            targetPos = Vec3.atBottomCenterOf(respawnPos);
        } else {
            targetPos = Vec3.atBottomCenterOf(overworld.getSharedSpawnPos());
        }

        player.changeDimension(
                overworld,
                new RealityMarbleTeleporter(targetPos)
        );

        ModMessages.sendToPlayer(
                new RealityMarbleClientEffectsSyncPacket(false, null),
                player
        );
    }

    //if on kill keep data
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;

        event.getOriginal().reviveCaps();

        event.getOriginal().getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW)
                .ifPresent(oldData -> {
                    event.getEntity().getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW)
                            .ifPresent(newData -> {
                                //gets old typing and sets all bools to false
                                newData.copyData(oldData);
                                newData.setCooldown(newData.getDuration());
                                newData.setHasClashBuff(false);
                                newData.setUbwActive(false);
                                newData.setInsideRealityMarble(false);
                            });
                });

        event.getOriginal().invalidateCaps();
    }



}
