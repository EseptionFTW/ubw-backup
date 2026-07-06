package net.eseption.unlimited_blade_works.event;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

//what broke the correct player logout
@Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID)
public class CommonEvents {

    /*
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {

        if(!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (RealityMarbleManager.isInside(player)) {
            RealityMarbleManager.onLeave(player);
        }
    }

     */
}
