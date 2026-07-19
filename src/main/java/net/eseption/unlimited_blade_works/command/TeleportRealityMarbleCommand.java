package net.eseption.unlimited_blade_works.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.arena.UBWType;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.util.PlayerSyncUtil;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Objects;

public class TeleportRealityMarbleCommand {

    private static final List<String> UBWTYPES = List.of(
            "archer",
            "shirou",
            "oath"
    );

    private static final List<String> BOOL = List.of(
            "true",
            "false"
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        
        //ubwType
        //changes UBW type and unlocks
        //also choose mastery or not
        dispatcher.register(
                Commands.literal("ubwType")
                        .then(Commands.argument("type", StringArgumentType.word()
                            )
                            .suggests((context, builder) -> {
                                UBWTYPES.forEach(builder::suggest);
                                return builder.buildFuture();
                            })
                            .then(Commands.argument("mastery", StringArgumentType.word()
                                )
                                .suggests((context, builder) -> {
                                    BOOL.forEach(builder::suggest);
                                    return builder.buildFuture();
                                })
                                    .executes(context -> {
                                        ServerPlayer player = context.getSource().getPlayerOrException();

                                        String ubwtype = StringArgumentType.getString(context, "type");
                                        String mastery = StringArgumentType.getString(context, "mastery");

                                        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
                                        if (ubw == null) {
                                            context.getSource().sendFailure(Component.literal("Failed to grab source"));
                                            return 0;
                                        }

                                        switch (ubwtype) {
                                            case "archer" -> ubw.setUbwType(UBWType.ARCHER);
                                            case "shirou" -> ubw.setUbwType(UBWType.SHIROU);
                                            case "oath" -> ubw.setUbwType(UBWType.OATH_UNDER_SNOW);
                                        }

                                        if (Objects.equals(mastery, "true")) {
                                            ubw.setMastery(true);
                                        } else if (Objects.equals(mastery, "false")) {
                                            ubw.setMastery(false);
                                        }

                                        PlayerSyncUtil.syncAll(player);

                                        context.getSource().sendSuccess(() -> Component.literal("UBW Type set to " + ubw.getUbwType() + " and Mastery set to " + ubw.isMastery()), false);

                                        return 1;
                                    })))
                        .requires(source -> source.hasPermission(2))
        );


        //next command goes here
    }

}
