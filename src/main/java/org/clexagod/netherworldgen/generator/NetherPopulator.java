package org.clexagod.netherworldgen.generator;

import lombok.Value;
import lombok.experimental.Accessors;
import org.allaymc.api.block.property.enums.PillarAxis;
import org.allaymc.api.block.property.type.BlockPropertyTypes;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.registry.Registries;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.feature.WorldFeature;
import org.allaymc.api.world.feature.WorldFeatureContext;
import org.allaymc.api.world.generator.context.PopulateContext;
import org.allaymc.api.world.generator.function.Populator;

import java.util.Random;

public final class NetherPopulator implements Populator {
    private static final int CHUNK_SIZE = 16;
    private static final int MIN_Y = 0;
    private static final int MAX_Y = 127;
    private static final int CEILING_SCAN_START_Y = 124;
    private static final int TOP_SURFACE_SCAN_START_Y = 125;
    private static final int MIN_CEILING_CLEARANCE_ABOVE_LAVA = 8;
    private static final int MIN_SURFACE_CLEARANCE_ABOVE_LAVA = 1;

    private static final int GLOWSTONE_ATTEMPTS = 8;
    private static final int GLOWSTONE_CLUSTER_STEPS = 40;
    private static final int GLOWSTONE_HORIZONTAL_SPREAD = 4;
    private static final int GLOWSTONE_VERTICAL_SPREAD = 7;
    private static final int FIRE_ATTEMPTS = 5;
    private static final int LAVA_SPRING_ATTEMPTS = 6;
    private static final int REQUIRED_LAVA_SPRING_NEIGHBORS = 4;

    private static final int CRIMSON_PLANT_ATTEMPTS = 112;
    private static final int WARPED_PLANT_ATTEMPTS = 120;
    private static final int SOUL_BONE_ATTEMPTS = 24;
    private static final int BASALT_PILLAR_ATTEMPTS = 48;
    private static final int BASALT_MAGMA_ATTEMPTS = 18;
    private static final int CRIMSON_WEEPING_VINE_ATTEMPTS = 4;
    private static final int WARPED_TWISTING_VINE_ATTEMPTS = 5;
    private static final int HUGE_FUNGUS_ATTEMPTS = 7;
    private static final int HUGE_FUNGUS_CHANCE = 1;
    private static final int MAX_VINE_LENGTH = 14;

    private static final Identifier HUGE_CRIMSON_FUNGUS = new Identifier("minecraft:huge_crimson_fungus");
    private static final Identifier HUGE_WARPED_FUNGUS = new Identifier("minecraft:huge_warped_fungus");

    private static final BlockState QUARTZ_ORE = BlockTypes.QUARTZ_ORE.getDefaultState();
    private static final BlockState NETHER_GOLD_ORE = BlockTypes.NETHER_GOLD_ORE.getDefaultState();
    private static final BlockState ANCIENT_DEBRIS = BlockTypes.ANCIENT_DEBRIS.getDefaultState();
    private static final BlockState GLOWSTONE = BlockTypes.GLOWSTONE.getDefaultState();
    private static final BlockState FIRE = BlockTypes.FIRE.getDefaultState();
    private static final BlockState SOUL_FIRE = BlockTypes.SOUL_FIRE.getDefaultState();
    private static final BlockState LAVA = BlockTypes.LAVA.getDefaultState();
    private static final BlockState BASALT = BlockTypes.BASALT.getDefaultState();
    private static final BlockState MAGMA = BlockTypes.MAGMA.getDefaultState();
    private static final BlockState CRIMSON_FUNGUS = BlockTypes.CRIMSON_FUNGUS.getDefaultState();
    private static final BlockState CRIMSON_ROOTS = BlockTypes.CRIMSON_ROOTS.getDefaultState();
    private static final BlockState WARPED_FUNGUS = BlockTypes.WARPED_FUNGUS.getDefaultState();
    private static final BlockState WARPED_ROOTS = BlockTypes.WARPED_ROOTS.getDefaultState();
    private static final BlockState NETHER_SPROUTS = BlockTypes.NETHER_SPROUTS.getDefaultState();
    private static final BlockState BONE_BLOCK_Y = BlockTypes.BONE_BLOCK.getDefaultState().setPropertyValue(BlockPropertyTypes.PILLAR_AXIS, PillarAxis.Y);
    private static final BlockState BONE_BLOCK_X = BlockTypes.BONE_BLOCK.getDefaultState().setPropertyValue(BlockPropertyTypes.PILLAR_AXIS, PillarAxis.X);
    private static final BlockState BONE_BLOCK_Z = BlockTypes.BONE_BLOCK.getDefaultState().setPropertyValue(BlockPropertyTypes.PILLAR_AXIS, PillarAxis.Z);

