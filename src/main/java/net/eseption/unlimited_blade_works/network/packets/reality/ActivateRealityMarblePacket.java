package net.eseption.unlimited_blade_works.network.packets.reality;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapability;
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

                //Has enough mana
                var cdr = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);

                //Has 1000 mana or temp cooldown is on
                if(cdr.getCooldown() > 0) {
                    return;
                } else {

                    //is inside and is owner
                    if (RealityMarbleManager.isOwner(player)) {
                        RealityMarbleHandler.exit(player);
                        cdr.setCooldown(16 * 20);
                    }

                    //is inside and not owner
                    if (!RealityMarbleManager.isOwner(player) && RealityMarbleManager.isInside(player)) {
                        cdr.setHasClashBuff(true);
                        //Other Logic
                    }

                    //is outside and is chanting
                    if (session != null && session.isChanting()) {
                        return;
                    }

                    //is outside and not chanting, has enough mana
                    if (session == null && cdr.getCurrentMana() > UBWPlayerCapability.UBW_DESTROY_THRESHOLD * 12) {
                        ChantManager.startChant(player);
                    }
                }

            }});
        context.get().setPacketHandled(true);
    }
}
