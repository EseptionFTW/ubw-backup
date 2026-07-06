package net.eseption.unlimited_blade_works.data.reality;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class RealityMarbleSession {

    public final ResourceKey<Level> originalDim;
    public final Vec3 originalPos;
    public final float originalYaw;
    public final float originalPitch;
    public final Vec3 relativeOffset;
    public final UUID entityUUID;

    public int arenaID;

    public RealityMarbleSession(ResourceKey<Level> dim, Vec3 pos, float yaw, float pitch, Vec3 offset, UUID takenUUID) {
        this.originalDim = dim;
        this.originalPos = pos;
        this.originalYaw = yaw;
        this.originalPitch = pitch;
        this.relativeOffset = offset;
        this.entityUUID = takenUUID;
    }

}