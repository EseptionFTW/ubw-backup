package net.eseption.unlimited_blade_works.data.reality;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RealityMarbleFogGenerator {


    //define fog colors
    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {

        if (!RealityMarbleClientState.isInsideRM()) return;

        switch (RealityMarbleClientState.getUbwType()) {
            case ARCHER -> {
                event.setRed(0.95f);
                event.setBlue(0.35f);
                event.setGreen(0.75f);
            }

            case SHIROU -> {
                event.setRed(0.75f);
                event.setBlue(0.75f);
                event.setGreen(0.75f);
            }

            case OATH_UNDER_SNOW -> {
                event.setRed(0.65f);
                event.setBlue(0.95f);
                event.setGreen(0.75f);
            }
        }
    }


    //fading fog on load
    @SubscribeEvent
    public static void onFogRender(ViewportEvent.RenderFog event) {
        if(!RealityMarbleClientState.isInsideRM()) return;

        float i = RealityMarbleClientState.getFogIntensity();
        //if (i <= 0f) return;

        event.setCanceled(true);
        event.setFarPlaneDistance(95f * i);
        event.setNearPlaneDistance(5f);
    }
}
