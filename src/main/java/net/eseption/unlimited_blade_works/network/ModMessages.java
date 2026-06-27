package net.eseption.unlimited_blade_works.network;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.network.packets.ActivateRealityMarblePacket;
import net.eseption.unlimited_blade_works.network.packets.ChantStatePacket;
import net.eseption.unlimited_blade_works.network.packets.RealityMarbleClientEffectsSyncPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {
    private static SimpleChannel INSTANCE;

    private static int packetID = 0;
    private static int id() {return packetID++;}

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(Unlimited_blade_works.MODID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        INSTANCE = net;

        net.registerMessage(
                id(),
                ActivateRealityMarblePacket.class,
                ActivateRealityMarblePacket::encode,
                ActivateRealityMarblePacket::decode,
                ActivateRealityMarblePacket::handle
        );

        net.registerMessage(
                id(),
                RealityMarbleClientEffectsSyncPacket.class,
                RealityMarbleClientEffectsSyncPacket::encode,
                RealityMarbleClientEffectsSyncPacket::decode,
                RealityMarbleClientEffectsSyncPacket::handle
        );

        net.registerMessage(
            id(),
            ChantStatePacket.class,
            ChantStatePacket::encode,
            ChantStatePacket::decode,
            ChantStatePacket::handle
        );

    }

    public static <MSG> void sendToServer(MSG message) {INSTANCE.sendToServer(message);}

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
