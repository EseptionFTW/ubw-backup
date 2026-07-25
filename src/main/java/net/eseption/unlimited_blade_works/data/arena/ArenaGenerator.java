package net.eseption.unlimited_blade_works.data.arena;

import net.eseption.unlimited_blade_works.capability.UBWPlayerCapabilityProvider;
import net.eseption.unlimited_blade_works.entity.sword.RMSwordEntity;
import net.eseption.unlimited_blade_works.util.ManaUsageUtil;
import net.eseption.unlimited_blade_works.worldgen.dimension.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

//gear zone deletion, sword placement
public class ArenaGenerator {

    // Y 135 - SKY DECOR
    // Y 125 - CLOUD LAYER
    // Y 104 - 101 HILL
    // Y 100 - SURFACE (RED_SAND)
    // Y 99 - SUPPORT (RED_SANDSTONE)
    // Y 98/97 - BEDROCK

    private static final int ARENA_RADIUS = 75;
    private static final int CLEAR_TOP_Y = 104;
    private static final int CLEAR_BOTTOM_Y = 101;
    private static final int MAX_GROUND_SWORDS = 250;

    private static final int GEAR_SIZE_X = 32;
    private static final int GEAR_SIZE_Y = 32;
    private static final int GEAR_SIZE_Z = 3;

    public static void generate(ServerLevel level, ArenaInstance arenaInstance) {

       clearArena(level, arenaInstance);
       placeNewSwords(level, arenaInstance, MAX_GROUND_SWORDS);
       clearGearZones(level, arenaInstance);

        switch (arenaInstance.getUBWType()) {
            case ARCHER -> generateArcherArena(level, arenaInstance);
            case SHIROU -> generateShirouArena(level, arenaInstance);
            case OATH_UNDER_SNOW -> generateOathSnowArena(level, arenaInstance);
        }

    }

    //Surface = 120x6x120
    //around 130k block updates so it's all good
    private static void clearArena(ServerLevel level, ArenaInstance arenaInstance) {

        BlockPos center = new BlockPos(
                (int) arenaInstance.getCenter().x,
                (int) arenaInstance.getCenter().y,
                (int) arenaInstance.getCenter().z
        );

        int minX = center.getX() - ARENA_RADIUS;
        int maxX = center.getX() + ARENA_RADIUS;
        int minZ = center.getZ() - ARENA_RADIUS;
        int maxZ = center.getZ() + ARENA_RADIUS;

        int minY = CLEAR_BOTTOM_Y;
        int maxY = CLEAR_TOP_Y;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {

                    pos.set(x, y, z);
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

    }

    private static void pasteHill(ServerLevel level, ArenaInstance arenaInstance) {

        Vec3 center = arenaInstance.getCenter();

        var structureManager = level.getStructureManager();

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setIgnoreEntities(true)
                .setKnownShape(true);

        record HillPiece(String structure, int x, int z) {}

        HillPiece[] hills = {
                new HillPiece("hill_nne",  69, -75),
                new HillPiece("hill_ne",   21, -75),
                new HillPiece("hill_n",   -27, -75),
                new HillPiece("hill_nw",  -75, -75),

                new HillPiece("hill_ee",   69, -27),
                new HillPiece("hill_e",    21, -27),
                new HillPiece("hill_c",   -27, -27),
                new HillPiece("hill_w",   -75, -27),

                new HillPiece("hill_sse",  69,  21),
                new HillPiece("hill_se",   21,  21),
                new HillPiece("hill_s",   -27,  21),
                new HillPiece("hill_sw",  -75,  21),

                new HillPiece("hill_dde",  69,  69),
                new HillPiece("hill_de",   21,  69),
                new HillPiece("hill_d",   -27,  69),
                new HillPiece("hill_dw",  -75,  69)
        };

        for (HillPiece hill : hills) {

            BlockPos origin = new BlockPos(
                    (int) center.x + hill.x,
                    100,
                    (int) center.z + hill.z
            );

            Optional<StructureTemplate> holder = structureManager.get(
                    new ResourceLocation("ubw", hill.structure)
            );

            if (holder.isEmpty()) continue;

            holder.get().placeInWorld(
                    level,
                    origin,
                    origin,
                    settings,
                    level.random,
                    2
            );
        }
    }

    private static void generateArcherArena(ServerLevel level, ArenaInstance arenaInstance) {
        //clearArena(level, arenaInstance);

        generateFloor(level, arenaInstance);

        pasteHill(level, arenaInstance);

        placeArcherDecorations(level, arenaInstance);
    }

    private static void placeArcherDecorations(ServerLevel level, ArenaInstance arenaInstance) {
        placeGearZones(level, arenaInstance);
    }

    private static void generateShirouArena(ServerLevel level, ArenaInstance arenaInstance) {
        //clearArena(level, arenaInstance);

        generateFloor(level, arenaInstance);

        pasteHill(level, arenaInstance);

        //placeShirouDecorations(level, arenaInstance);
    }

    private static void placeShirouDecorations(ServerLevel level, ArenaInstance arenaInstance) {

    }

    private static void generateOathSnowArena(ServerLevel level, ArenaInstance arenaInstance) {
        //clearArena(level, arenaInstance);

        generateFloor(level, arenaInstance);

        pasteHill(level, arenaInstance);

        placeSnowDecorations(level, arenaInstance);
    }

    private static void placeSnowDecorations(ServerLevel level, ArenaInstance arena) {

        RandomSource random = RandomSource.create(arena.getArenaId());

        int radius = 75;

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {

                //starting and highest possible block
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(
                        arena.center.x + x,
                        110,
                        arena.center.z + z
                );

                // Find the highest solid block
                while (pos.getY() > 95 && level.isEmptyBlock(pos)) {
                    pos.move(0, -1, 0);
                }

                if (!level.getBlockState(pos).is(Blocks.RED_SAND) && !level.getBlockState(pos).is(Blocks.RED_SANDSTONE) ) {
                    continue;
                }

                BlockPos snowPos = pos.above();

                if (!level.isEmptyBlock(snowPos)) {
                    continue;
                }

                // Distance from centre (0.0 -> 1.0)
                double distance = Math.sqrt(x * x + z * z) / radius;
                distance = Math.min(distance, 1.0);

                int minLayers;
                int maxLayers;

                if (distance < 0.20) {
                    minLayers = 1;
                    maxLayers = 2;
                } else if (distance < 0.75) {
                    minLayers = 2;
                    maxLayers = 3;
                } else {
                    minLayers = 4;
                    maxLayers = 6;
                }

                int layers = random.nextInt(maxLayers - minLayers + 1) + minLayers;

                level.setBlock(
                        snowPos,
                        Blocks.SNOW.defaultBlockState()
                                .setValue(SnowLayerBlock.LAYERS, layers),
                        3
                );
            }
        }
    }

