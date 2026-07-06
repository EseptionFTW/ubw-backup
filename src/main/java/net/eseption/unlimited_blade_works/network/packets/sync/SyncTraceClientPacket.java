package net.eseption.unlimited_blade_works.network.packets.sync;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapability;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncTraceClientPacket {

    private final CompoundTag tag;

    public SyncTraceClientPacket(UBWPlayerCapability ubw) {
        this.tag = ubw.saveTraceNBT();
    }

    public SyncTraceClientPacket(FriendlyByteBuf buf) {
        tag = buf.readNbt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeNbt(tag);
    }

    public boolean handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;

            var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
            if (ubw == null) return;

            ubw.loadTraceNBT(tag);
        });
        context.get().setPacketHandled(true);
        return true;
    }
}
