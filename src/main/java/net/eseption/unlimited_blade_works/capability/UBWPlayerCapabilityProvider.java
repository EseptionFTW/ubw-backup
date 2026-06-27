package net.eseption.unlimited_blade_works.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UBWPlayerCapabilityProvider  implements ICapabilitySerializable<CompoundTag> {

    public static final Capability<UBWPlayerCapability> PLAYER_UBW =
            CapabilityManager.get(new CapabilityToken<>() {});

    private final UBWPlayerCapability ubwPlayerCapability = new UBWPlayerCapability();

    private final LazyOptional<UBWPlayerCapability> optional =
            LazyOptional.of(() -> ubwPlayerCapability);


    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == PLAYER_UBW) {
            return optional.cast();
        }

        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return ubwPlayerCapability.saveUBWNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        ubwPlayerCapability.loadUBWNBT(nbt);
    }
}
