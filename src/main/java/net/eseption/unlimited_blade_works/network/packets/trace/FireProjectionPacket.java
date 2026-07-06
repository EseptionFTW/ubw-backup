package net.eseption.unlimited_blade_works.network.packets.trace;

import net.eseption.unlimited_blade_works.trace.TraceManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class FireProjectionPacket {

    public static void encode(FireProjectionPacket msg, FriendlyByteBuf buf) {}

    public static FireProjectionPacket decode(FriendlyByteBuf buf) {return new FireProjectionPacket();}

    public static void handle(FireProjectionPacket msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();

            if (player != null) {
                TraceManager.fireNearbyProjections(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
