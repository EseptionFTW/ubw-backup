package net.eseption.unlimited_blade_works.worldgen.dimension;

import net.eseption.unlimited_blade_works.Unlimited_blade_works;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;

public class ModDimensions {
    public static final ResourceKey<Level> REALITY_MARBLE = ResourceKey.create(Registries.DIMENSION,
            new ResourceLocation("ubw", "reality_marble"));
    //public static final ResourceKey<LevelStem> REALITY_MARBLE_LEVEL_STEM = ResourceKey.create(Registries.LEVEL_STEM,
    //        new ResourceLocation(Unlimited_blade_works.MODID, "reality_marble"));
    //public static final ResourceKey<DimensionType> REALITY_MARBLE_DIM_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE,
    //        new ResourceLocation(Unlimited_blade_works.MODID, "reality_marble_dim_type"));
}