    private static final OreVeinSettings QUARTZ_VEIN = OreVeinSettings.of(QUARTZ_ORE, 9, 10, 117, 7, false, 0.55, 0.90, false);
    private static final OreVeinSettings GOLD_VEIN = OreVeinSettings.of(NETHER_GOLD_ORE, 4, 10, 117, 5, true, 0.50, 0.80, false);
    private static final OreVeinSettings ANCIENT_DEBRIS_SMALL_VEIN = OreVeinSettings.of(ANCIENT_DEBRIS, 1, 8, 22, 1, false, 0.60, 0.70, true);
    private static final OreVeinSettings ANCIENT_DEBRIS_LARGE_VEIN = OreVeinSettings.of(ANCIENT_DEBRIS, 1, 8, 18, 2, false, 0.65, 0.80, true);

    private final NetherGeneratorPreset preset;
    private final NetherBiomeSelector biomeSelector;

    public NetherPopulator(NetherGeneratorPreset preset) {
        this.preset = preset;
        this.biomeSelector = new NetherBiomeSelector(preset);
    }

    @Override
    public boolean apply(PopulateContext context) {
        int chunkX = context.getCurrentChunk().getX();
        int chunkZ = context.getCurrentChunk().getZ();
        ChunkArea chunkArea = ChunkArea.of(chunkX << 4, chunkZ << 4);
        Random random = new Random(SeedMixer.mixSeed(preset.seed(), chunkX, chunkZ, 0x7331b00bL));

        populateGlobalFeatures(context, random, chunkArea);
        if (preset.generateBiomeDecorations()) {
            populateBiomeFeatures(context, random, chunkArea);
        }
        if (preset.generateFungi()) {
            populateHugeFungi(context, random, chunkArea, NetherBiome.CRIMSON_FOREST, HUGE_CRIMSON_FUNGUS);
            populateHugeFungi(context, random, chunkArea, NetherBiome.WARPED_FOREST, HUGE_WARPED_FUNGUS);
        }

        return true;
    }

    private void populateGlobalFeatures(PopulateContext context, Random random, ChunkArea chunkArea) {
        if (preset.generateQuartz()) {
            populateOre(context, random, chunkArea, QUARTZ_VEIN);
        }
        if (preset.generateGold()) {
            populateOre(context, random, chunkArea, GOLD_VEIN);
        }
        if (preset.generateAncientDebris()) {
            populateOre(context, random, chunkArea, ANCIENT_DEBRIS_SMALL_VEIN);
            populateOre(context, random, chunkArea, ANCIENT_DEBRIS_LARGE_VEIN);
        }
        if (preset.generateGlowstone()) {
            populateGlowstone(context, random, chunkArea);
        }
        if (preset.generateFire()) {
            populateFire(context, random, chunkArea);
            populateLavaSprings(context, random, chunkArea);
        }
    }

    private void populateBiomeFeatures(PopulateContext context, Random random, ChunkArea chunkArea) {
        populateCrimsonPlants(context, random, chunkArea);
        populateWarpedPlants(context, random, chunkArea);
        populateWeepingVines(context, random, chunkArea);
        populateTwistingVines(context, random, chunkArea);
        populateSoulValleyBones(context, random, chunkArea);
        populateBasaltPillars(context, random, chunkArea);
        populateBasaltMagma(context, random, chunkArea);
    }

