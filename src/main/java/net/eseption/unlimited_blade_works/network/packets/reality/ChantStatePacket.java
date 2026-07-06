package net.eseption.unlimited_blade_works.network.packets.reality;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ChantStatePacket {

    private final boolean holding;

    public ChantStatePacket(boolean holding) {
        this.holding = holding;
    }

    public boolean isHolding() {
        return this.holding;
    }

    public static void encode(ChantStatePacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.isHolding());
    }

    public static ChantStatePacket decode(FriendlyByteBuf buf) {
        return new ChantStatePacket(buf.readBoolean());
    }

    public static void handle(ChantStatePacket msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();

            if (player == null) return;

            boolean isHoldingKey = msg.isHolding();

            player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW)
                    .ifPresent(ubw -> {
                        ubw.setHoldingChantKey(isHoldingKey);
                    });
        });
        context.get().setPacketHandled(true);
    }
}
