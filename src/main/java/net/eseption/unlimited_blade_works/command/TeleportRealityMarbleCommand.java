package net.eseption.unlimited_blade_works.command;

import com.mojang.brigadier.CommandDispatcher;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public class TeleportRealityMarbleCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {

        //teleport to 0 100 0 in UBW reality marble

        dispatcher.register(
                Commands.literal("ubw")
                        .executes( context -> {
                            MinecraftServer server = context.getSource().getServer();
                            ServerLevel realityMarble = server.getLevel(ModDimensions.REALITY_MARBLE);

                            if (realityMarble == null) {
                                context.getSource().sendFailure(Component.literal("Reality Marble Dimension Not Found"));
                                return 0;
                            }

                            context.getSource().getPlayerOrException()
                                    .changeDimension(realityMarble);
                            return 1;
                        })
        );

    }
}
