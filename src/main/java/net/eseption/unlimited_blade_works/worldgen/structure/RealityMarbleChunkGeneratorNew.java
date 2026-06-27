package net.eseption.unlimited_blade_works.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class RealityMarbleChunkGeneratorNew extends ChunkGenerator {

    private static final int MIN_Y = 95;
    private static final int BEDROCK_Y = 95;
    private static final int SUPPORT_TOP = 99;
    private static final int SURFACE_Y = 100;

    public RealityMarbleChunkGeneratorNew(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return null;
    }

    @Override
    public void applyCarvers(WorldGenRegion p_223043_, long p_223044_, RandomState p_223045_, BiomeManager p_223046_, StructureManager p_223047_, ChunkAccess p_223048_, GenerationStep.Carving p_223049_) {
        return;
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk) {
        ChunkPos pos = chunk.getPos();

        int startX = pos.getMinBlockX();
        int startZ = pos.getMinBlockZ();

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                int worldX = startX + x;
                int worldZ = startZ + z;

                //Bedrock layer
                mutable.set(worldX, BEDROCK_Y, worldZ);
                chunk.setBlockState(mutable, Blocks.BEDROCK.defaultBlockState(), false);

                //Support Red Sandstone Layer
                for (int y = BEDROCK_Y + 1; y <= SUPPORT_TOP; y++) {
                    mutable.set(worldX, y, worldZ);
                    chunk.setBlockState(mutable, Blocks.RED_SANDSTONE.defaultBlockState(), false);
                }

                //Surface Red Sand Layer
                mutable.set(worldX, SURFACE_Y, worldZ);
                chunk.setBlockState(mutable, Blocks.RED_SAND.defaultBlockState(), false);

                //Noise

                if (Math.random() < 0.05f) {
                    mutable.set(worldX, SURFACE_Y, worldZ);
                    chunk.setBlockState(mutable, Blocks.RED_SANDSTONE_SLAB.defaultBlockState(), false);
                }
            }
        }
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion p_62167_) {
        return;
    }

    @Override
    public int getGenDepth() {
        return 0;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor p_223209_, Blender p_223210_, RandomState p_223211_, StructureManager p_223212_, ChunkAccess p_223213_) {
        return null;
    }

    @Override
    public int getSeaLevel() {
        return 100;
    }

    @Override
    public int getMinY() {
        return 95;
    }

    @Override
    public int getBaseHeight(int p_223032_, int p_223033_, Heightmap.Types p_223034_, LevelHeightAccessor p_223035_, RandomState p_223036_) {
        return 136;
    }

    @Override
    public NoiseColumn getBaseColumn(int p_223028_, int p_223029_, LevelHeightAccessor p_223030_, RandomState p_223031_) {
        return null;
    }

    @Override
    public void addDebugScreenInfo(List<String> p_223175_, RandomState p_223176_, BlockPos p_223177_) {

    }
}
