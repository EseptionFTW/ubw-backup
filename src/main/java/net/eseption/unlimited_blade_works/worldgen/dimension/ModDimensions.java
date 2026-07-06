package net.eseption.unlimited_blade_works.worldgen.dimension;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;

//Creates Reality Marble Dimension using data JSONS
public class ModDimensions {
    public static final ResourceKey<Level> REALITY_MARBLE = ResourceKey.create(Registries.DIMENSION,
            new ResourceLocation("ubw", "reality_marble"));
}
