package net.eseption.unlimited_blade_works.util;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.network.ModMessages;
import net.eseption.unlimited_blade_works.network.packets.sync.SyncTraceClientPacket;
import net.minecraft.server.level.ServerPlayer;

public class PlayerSyncUtil {

    public static void traceSync(ServerPlayer player) {
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        ModMessages.sendToPlayer(
                new SyncTraceClientPacket(ubw),
                player
        );
    }

    public static void ubwSync(ServerPlayer player) {

    }

    public static void syncAll(ServerPlayer player) {
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        ModMessages.sendToPlayer(
                new SyncTraceClientPacket(ubw),
                player
        );

        //ModMessages.sendToPlayer(
        //        new SyncPlayerClientPacket(ubw),
        //        player
        //);
    }
}
