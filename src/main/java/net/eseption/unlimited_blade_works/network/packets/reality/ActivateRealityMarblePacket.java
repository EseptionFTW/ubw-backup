package net.eseption.unlimited_blade_works.network.packets.reality;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleHandler;
import net.eseption.unlimited_blade_works.data.reality.RealityMarbleManager;
import net.eseption.unlimited_blade_works.data.chant.ChantManager;
import net.eseption.unlimited_blade_works.data.chant.ChantSession;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ActivateRealityMarblePacket {

    public ActivateRealityMarblePacket() {}

    public static void encode(ActivateRealityMarblePacket msg, FriendlyByteBuf buf) {}

    public static ActivateRealityMarblePacket decode(FriendlyByteBuf buf) {
        return new ActivateRealityMarblePacket();}

    public static void handle(ActivateRealityMarblePacket msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null) {

                ChantSession session = ChantManager.get(player);

                //IS on Cooldown
                var cdr = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);

                if(cdr.getCooldown() > 0) {
                    return;
                }

                //is inside and is owner
                if (RealityMarbleManager.isOwner(player)) {
                    RealityMarbleHandler.exit(player);
                }

                //is inside and not owner
                if(!RealityMarbleManager.isOwner(player) && RealityMarbleManager.isInside(player)) {
                    player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW)
                            .ifPresent(ubw -> ubw.setHasClashBuff(true));
                }

                //is outside and is chanting
                if(session != null && session.isChanting()) {
                    System.out.println("Chanting");
                    return;
                }

                //is outside and not chanting
                if(session == null) {
                    System.out.println("Started");
                    ChantManager.startChant(player);
                }

            }});
        context.get().setPacketHandled(true);
    }
}
