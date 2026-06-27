package net.eseption.unlimited_blade_works.worldgen.teleport;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class RealityMarbleTeleporter implements ITeleporter {
    public static Vec3 setPos;
    public RealityMarbleTeleporter(Vec3 pos) {
        setPos = pos;
    }

    @Override
    public @Nullable PortalInfo getPortalInfo(Entity entity, ServerLevel destWorld, Function<ServerLevel, PortalInfo> defaultPortalInfo) {

        return new PortalInfo(setPos, Vec3.ZERO, entity.getYRot(), entity.getXRot());

        //return ITeleporter.super.getPortalInfo(entity, destWorld, defaultPortalInfo);
    }

    @Override
    public Entity placeEntity(Entity entity, ServerLevel currentWorld, ServerLevel destWorld, float yaw, Function<Boolean, Entity> repositionEntity) {




        return ITeleporter.super.placeEntity(entity, currentWorld, destWorld, yaw, repositionEntity);
    }

    @Override
    public boolean playTeleportSound(ServerPlayer player, ServerLevel sourceWorld, ServerLevel destWorld) {
        //will play sound
        return false;
        //return ITeleporter.super.playTeleportSound(player, sourceWorld, destWorld);
    }
}
