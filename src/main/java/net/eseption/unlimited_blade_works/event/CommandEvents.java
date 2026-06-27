package net.eseption.unlimited_blade_works.event;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.command.TeleportRealityMarbleCommand;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Unlimited_blade_works.MODID)
public class CommandEvents {

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {

        TeleportRealityMarbleCommand.register(event.getDispatcher());
    }
}
