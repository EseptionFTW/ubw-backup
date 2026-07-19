package net.eseption.unlimited_blade_works.event;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapability;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.chant.ChantManager;
import net.eseption.unlimited_blade_works.util.PlayerSyncUtil;
import net.eseption.unlimited_blade_works.util.RealityMarbleUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID)
public class ServerEvents {

    private static int BASE_UPKEEP = 10;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if(!(event.player instanceof ServerPlayer caster)) return;

        if(event.phase != TickEvent.Phase.END) return;

        var ubw = caster.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        //once per second variable mana drain ubw Active
        if (ubw.isUbwActive()) {
            if(caster.tickCount % 20 == 0) {

                //reduce cooldown
                if (ubw.getCooldown() > 0) {
                    ubw.setCooldown(ubw.getCooldown() - 20);
                }

                float upkeepMultiplier = 1.0f;
                if (ubw.getUbwType() != null) {
                    switch (ubw.getUbwType()) {
                        case ARCHER -> upkeepMultiplier = 1.0f;
                        case SHIROU -> upkeepMultiplier = 1.5f;
                        case OATH_UNDER_SNOW -> upkeepMultiplier = 1.2f;
                    }
                }

                int totalUpkeep = Math.round(BASE_UPKEEP * upkeepMultiplier);
                ubw.setCurrentMana(ubw.getCurrentMana() - totalUpkeep);

                if (ubw.getCurrentMana() <= UBWPlayerCapability.UBW_DESTROY_THRESHOLD) {
                    RealityMarbleUtils.deconstructMarble(caster);
                }

                PlayerSyncUtil.syncMana(caster);
            }

        //Mana Regen
        } else {
            if (caster.tickCount % 4 == 0) {
                if(ubw.getCurrentMana() < ubw.getMaxMana()) {
                    ubw.setCurrentMana(ubw.getCurrentMana() + 1);
                }

                //every second update mana
                if (caster.tickCount % 20 == 0) {
                    //reduce cooldown
                    if (ubw.getCooldown() > 0) {
                        ubw.setCooldown(ubw.getCooldown() - 20);
                    }

                    PlayerSyncUtil.syncMana(caster);
                }
            }
        }

        ChantManager.chantTick(caster);
    }
}
