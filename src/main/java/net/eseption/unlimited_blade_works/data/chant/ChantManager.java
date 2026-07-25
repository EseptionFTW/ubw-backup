package net.eseption.unlimited_blade_works.data.chant;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.arena.UBWType;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleHandler;;
import net.eseption.unlimited_blade_works.entity.aias.RhoAiasEntity;
import net.eseption.unlimited_blade_works.util.ManaUsageUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChantManager {

    private static final int TICKS_PER_LINE = 30;
    private static final Map<UUID, ChantSession> ACTIVE_CHANTS = new HashMap<>();

    //starts chant by getting per UBW Type chant info and places some particles
    public static void startChant(ServerPlayer caster) {

        //Stops constant button pressing from activating second chant
        if (ACTIVE_CHANTS.containsKey(caster.getUUID())) return;

        //change massive capability once chant data more centralised
        caster.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).ifPresent(ubw -> {

            String[] chants = ChantLines.getChant(ubw.getUbwType(), ubw.isMastery());

            int maxLineTime = switch (ubw.getUbwType()) {
                case ARCHER -> 30;
                case SHIROU -> 40;
                case OATH_UNDER_SNOW -> 45;
            };

            int maxPauseTime = switch (ubw.getUbwType()) {
                case ARCHER -> 15 * 20;
                case SHIROU -> 2 * 20;
                case OATH_UNDER_SNOW -> 5 * 20;
            };

            ChantSession chantSession = new ChantSession(
                    chants, maxLineTime, maxPauseTime);
            ACTIVE_CHANTS.put(caster.getUUID(), chantSession);

            ServerLevel serverLevel = caster.serverLevel();
            //Sudden Flash
            serverLevel.sendParticles(ParticleTypes.FLASH, caster.getX(), caster.getY() + 1.0, caster.getZ(), 10, 0.5, 0.5, 0.5, 0.1);
        });
    }

    public static void chantTick(ServerPlayer caster) {
        ChantSession chantSession = ACTIVE_CHANTS.get(caster.getUUID());

        //Check return
        if (chantSession == null) return;

        var ubw = caster.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        //update session
        chantSession.setHoldingKey(ubw.isHoldingChantKey());
        chantSession.updateTick(caster);

        //slow only on off cooldown
        if (ubw.getCooldown() <= 0) {
            //send particle effect
            ChantParticles.spawnChantAura(caster);

            //slows movement on server
            caster.setDeltaMovement(caster.getDeltaMovement().x * 0.01, caster.getDeltaMovement().y, caster.getDeltaMovement().z * 0.01);
            caster.hurtMarked = true;
        }

        if (!chantSession.isChanting()) {

            if(chantSession.isCompleted()) {
                endChant(caster);
            } else {
                terminateChant(caster);

            }
        }
    }

    public static void deployRhoAias(ServerPlayer caster, UBWType ubwType) {

        Level level = caster.level();
        int maxShields = switch (ubwType) {
            case ARCHER -> 7;
            case SHIROU -> 5;
            case OATH_UNDER_SNOW -> 3;
        };

        RhoAiasEntity rhoAias = new RhoAiasEntity(
                level,
                caster,
                maxShields,
                ubwType
        );

        caster.level().addFreshEntity(rhoAias);
        //initial cost
        ManaUsageUtil.consumeMana(ubwType, 75, caster);
    }

    public static ChantSession get(ServerPlayer caster) {
        return ACTIVE_CHANTS.get(caster.getUUID());
    }

    public static void terminateChant(ServerPlayer caster) {
        ACTIVE_CHANTS.remove(caster.getUUID());
    }

    public static void endChant(ServerPlayer caster) {
        ACTIVE_CHANTS.remove(caster.getUUID());
        //summon particles
        ChantParticles.chantFinish(caster);
        ChantParticles.chantExplosion(caster);
        RealityMarbleHandler.activateEnterWithNearbyLiving(caster);
    }
}




