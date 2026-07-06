package net.eseption.unlimited_blade_works.network.packets.trace;

import net.eseption.unlimited_blade_works.trace.TraceManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TraceInventoryProjectPacket {

    public static void encode(TraceInventoryProjectPacket msg, FriendlyByteBuf buf) {}

    public static TraceInventoryProjectPacket decode(FriendlyByteBuf bug) {return new TraceInventoryProjectPacket();}

    public static void handle(TraceInventoryProjectPacket msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();

            if (player != null) {
                TraceManager.projectTraceInventory(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
