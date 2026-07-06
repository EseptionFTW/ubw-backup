package net.eseption.unlimited_blade_works.network.packets.reality;

import net.eseption.unlimited_blade_works.data.reality.RealityMarbleClientState;
import net.eseption.unlimited_blade_works.data.arena.UBWType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RealityMarbleClientEffectsSyncPacket {

    private final boolean isInside;
    private final UBWType ubwType;

    public RealityMarbleClientEffectsSyncPacket(boolean inside, UBWType type) {
        this.isInside = inside;
        this.ubwType = type;
    }

    public static void encode(RealityMarbleClientEffectsSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.isInside);
        buf.writeEnum(msg.ubwType == null ? UBWType.ARCHER : msg.ubwType);
    }

    public static RealityMarbleClientEffectsSyncPacket decode(FriendlyByteBuf buf) {
        boolean inside = buf.readBoolean();
        UBWType type = buf.readEnum(UBWType.class);
        return new RealityMarbleClientEffectsSyncPacket(inside, type);
    }

    public static void handle(RealityMarbleClientEffectsSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            RealityMarbleClientState.setState(msg.isInside, msg.ubwType);
        });
        ctx.get().setPacketHandled(true);
    }
}
