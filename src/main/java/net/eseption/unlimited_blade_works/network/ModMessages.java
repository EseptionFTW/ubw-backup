package net.eseption.unlimited_blade_works.network;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.eseption.unlimited_blade_works.network.packets.reality.ActivateRealityMarblePacket;
import net.eseption.unlimited_blade_works.network.packets.reality.ChantStatePacket;
import net.eseption.unlimited_blade_works.network.packets.reality.RealityMarbleClientEffectsSyncPacket;
import net.eseption.unlimited_blade_works.network.packets.sync.SyncAllClientPacket;
import net.eseption.unlimited_blade_works.network.packets.sync.SyncManaClientPacket;
import net.eseption.unlimited_blade_works.network.packets.sync.SyncTraceClientPacket;
import net.eseption.unlimited_blade_works.network.packets.trace.FireProjectionPacket;
import net.eseption.unlimited_blade_works.network.packets.trace.TraceInventoryProjectPacket;
import net.eseption.unlimited_blade_works.network.packets.trace.TraceOnPacket;
import net.eseption.unlimited_blade_works.network.packets.trace.TraceWorldProjectPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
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

        //Reality Marble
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

        //Chanting
        net.registerMessage(
            id(),
            ChantStatePacket.class,
            ChantStatePacket::encode,
            ChantStatePacket::decode,
            ChantStatePacket::handle
        );

        //Trace
        net.registerMessage(
                id(),
                TraceOnPacket.class,
                TraceOnPacket::encode,
                TraceOnPacket::decode,
                TraceOnPacket::handle
        );

        net.registerMessage(
                id(),
                TraceInventoryProjectPacket.class,
                TraceInventoryProjectPacket::encode,
                TraceInventoryProjectPacket::decode,
                TraceInventoryProjectPacket::handle
        );

        net.registerMessage(
                id(),
                TraceWorldProjectPacket.class,
                TraceWorldProjectPacket::encode,
                TraceWorldProjectPacket::decode,
                TraceWorldProjectPacket::handle
        );

        net.registerMessage(
                id(),
                FireProjectionPacket.class,
                FireProjectionPacket::encode,
                FireProjectionPacket::decode,
                FireProjectionPacket::handle
        );

        //Sync
        net.messageBuilder(SyncAllClientPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncAllClientPacket::new)
                .encoder(SyncAllClientPacket::toBytes)
                .consumerMainThread(SyncAllClientPacket::handle)
                .add();

       net.messageBuilder(SyncTraceClientPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
               .decoder(SyncTraceClientPacket::new)
               .encoder(SyncTraceClientPacket::toBytes)
               .consumerMainThread(SyncTraceClientPacket::handle)
               .add();

       net.messageBuilder(SyncManaClientPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
               .decoder(SyncManaClientPacket::new)
               .encoder(SyncManaClientPacket::toBytes)
               .consumerMainThread(SyncManaClientPacket::handle)
               .add();

    }

    public static <MSG> void sendToServer(MSG message) {INSTANCE.sendToServer(message);}

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
