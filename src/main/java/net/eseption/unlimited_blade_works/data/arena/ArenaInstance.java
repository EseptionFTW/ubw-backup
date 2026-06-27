package net.eseption.unlimited_blade_works.data.arena;

import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ArenaInstance {

    public int arenaID;
    public UBWType ubwType;
    public UUID caster;
    public Vec3 center;

    public Set<UUID> entitiesInArena = new HashSet<>();

    public ArenaInstance(int arenaID, UUID casterUUID, Vec3 center, UBWType ubwType) {
        this.arenaID = arenaID;
        this.caster = casterUUID;
        this.center = center;
        this.ubwType = ubwType;
    }

    public int getArenaId() {
        return arenaID;
    }

    public UUID getCasterUUID() {
        return caster;
    }

    public Vec3 getCenter() {
        return center;
    }

    public UBWType getUBWType() {
        return ubwType;
    }
}
