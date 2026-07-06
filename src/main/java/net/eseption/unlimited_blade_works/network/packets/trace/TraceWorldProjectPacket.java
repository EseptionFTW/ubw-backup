package net.eseption.unlimited_blade_works.network.packets.trace;

import net.eseption.unlimited_blade_works.trace.TraceManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TraceWorldProjectPacket {

    public static void encode(TraceWorldProjectPacket msg, FriendlyByteBuf buf) {}

    public static TraceWorldProjectPacket decode(FriendlyByteBuf buf) {return new TraceWorldProjectPacket();}

    public static void handle(TraceWorldProjectPacket msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();

            if (player != null) {
                TraceManager.projectTraceWorld(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
