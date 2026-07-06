package net.eseption.unlimited_blade_works.data.chant;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleHandler;;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChantManager {

    private static final int TICKS_PER_LINE = 30;
    private static final Map<UUID, ChantSession> ACTIVE_CHANTS = new HashMap<>();

    //starts chant by getting per UBW Type chant info and places particles
    public static void startChant(ServerPlayer caster) {//, UBWType ubwType, boolean mastery) {

        //Stops constant button pressing from activating second chant
        if (ACTIVE_CHANTS.containsKey(caster.getUUID())) return;

        //change massive capability once chant data more centralised
        caster.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).ifPresent(ubw -> {


            String[] chants = ChantLines.getChant(ubw.getUbwType(), ubw.isMastery());

            int maxLineTime =
                    switch (ubw.getUbwType()) {
                        case ARCHER -> 30;
                        case SHIROU -> 40;
                        case OATH_UNDER_SNOW -> 45;
            };

            int maxPauseTime =
                    switch (ubw.getUbwType()) {
                        case ARCHER -> 600; //30s
                        case SHIROU -> 20; //1s
                        case OATH_UNDER_SNOW -> 100; //5s
            };

            ChantSession chantSession = new ChantSession(
                    chants, maxLineTime, maxPauseTime);

            ACTIVE_CHANTS.put(caster.getUUID(), chantSession);


            ServerLevel serverLevel = caster.serverLevel();
            //Sudden Flash
            serverLevel.sendParticles(ParticleTypes.FLASH, caster.getX(), caster.getY() + 1.0, caster.getZ(), 10, 0.5, 0.5, 0.5, 0.0);


        });
    }

    public static void chantTick(ServerPlayer caster) {
        ChantSession chantSession = ACTIVE_CHANTS.get(caster.getUUID());

        //Check return
        if (chantSession == null) return;

        caster.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).ifPresent(ubw -> {
            chantSession.setHoldingKey(ubw.isHoldingChantKey());
        });

        chantSession.updateTick(caster);

        if (!chantSession.isChanting()) {

            if(chantSession.isCompleted()) {
                endChant(caster);
            } else {
                terminateChant(caster);

            }
        }

    }

    public static ChantSession get(ServerPlayer caster) {
        return ACTIVE_CHANTS.get(caster.getUUID());
    }

    public static void terminateChant(ServerPlayer caster) {
        ACTIVE_CHANTS.remove(caster.getUUID());
    }

    public static void endChant(ServerPlayer caster) {
        ACTIVE_CHANTS.remove(caster.getUUID());
        RealityMarbleHandler.activateEnterWithNearbyLiving(caster);
    }
}