    private void populateOre(PopulateContext context, Random random, ChunkArea chunkArea, OreVeinSettings settings) {
        for (int attempt = 0; attempt < settings.attempts(); attempt++) {
            int x = chunkArea.randomX(random);
            int y = settings.randomY(random);
            int z = chunkArea.randomZ(random);
            carveOreVein(context, random, x, y, z, settings);
        }
    }

    private void carveOreVein(PopulateContext context, Random random, int x, int y, int z, OreVeinSettings settings) {
        double angle = random.nextDouble() * Math.PI;
        double dx = Math.sin(angle);
        double dz = Math.cos(angle);
        double startX = x + dx * settings.size() / 8.0;
        double endX = x - dx * settings.size() / 8.0;
        double startZ = z + dz * settings.size() / 8.0;
        double endZ = z - dz * settings.size() / 8.0;
        double startY = y + random.nextInt(3) - 1;
        double endY = y + random.nextInt(3) - 1;

        for (int step = 0; step < settings.size(); step++) {
            double progress = step / (double) settings.size();
            double centerX = lerp(startX, endX, progress);
            double centerY = lerp(startY, endY, progress);
            double centerZ = lerp(startZ, endZ, progress);
            double radius = settings.randomRadius(random, progress);
            replaceOreSphere(context, centerX, centerY, centerZ, radius, settings);
        }
    }

