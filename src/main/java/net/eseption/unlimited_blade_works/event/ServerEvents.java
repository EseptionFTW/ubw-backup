package net.eseption.unlimited_blade_works.event;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleHandler;
import net.eseption.unlimited_blade_works.data.chant.ChantManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID)
public class ServerEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if(!(event.player instanceof ServerPlayer caster)) return;

        if(event.phase != TickEvent.Phase.END) return;

        var ubw = caster.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        if (ubw.isUbwActive()) {
            ubw.setDuration(ubw.getDuration() - 1);
        }

        if(ubw.getCooldown() > 0) {
            ubw.setCooldown(ubw.getCooldown() - 1);
        }

        if(ubw.isUbwActive() && ubw.getDuration() <= 0 && ubw.isInsideRealityMarble()) {
            //cooldown and duration set in deconstruction after exit
            RealityMarbleHandler.exit(caster);
        }

        ChantManager.chantTick(caster);
    }
}
