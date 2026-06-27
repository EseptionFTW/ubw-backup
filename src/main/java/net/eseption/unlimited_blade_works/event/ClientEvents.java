package net.eseption.unlimited_blade_works.event;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.chant.ChantParticles;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.network.packets.ActivateRealityMarblePacket;
import net.eseption.unlimited_blade_works.network.packets.ChantStatePacket;
import net.eseption.unlimited_blade_works.util.KeyBindingUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;


public class ClientEvents {

    @Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID, value = Dist.CLIENT)
    public static class ClientForgeEvents {

        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.player == null) {
                return;
            }

            //dont activate in inventory
            if (minecraft.screen != null) {
                return;
            }

            if (KeyBindingUtils.ACTIVATE_TRACE_ON.consumeClick()) {
                ChantParticles.chantAura(minecraft.player);
            }

            if (KeyBindingUtils.OPEN_TRACE_LIST.consumeClick()) {
                ChantParticles.chantStart(minecraft.player);
            }

            if (KeyBindingUtils.CONSTRUCT_WEAPON.consumeClick()) {

            }

            if (KeyBindingUtils.CONSTRUCT_PROJECTIONS.consumeClick()) {
            }
        }


        //stop packet activation on release
        private static boolean wasHolding = false;

        //used to determine ley holding state via button presses and releases
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            Minecraft minecraft = Minecraft.getInstance();
            Player player = Minecraft.getInstance().player;

            if (player == null) {
                return;
            }

            //dont activate in inventory
            if (minecraft.screen != null) {
                return;
            }

            boolean holdingNow = KeyBindingUtils.START_STOP_UBW.isDown();

            if (holdingNow != wasHolding) {
                if(holdingNow) {
                    ModMessages.sendToServer(new ChantStatePacket(true));
                    ModMessages.sendToServer(new ActivateRealityMarblePacket());
                } else {
                    ModMessages.sendToServer(new ChantStatePacket(false));
                }
                wasHolding = holdingNow;
            }

            //will change
            if (holdingNow) {
                ChantParticles.chantAura(player);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID, value = Dist.CLIENT)
    public class ClientParticleRenders {

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {

        }

    }

    @Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModBusEvents {

        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(KeyBindingUtils.START_STOP_UBW);
            event.register(KeyBindingUtils.ACTIVATE_TRACE_ON);
            event.register(KeyBindingUtils.OPEN_TRACE_LIST);
            event.register(KeyBindingUtils.CONSTRUCT_WEAPON);
            event.register(KeyBindingUtils.CONSTRUCT_PROJECTIONS);
        }
    }
}
