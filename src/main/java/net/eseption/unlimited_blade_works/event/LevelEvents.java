package net.eseption.unlimited_blade_works.event;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID)
public class LevelEvents {

    //stop all explosion block damage
    @SubscribeEvent
    public static void onExplosionDetonate(net.minecraftforge.event.level.ExplosionEvent.Detonate event) {
        ServerLevel level = event.getLevel().getServer().getLevel(ModDimensions.REALITY_MARBLE);
        if(event.getLevel() == level) {
            event.getAffectedBlocks().clear();
        }
    }

    //prevent player greifing
    @SubscribeEvent
    public static void onBlockBreak(net.minecraftforge.event.level.BlockEvent.BreakEvent event) {
        var ubw = event.getPlayer().getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        if (ubw.isInsideRealityMarble()) {
            event.setCanceled(true);
        }
    }
}