    private void replaceOreSphere(PopulateContext context, double centerX, double centerY, double centerZ, double radius, OreVeinSettings settings) {
        int minX = (int) Math.floor(centerX - radius);
        int maxX = (int) Math.floor(centerX + radius);
        int minY = (int) Math.floor(centerY - radius);
        int maxY = (int) Math.floor(centerY + radius);
        int minZ = (int) Math.floor(centerZ - radius);
        int maxZ = (int) Math.floor(centerZ + radius);
        double radiusSquared = radius * radius;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                if (y < MIN_Y || y > MAX_Y) {
                    continue;
                }
                for (int z = minZ; z <= maxZ; z++) {
                    double dx = x + 0.5 - centerX;
                    double dy = y + 0.5 - centerY;
                    double dz = z + 0.5 - centerZ;
                    if (dx * dx + dy * dy + dz * dz > radiusSquared) {
                        continue;
                    }

                    if (canPlaceOreAt(context, x, y, z, settings)) {
                        context.setBlockState(x, y, z, settings.blockState());
                    }
                }
            }
        }
    }

    private void populateGlowstone(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < GLOWSTONE_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            int ceilingY = findCeiling(context, x, z);
            if (ceilingY == -1) {
                continue;
            }
            placeGlowstoneCluster(context, random, x, ceilingY - 1, z);
        }
    }

    private void placeGlowstoneCluster(PopulateContext context, Random random, int x, int y, int z) {
        if (!isAir(context, x, y, z) || !isSolid(context, x, y + 1, z)) {
            return;
        }

        context.setBlockState(x, y, z, GLOWSTONE);
        for (int step = 0; step < GLOWSTONE_CLUSTER_STEPS; step++) {
            int px = x + random.nextInt(GLOWSTONE_HORIZONTAL_SPREAD * 2 + 1) - GLOWSTONE_HORIZONTAL_SPREAD;
            int py = y - random.nextInt(GLOWSTONE_VERTICAL_SPREAD);
            int pz = z + random.nextInt(GLOWSTONE_HORIZONTAL_SPREAD * 2 + 1) - GLOWSTONE_HORIZONTAL_SPREAD;
            if (!isAir(context, px, py, pz)) {
                continue;
            }
            if (countAdjacentGlowstone(context, px, py, pz) > 0) {
                context.setBlockState(px, py, pz, GLOWSTONE);
            }
        }
    }

    private void populateFire(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < FIRE_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            int y = findTopSurface(context, x, z);
            if (y == -1 || !isAir(context, x, y + 1, z)) {
                continue;
            }

            BlockType<?> below = context.getBlockState(x, y, z).getBlockType();
            if (below == BlockTypes.SOUL_SAND || below == BlockTypes.SOUL_SOIL) {
                context.setBlockState(x, y + 1, z, SOUL_FIRE);
            } else if (isFireBase(below)) {
                context.setBlockState(x, y + 1, z, FIRE);
            }
        }
    }

    private void populateLavaSprings(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < LAVA_SPRING_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int y = preset.lavaLevel() + 4 + random.nextInt(60);
            int z = chunkArea.randomZ(random);
            if (!isAir(context, x, y, z)) {
                continue;
            }
            if (countSolidNeighbors(context, x, y, z) >= REQUIRED_LAVA_SPRING_NEIGHBORS) {
                context.setBlockState(x, y, z, LAVA);
            }
        }
    }

    private void populateCrimsonPlants(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < CRIMSON_PLANT_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            if (biomeSelector.pick(x, z) != NetherBiome.CRIMSON_FOREST) {
                continue;
            }

            int y = findTopSurface(context, x, z);
            if (y == -1 || !isAir(context, x, y + 1, z)) {
                continue;
            }

            BlockType<?> ground = context.getBlockState(x, y, z).getBlockType();
            if (ground != BlockTypes.CRIMSON_NYLIUM && ground != BlockTypes.NETHER_WART_BLOCK) {
                continue;
            }

            context.setBlockState(x, y + 1, z, random.nextInt(6) == 0 ? CRIMSON_FUNGUS : CRIMSON_ROOTS);
        }
    }

    private void populateWarpedPlants(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < WARPED_PLANT_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            if (biomeSelector.pick(x, z) != NetherBiome.WARPED_FOREST) {
                continue;
            }

            int y = findTopSurface(context, x, z);
            if (y == -1 || !isAir(context, x, y + 1, z)) {
                continue;
            }

            BlockType<?> ground = context.getBlockState(x, y, z).getBlockType();
            if (ground != BlockTypes.WARPED_NYLIUM && ground != BlockTypes.WARPED_WART_BLOCK) {
                continue;
            }

            int roll = random.nextInt(8);
            BlockState plant = roll == 0 ? WARPED_FUNGUS : (roll <= 2 ? NETHER_SPROUTS : WARPED_ROOTS);
            context.setBlockState(x, y + 1, z, plant);
        }
    }

    private void populateHugeFungi(PopulateContext context, Random random, ChunkArea chunkArea, NetherBiome biome, Identifier featureId) {
        WorldFeature feature = Registries.WORLD_FEATURES.get(featureId);
        if (feature == null) {
            return;
        }

        WorldFeatureContext featureContext = new WorldFeatureContext(context.getChunkSource());
        for (int attempt = 0; attempt < HUGE_FUNGUS_ATTEMPTS; attempt++) {
            if (random.nextInt(HUGE_FUNGUS_CHANCE) != 0) {
                continue;
            }

            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            if (biomeSelector.pick(x, z) != biome) {
                continue;
            }

            int y = findTopSurface(context, x, z);
            if (y == -1 || !isAir(context, x, y + 1, z)) {
                continue;
            }

            BlockType<?> ground = context.getBlockState(x, y, z).getBlockType();
            if (!isValidFungusGround(biome, ground)) {
                continue;
            }

            feature.place(featureContext, x, y + 1, z);
        }
    }

    private void populateWeepingVines(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < CRIMSON_WEEPING_VINE_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            if (biomeSelector.pick(x, z) != NetherBiome.CRIMSON_FOREST) {
                continue;
            }

            int ceilingY = findCeiling(context, x, z);
            if (ceilingY == -1 || !canHostWeepingVines(context.getBlockState(x, ceilingY, z).getBlockType())) {
                continue;
            }

            int startY = ceilingY - 1;
            int airSpan = countAirSpan(context, x, startY, z, -1, MAX_VINE_LENGTH);
            if (airSpan < 2) {
                continue;
            }

            int length = 2 + random.nextInt(airSpan - 1);
            placeVinesDownward(context, random, x, startY, z, length);
        }
    }

    private void populateTwistingVines(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < WARPED_TWISTING_VINE_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            if (biomeSelector.pick(x, z) != NetherBiome.WARPED_FOREST) {
                continue;
            }

            int y = findTopSurface(context, x, z);
            if (y == -1 || !isAir(context, x, y + 1, z)) {
                continue;
            }

            BlockType<?> ground = context.getBlockState(x, y, z).getBlockType();
            if (ground != BlockTypes.WARPED_NYLIUM && ground != BlockTypes.WARPED_WART_BLOCK) {
                continue;
            }

            int startY = y + 1;
            int airSpan = countAirSpan(context, x, startY, z, 1, MAX_VINE_LENGTH);
            if (airSpan < 2) {
                continue;
            }

            int length = 1 + random.nextInt(airSpan);
            placeVinesUpward(context, random, x, startY, z, length);
        }
    }

    private void populateSoulValleyBones(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < SOUL_BONE_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            if (biomeSelector.pick(x, z) != NetherBiome.SOUL_SAND_VALLEY) {
                continue;
            }

            int y = findTopSurface(context, x, z);
            if (y == -1 || !isAir(context, x, y + 1, z)) {
                continue;
            }

            BlockType<?> ground = context.getBlockState(x, y, z).getBlockType();
            if (ground != BlockTypes.SOUL_SAND && ground != BlockTypes.SOUL_SOIL) {
                continue;
            }

            placeBoneStructure(context, random, x, y + 1, z);
        }
    }

    private void placeBoneStructure(PopulateContext context, Random random, int x, int y, int z) {
        int verticalHeight = 1 + random.nextInt(4);
        for (int offset = 0; offset < verticalHeight && y + offset <= MAX_Y; offset++) {
            if (!isAir(context, x, y + offset, z)) {
                break;
            }
            context.setBlockState(x, y + offset, z, BONE_BLOCK_Y);
        }

        if (random.nextBoolean()) {
            int branchY = y + Math.max(0, verticalHeight - 1);
            int branchLength = 1 + random.nextInt(3);
            boolean alongX = random.nextBoolean();
            int stepX = alongX ? (random.nextBoolean() ? 1 : -1) : 0;
            int stepZ = alongX ? 0 : (random.nextBoolean() ? 1 : -1);
            BlockState branchState = alongX ? BONE_BLOCK_X : BONE_BLOCK_Z;

            for (int branch = 1; branch <= branchLength; branch++) {
                int bx = x + stepX * branch;
                int bz = z + stepZ * branch;
                if (!isAir(context, bx, branchY, bz)) {
                    break;
                }
                context.setBlockState(bx, branchY, bz, branchState);
            }
        }
    }

    private void populateBasaltPillars(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < BASALT_PILLAR_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            if (biomeSelector.pick(x, z) != NetherBiome.BASALT_DELTAS) {
                continue;
            }

            int y = findTopSurface(context, x, z);
            if (y == -1 || !isAir(context, x, y + 1, z)) {
                continue;
            }

            BlockType<?> ground = context.getBlockState(x, y, z).getBlockType();
            if (ground != BlockTypes.BLACKSTONE && ground != BlockTypes.BASALT && ground != BlockTypes.MAGMA) {
                continue;
            }

            int height = 1 + random.nextInt(5);
            for (int offset = 1; offset <= height && y + offset <= MAX_Y; offset++) {
                if (!isAir(context, x, y + offset, z)) {
                    break;
                }
                context.setBlockState(x, y + offset, z, BASALT);
            }
        }
    }

    private void populateBasaltMagma(PopulateContext context, Random random, ChunkArea chunkArea) {
        for (int attempt = 0; attempt < BASALT_MAGMA_ATTEMPTS; attempt++) {
            int x = chunkArea.randomX(random);
            int z = chunkArea.randomZ(random);
            if (biomeSelector.pick(x, z) != NetherBiome.BASALT_DELTAS) {
                continue;
            }

            int y = findTopSurface(context, x, z);
            if (y == -1 || !isAir(context, x, y + 1, z)) {
                continue;
            }

            BlockType<?> ground = context.getBlockState(x, y, z).getBlockType();
            if ((ground == BlockTypes.BLACKSTONE || ground == BlockTypes.BASALT || ground == BlockTypes.MAGMA) && hasAdjacentLava(context, x, y, z)) {
                context.setBlockState(x, y, z, MAGMA);
            }
        }
    }

    private void placeVinesDownward(PopulateContext context, Random random, int x, int startY, int z, int length) {
        for (int offset = 0; offset < length; offset++) {
            int y = startY - offset;
            if (!isAir(context, x, y, z)) {
                return;
            }
            BlockState state = BlockTypes.WEEPING_VINES.getDefaultState().setPropertyValue(BlockPropertyTypes.WEEPING_VINES_AGE, random.nextInt(26));
            context.setBlockState(x, y, z, state);
        }
    }

    private void placeVinesUpward(PopulateContext context, Random random, int x, int startY, int z, int length) {
        for (int offset = 0; offset < length; offset++) {
            int y = startY + offset;
            if (!isAir(context, x, y, z)) {
                return;
            }
            BlockState state = BlockTypes.TWISTING_VINES.getDefaultState().setPropertyValue(BlockPropertyTypes.TWISTING_VINES_AGE, random.nextInt(26));
            context.setBlockState(x, y, z, state);
        }
    }

    private int findCeiling(PopulateContext context, int x, int z) {
        for (int y = CEILING_SCAN_START_Y; y >= preset.lavaLevel() + MIN_CEILING_CLEARANCE_ABOVE_LAVA; y--) {
            if (isSolid(context, x, y, z) && isAir(context, x, y - 1, z)) {
                return y;
            }
        }
        return -1;
    }

    private int findTopSurface(PopulateContext context, int x, int z) {
        for (int y = TOP_SURFACE_SCAN_START_Y; y >= preset.lavaLevel() + MIN_SURFACE_CLEARANCE_ABOVE_LAVA; y--) {
            if (isSolid(context, x, y, z) && isAir(context, x, y + 1, z)) {
                return y;
            }
        }
        return -1;
    }

    private int countAirSpan(PopulateContext context, int x, int startY, int z, int direction, int maxLength) {
        int span = 0;
        for (int offset = 0; offset < maxLength; offset++) {
            int y = startY + direction * offset;
            if (y < MIN_Y || y > MAX_Y || !isAir(context, x, y, z)) {
                break;
            }
            span++;
        }
        return span;
    }

    private int countAdjacentGlowstone(PopulateContext context, int x, int y, int z) {
        int adjacentGlowstone = 0;
        adjacentGlowstone += isBlock(context, x + 1, y, z, BlockTypes.GLOWSTONE) ? 1 : 0;
        adjacentGlowstone += isBlock(context, x - 1, y, z, BlockTypes.GLOWSTONE) ? 1 : 0;
        adjacentGlowstone += isBlock(context, x, y + 1, z, BlockTypes.GLOWSTONE) ? 1 : 0;
        adjacentGlowstone += isBlock(context, x, y - 1, z, BlockTypes.GLOWSTONE) ? 1 : 0;
        adjacentGlowstone += isBlock(context, x, y, z + 1, BlockTypes.GLOWSTONE) ? 1 : 0;
        adjacentGlowstone += isBlock(context, x, y, z - 1, BlockTypes.GLOWSTONE) ? 1 : 0;
        return adjacentGlowstone;
    }

    private int countSolidNeighbors(PopulateContext context, int x, int y, int z) {
        int solidNeighbors = 0;
        solidNeighbors += isSolid(context, x + 1, y, z) ? 1 : 0;
        solidNeighbors += isSolid(context, x - 1, y, z) ? 1 : 0;
        solidNeighbors += isSolid(context, x, y, z + 1) ? 1 : 0;
        solidNeighbors += isSolid(context, x, y, z - 1) ? 1 : 0;
        solidNeighbors += isSolid(context, x, y - 1, z) ? 1 : 0;
        return solidNeighbors;
    }

    private boolean hasAdjacentLava(PopulateContext context, int x, int y, int z) {
        return isBlock(context, x + 1, y, z, BlockTypes.LAVA)
                || isBlock(context, x - 1, y, z, BlockTypes.LAVA)
                || isBlock(context, x, y, z + 1, BlockTypes.LAVA)
                || isBlock(context, x, y, z - 1, BlockTypes.LAVA);
    }

    private boolean canPlaceOreAt(PopulateContext context, int x, int y, int z, OreVeinSettings settings) {
        if (!canReplaceForOre(context.getBlockState(x, y, z).getBlockType(), settings.blockState().getBlockType())) {
            return false;
        }

        if (!settings.enclosedOnly()) {
            return true;
        }

        return isFullyBuried(context, x, y, z);
    }

    private boolean canReplaceForOre(BlockType<?> currentBlock, BlockType<?> oreType) {
        if (oreType == BlockTypes.ANCIENT_DEBRIS) {
            return currentBlock == BlockTypes.NETHERRACK || currentBlock == BlockTypes.BASALT || currentBlock == BlockTypes.BLACKSTONE;
        }
        return currentBlock == BlockTypes.NETHERRACK;
    }

    private boolean isFullyBuried(PopulateContext context, int x, int y, int z) {
        return isSolid(context, x + 1, y, z)
                && isSolid(context, x - 1, y, z)
                && isSolid(context, x, y + 1, z)
                && isSolid(context, x, y - 1, z)
                && isSolid(context, x, y, z + 1)
                && isSolid(context, x, y, z - 1);
    }

    private boolean canHostWeepingVines(BlockType<?> blockType) {
        return blockType == BlockTypes.NETHERRACK
                || blockType == BlockTypes.CRIMSON_NYLIUM
                || blockType == BlockTypes.NETHER_WART_BLOCK;
    }

    private boolean isValidFungusGround(NetherBiome biome, BlockType<?> ground) {
        return switch (biome) {
            case CRIMSON_FOREST -> ground == BlockTypes.CRIMSON_NYLIUM;
            case WARPED_FOREST -> ground == BlockTypes.WARPED_NYLIUM;
            default -> false;
        };
    }

    private boolean isFireBase(BlockType<?> blockType) {
        return blockType == BlockTypes.NETHERRACK
                || blockType == BlockTypes.BLACKSTONE
                || blockType == BlockTypes.BASALT
                || blockType == BlockTypes.MAGMA;
    }

    private boolean isAir(PopulateContext context, int x, int y, int z) {
        return context.getBlockState(x, y, z).getBlockType() == BlockTypes.AIR
                && context.getBlockState(x, y, z, 1).getBlockType() == BlockTypes.AIR;
    }

    private boolean isSolid(PopulateContext context, int x, int y, int z) {
        return context.getBlockState(x, y, z).getBlockStateData().isSolid();
    }

    private boolean isBlock(PopulateContext context, int x, int y, int z, BlockType<?> blockType) {
        return context.getBlockState(x, y, z).getBlockType() == blockType;
    }

    private double lerp(double start, double end, double progress) {
        return start + (end - start) * progress;
    }

    @Value(staticConstructor = "of")
    @Accessors(fluent = true)
    private static class ChunkArea {
        int baseX;
        int baseZ;

        int randomX(Random random) {
            return baseX + random.nextInt(CHUNK_SIZE);
        }

        int randomZ(Random random) {
            return baseZ + random.nextInt(CHUNK_SIZE);
        }
    }

    @Value(staticConstructor = "of")
    @Accessors(fluent = true)
    private static class OreVeinSettings {
        BlockState blockState;
        int attempts;
        int minY;
        int maxY;
        int size;
        boolean triangularHeight;
        double minRadius;
        double maxRadius;
        boolean enclosedOnly;

        int randomY(Random random) {
            int range = maxY - minY;
            if (range <= 0) {
                return minY;
            }
            if (!triangularHeight) {
                return minY + random.nextInt(range + 1);
            }
            return minY + (random.nextInt(range + 1) + random.nextInt(range + 1)) / 2;
        }

        double randomRadius(Random random, double progress) {
            double shape = 0.90 + Math.sin(Math.PI * progress) * 0.35;
            double size = minRadius + random.nextDouble() * (maxRadius - minRadius);
            return shape * size;
        }
    }
}