    private static void generateFloor(ServerLevel level, ArenaInstance arenaInstance) {

        Vec3 center = arenaInstance.getCenter();

        int radius = 75;

        int minX = (int) center.x - radius;
        int maxX = (int) center.x + radius;

        int minZ = (int) center.z - radius;
        int maxZ = (int) center.z + radius;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {

                // Bedrock Y=97
                pos.set(x, 97, z);
                level.setBlock(pos, Blocks.BEDROCK.defaultBlockState(), 2);

                // Bedrock Y=98
                pos.set(x, 98, z);
                level.setBlock(pos, Blocks.BEDROCK.defaultBlockState(), 2);

                // Red Sandstone Y=99
                pos.set(x, 99, z);
                level.setBlock(pos, Blocks.RED_SANDSTONE.defaultBlockState(), 2);

                // Red Sand Y=100
                pos.set(x, 100, z);
                level.setBlock(pos, Blocks.RED_SAND.defaultBlockState(), 2);
            }
        }
    }

    private static void placeGearZones(ServerLevel level, ArenaInstance arenaInstance) {

        StructureTemplate template = level.getStructureManager()
                .get(new ResourceLocation("ubw", "large_gear_32"))
                .orElse(null);

        if (template == null) return;

        Vec3 center = arenaInstance.getCenter();

        placeGear(level, template, center,  47, 108,  54, Rotation.NONE);
        placeGear(level, template, center,   8, 131,  66, Rotation.COUNTERCLOCKWISE_90);

        placeGear(level, template, center, -32, 117,  61, Rotation.COUNTERCLOCKWISE_90);
        placeGear(level, template, center, -63, 104,  68, Rotation.COUNTERCLOCKWISE_90);

        placeGear(level, template, center, -61, 111,  53, Rotation.CLOCKWISE_180);
        placeGear(level, template, center, -70, 117,  31, Rotation.CLOCKWISE_180);
        placeGear(level, template, center, -80, 106, -10, Rotation.COUNTERCLOCKWISE_90);
        placeGear(level, template, center, -63, 118, -23, Rotation.CLOCKWISE_180);
        placeGear(level, template, center, -72, 106, -58, Rotation.COUNTERCLOCKWISE_90);

        placeGear(level, template, center, -40, 109, -68, Rotation.COUNTERCLOCKWISE_90);
        placeGear(level, template, center, -30, 123, -62, Rotation.COUNTERCLOCKWISE_90);
        placeGear(level, template, center,   6, 109, -50, Rotation.CLOCKWISE_180);
        placeGear(level, template, center,   9, 106, -63, Rotation.COUNTERCLOCKWISE_90);
        placeGear(level, template, center,  44, 114, -68, Rotation.COUNTERCLOCKWISE_90);

        placeGear(level, template, center,  69, 105, -18, Rotation.CLOCKWISE_180);
        placeGear(level, template, center,  49, 113, -14, Rotation.COUNTERCLOCKWISE_90);
        placeGear(level, template, center,  53, 112,  20, Rotation.CLOCKWISE_180);
        placeGear(level, template, center,  62, 109,  15, Rotation.COUNTERCLOCKWISE_90);
        placeGear(level, template, center,  65, 125,  51, Rotation.CLOCKWISE_180);
    }

    private static void placeGear(ServerLevel level, StructureTemplate template, Vec3 center, int x, int y, int z, Rotation rotation) {

        BlockPos pos = new BlockPos(
                (int) center.x + x,
                y,
                (int) center.z + z
        );

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(Mirror.NONE)
                .setIgnoreEntities(true);

        template.placeInWorld(
                level,
                pos,
                pos,
                settings,
                level.random,
                2
        );
    }

    private static void clearGearZones(ServerLevel level, ArenaInstance arenaInstance) {

        Vec3 center = arenaInstance.getCenter();

        clearGear(level, center,  47, 108,  54, Rotation.NONE);
        clearGear(level, center,   8, 131,  66, Rotation.COUNTERCLOCKWISE_90);

        clearGear(level, center, -32, 117,  61, Rotation.COUNTERCLOCKWISE_90);
        clearGear(level, center, -63, 104,  68, Rotation.COUNTERCLOCKWISE_90);

        clearGear(level, center, -61, 111,  53, Rotation.CLOCKWISE_180);
        clearGear(level, center, -70, 117,  31, Rotation.CLOCKWISE_180);
        clearGear(level, center, -80, 106, -10, Rotation.COUNTERCLOCKWISE_90);
        clearGear(level, center, -63, 118, -23, Rotation.CLOCKWISE_180);
        clearGear(level, center, -72, 106, -58, Rotation.COUNTERCLOCKWISE_90);

        clearGear(level, center, -40, 109, -68, Rotation.COUNTERCLOCKWISE_90);
        clearGear(level, center, -30, 123, -62, Rotation.COUNTERCLOCKWISE_90);
        clearGear(level, center,   6, 109, -50, Rotation.CLOCKWISE_180);
        clearGear(level, center,   9, 106, -63, Rotation.COUNTERCLOCKWISE_90);
        clearGear(level, center,  44, 114, -68, Rotation.COUNTERCLOCKWISE_90);

        clearGear(level, center,  69, 105, -18, Rotation.CLOCKWISE_180);
        clearGear(level, center,  49, 113, -14, Rotation.COUNTERCLOCKWISE_90);
        clearGear(level, center,  53, 112,  20, Rotation.CLOCKWISE_180);
        clearGear(level, center,  62, 109,  15, Rotation.COUNTERCLOCKWISE_90);
        clearGear(level, center,  65, 125,  51, Rotation.CLOCKWISE_180);
    }

    private static void clearGear(ServerLevel level, Vec3 center, int x, int y, int z, Rotation rotation) {
        // Calculate the absolute world anchor point
        int startX = (int) center.x + x;
        int startY = y;
        int startZ = (int) center.z + z;

        int minX = startX, maxX = startX;
        int minY = startY, maxY = startY + 31; // All your structures consistently go up exactly 31 blocks
        int minZ = startZ, maxZ = startZ;

        // Map the boundaries exactly based on your NBT's true rotation behaviour
        switch (rotation) {
            case NONE -> { // 0 degrees (South)
                maxX = startX + 2;
                maxZ = startZ + 31;
            }
            case CLOCKWISE_180 -> { // 180 degrees (North)
                minX = startX - 2;
                minZ = startZ - 31;
            }
            case COUNTERCLOCKWISE_90 -> { // 270 degrees (East)
                maxX = startX + 31;
                minZ = startZ - 2;
            }
            case CLOCKWISE_90 -> { // 90 degrees (West) - Included just in case
                minX = startX - 31;
                maxZ = startZ + 2;
            }
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // Iterate through the exact volume
        for (int px = minX; px <= maxX; px++) {
            for (int py = minY; py <= maxY; py++) {
                for (int pz = minZ; pz <= maxZ; pz++) {
                    pos.set(px, py, pz);
                    // Flag 2 | 16 prevents massive lighting/physics calculation spikes
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
                }
            }
        }
    }

    private static void placeNewSwords(ServerLevel level, ArenaInstance arenaInstance, int swordNumber) {

        //get player capability
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(arenaInstance.getCasterUUID());
        if (player == null) return;
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        //check no swords available
        if (ubw.getTracedWeapons().isEmpty()) {return;}

        RandomSource random = level.getRandom();

        for (int i=0 ; i < swordNumber; i++) {
            //gets random sword no weighting
            ItemStack sword = ubw.getTracedWeapons().get(random.nextInt(ubw.getTracedWeapons().size()));

            //Get Random XYZ in circular formation
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = Math.sqrt(random.nextDouble()) * 65;

            double x = arenaInstance.getCenter().x + Math.cos(angle) * radius;
            double z = arenaInstance.getCenter().z + Math.sin(angle) * radius;

            //BlockPos floorPos = findTrueArenaFloor(level, x, z);
            BlockPos floorPos = level.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos((int) x, 0,(int) z)
            );
            Vec3 spawnPos = new Vec3(x,floorPos.getY() + 0.1d, z);

            //create and place sword
            double swordXOffset = random.nextDouble() * 15;
            double swordYOffset = random.nextDouble() * 360;

            RMSwordEntity rmSword = new RMSwordEntity(
                    player.server.getLevel(ModDimensions.REALITY_MARBLE),
                    spawnPos,
                    player,
                    sword,
                    new Vec3(swordXOffset, swordYOffset, 0),
                    true
            );

            //ensure its in correct level
            player.server.getLevel(ModDimensions.REALITY_MARBLE).addFreshEntity(rmSword);
        }
    }

    private static void replaceUsedSwords(ServerLevel level, ArenaInstance arenaInstance) {

        //get player check null
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(arenaInstance.getCasterUUID());
        if (player == null) return;

        //dynamic checker
        Vec3 center = arenaInstance.getCenter();
        AABB arenaVolume = new AABB(
                center.x - 70, center.y - 10, center.z - 70,
                center.x + 70, center.y + 50, center.z + 70);

        List<RMSwordEntity> existingGroundSwords = level.getEntitiesOfClass(RMSwordEntity.class, arenaVolume, RMSwordEntity::isGrounded);

        int placedSwords = existingGroundSwords.size();

        if (placedSwords < MAX_GROUND_SWORDS) {
            int swordsToPlace = MAX_GROUND_SWORDS - placedSwords;

            //sequentially place swords depending on mana reserves
            for (int i = 0; i < swordsToPlace; i++) {
                if (ManaUsageUtil.consumeMana(arenaInstance.getUBWType(), 5, player)) {
                    placeNewSwords(level, arenaInstance, 1);
                } else {
                    //halt if no mana (fallback)
                    return;
                }
            }
        }
    }

    private static void placeSwords(ServerLevel level, ArenaInstance arenaInstance, int swordNumber) {

        //get player capability check null
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(arenaInstance.getCasterUUID());
        if (player == null) return;
        var ubw = player.getCapability(UBWPlayerCapabilityProvider.PLAYER_UBW).orElse(null);
        if (ubw == null) return;

        //check no swords available
        if (ubw.getTracedWeapons().isEmpty()) {return;}

        RandomSource random = level.getRandom();

        //rough for loop for making under 125 swords
        for (int i = 0; i < swordNumber; i++) {

            //gets random sword no weighting
            ItemStack sword = ubw.getTracedWeapons().get(random.nextInt(ubw.getTracedWeapons().size()));

            //Get Random XYZ in circular formation
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = Math.sqrt(random.nextDouble()) * 15;

            double x = arenaInstance.getCenter().x + Math.cos(angle) * radius;
            double z = arenaInstance.getCenter().z + Math.sin(angle) * radius;

            BlockPos top = level.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos((int) x, 0,(int) z)
            );

            Vec3 pos = new Vec3(x,top.getY() + 0.1d, z);

            //create and place sword
            double swordXOffset = random.nextDouble() * 15;
            double swordYOffset = random.nextDouble() * 15;

            RMSwordEntity rmSword = new RMSwordEntity(
                    player.server.getLevel(ModDimensions.REALITY_MARBLE),
                    pos,
                    player,
                    sword,
                    new Vec3(swordXOffset, swordYOffset, 0),
                    true
            );

            //ensure its in correct level
            player.server.getLevel(ModDimensions.REALITY_MARBLE).addFreshEntity(rmSword);

        }
    }

    private static void enforceBoundary(ServerLevel level, ArenaInstance arenaInstance, Entity entity) {

        //ServerPlayer caster = (ServerPlayer) level.getPlayerByUUID(arenaInstance.getCasterUUID());

        double softBoundary = 29;
        double hardBoundary = 33;

        double entityXOffset = Math.abs(entity.getX() - arenaInstance.getCenter().x);
        double entityZOffset = Math.abs(entity.getX() - arenaInstance.getCenter().z);

        //fake fire if entity is player
        if (entity instanceof ServerPlayer player) {

            //if in range of soft boundary effect but not at hard limit
            if (entityXOffset >= softBoundary || entityZOffset >= softBoundary) {
                if (entityXOffset < hardBoundary || entityZOffset < hardBoundary) {

                    //even if flying
                    BlockPos floorPos = player.blockPosition().below();

                    if (level.getBlockState(floorPos).is(Blocks.RED_SANDSTONE) || level.getBlockState(floorPos).is(Blocks.RED_SAND) || level.getBlockState(floorPos).is(Blocks.SNOW)) {

                        ClientboundBlockUpdatePacket fakeBlockRenderPacket = getFakeBlockRenderPacket(arenaInstance, floorPos);
                        player.connection.send(fakeBlockRenderPacket);
                    }
                }
            }
        }

        //movement away regardless
        if (entityXOffset >= hardBoundary || entityZOffset >= hardBoundary) {

            //push towards center
            Vec3 pushForce = new Vec3(arenaInstance.getCenter().x - entity.getX(), 1, arenaInstance.getCenter().z - entity.getZ());

            entity.setDeltaMovement(pushForce.x * 0.5, pushForce.y, pushForce.z * 0.5);
            entity.hurtMarked = true;

            //small particles
            if (arenaInstance.getUBWType() != UBWType.OATH_UNDER_SNOW) {
                level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY(), entity.getZ(), 15, 0.3, 0.6, 0.3, 0.05);
            } else {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, entity.getX(), entity.getY(), entity.getZ(), 15, 0.3, 0.6, 0.3, 0.05);
            }
        }

    }

    //new checker for floor heightmap ignoring sky
    private static BlockPos findTrueArenaFloor(ServerLevel level, double x, double z) {
        int startX = (int) Math.floor(x);
        int startZ = (int) Math.floor(z);

        BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos(startX, 110, startZ);

        //faster scan from Y=110 to Y=100
        while (scanPos.getY() > 100) {
            BlockState state = level.getBlockState(scanPos);

            // Gets next solid block
            if (!state.isAir() && !state.liquid()) {
                return scanPos.immutable();
            }
            scanPos.move(0, -1, 0);
        }

        //fallback pos
        return new BlockPos(startX, 104, startZ);
    }

    private static @NotNull ClientboundBlockUpdatePacket getFakeBlockRenderPacket(ArenaInstance arenaInstance, BlockPos floorPos) {
        ClientboundBlockUpdatePacket fakeBlockRenderPacket;

        //set block above to fire (change to set nearby hardBoundary blocks to fire)
        if (arenaInstance.getUBWType() != UBWType.OATH_UNDER_SNOW) {
            fakeBlockRenderPacket = new ClientboundBlockUpdatePacket(floorPos.above(), Blocks.FIRE.defaultBlockState());
        } else {
            fakeBlockRenderPacket = new ClientboundBlockUpdatePacket(floorPos.above(), Blocks.SOUL_FIRE.defaultBlockState());
        }
        return fakeBlockRenderPacket;
    }
}
