package net.eseption.unlimited_blade_works.worldgen.teleport;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapability;
import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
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
    }

    @Override
    public Entity placeEntity(Entity entity, ServerLevel currentWorld, ServerLevel destWorld, float yaw, Function<Boolean, Entity> repositionEntity) {
        return ITeleporter.super.placeEntity(entity, currentWorld, destWorld, yaw, repositionEntity);
    }


    @Override
    public boolean playTeleportSound(ServerPlayer player, ServerLevel sourceWorld, ServerLevel destWorld) {
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return false;

        SoundEvent sound = getSoundEvent(ubw);

        destWorld.playSound(player, player.blockPosition(), sound, SoundSource.AMBIENT);
        return false;
    }

    //collects sound event using player UBW type
    private static @Nullable SoundEvent getSoundEvent(UBWPlayerCapability ubw) {
        SoundEvent sound = null;

        switch (ubw.getUbwType()) {
            case ARCHER -> {
                sound = SoundEvent.createFixedRangeEvent(new ResourceLocation("minecraft", "ambient.warped_forest.loop"), 5.0f);
            }
            case SHIROU -> {
                sound = SoundEvent.createFixedRangeEvent(new ResourceLocation("minecraft", "ambient.crimson_forest.loop"), 5.0f);
            }
            case OATH_UNDER_SNOW -> {
                sound = SoundEvent.createFixedRangeEvent(new ResourceLocation("minecraft", "ambient.soul_sand_valley.loop"), 5.0f);
            }
        }
        return sound;
    }
}
