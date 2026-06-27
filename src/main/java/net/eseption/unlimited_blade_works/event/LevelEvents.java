package net.eseption.unlimited_blade_works.event;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.data.RealityMarbleManager;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID)
public class LevelEvents {

    //stop all explosions
    @SubscribeEvent
    public static void onExplosionDetonate(net.minecraftforge.event.level.ExplosionEvent.Detonate event) {
        ServerLevel level = event.getLevel().getServer().getLevel(ModDimensions.REALITY_MARBLE);
        if(event.getLevel() == level) {
            event.getAffectedBlocks().clear();
        }
    }

    //prevent explosions
    @SubscribeEvent
    public static void onExplosionStart(net.minecraftforge.event.level.ExplosionEvent.Start event) {
        ServerLevel level = event.getLevel().getServer().getLevel(ModDimensions.REALITY_MARBLE);
        if(event.getLevel() == level) {
            event.setCanceled(true);
        }
    }

    //prevent entity greifing
    @SubscribeEvent
    public static void onBlockBreak(net.minecraftforge.event.level.BlockEvent.BreakEvent event) {
        //if (isInsideRealityMarble(event.getPlayer())) {
        //    event.setCanceled(true);}
    }



    //Stop fire / tnt / creepers
    @SubscribeEvent
    public static void onEntityExplode(net.minecraftforge.event.level.ExplosionEvent.Detonate event) {
    //    event.getAffectedBlocks().clear();
    }

}
