package net.eseption.unlimited_blade_works.network.packets.trace;

import net.eseption.unlimited_blade_works.trace.TraceManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TraceOnPacket {

    public static void encode(TraceOnPacket msg, FriendlyByteBuf buf) {}

    public static TraceOnPacket decode(FriendlyByteBuf buf) {return new TraceOnPacket();}

    public static void handle(TraceOnPacket msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();

            if (player != null) {
                TraceManager.traceOn(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
