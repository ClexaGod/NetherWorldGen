package org.clexagod.netherworldgen.generator;

import lombok.Value;
import lombok.experimental.Accessors;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockType;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.world.chunk.UnsafeChunk;
import org.clexagod.netherworldgen.generator.noise.LayeredValueNoise;

import java.util.Random;

final class NetherTerrainGenerator {
    private static final int CHUNK_SIZE = 16;
    private static final int MIN_Y = 0;
    private static final int MAX_Y = 127;
    private static final int MIN_BEDROCK_THICKNESS = 1;
    private static final int BEDROCK_THICKNESS_VARIATION = 5;
    private static final double SOLID_DENSITY_THRESHOLD = 0.0;

    private static final NoiseSettings PRIMARY_DENSITY_SETTINGS = NoiseSettings.of(0.018, 0.030, 0.018, 3, 2.0, 0.55);
    private static final NoiseSettings DETAIL_DENSITY_SETTINGS = NoiseSettings.of(0.046, 0.072, 0.046, 2, 2.0, 0.45);
    private static final NoiseSettings BIOME_VARIATION_SETTINGS = NoiseSettings.of(0.010, 0.010, 0.010, 2, 2.0, 0.50);
    private static final NoiseSettings PATCH_SETTINGS = NoiseSettings.of(0.080, 0.080, 0.080, 1, 2.0, 0.5);
    private static final NoiseSettings SOUL_SETTINGS = NoiseSettings.of(0.060, 0.050, 0.060, 2, 2.0, 0.5);
    private static final NoiseSettings STATE_SETTINGS = NoiseSettings.of(0.070, 0.070, 0.070, 1, 2.0, 0.5);
    private static final NoiseSettings WART_SETTINGS = NoiseSettings.of(0.050, 0.050, 0.050, 2, 2.0, 0.5);

    private static final double PRIMARY_DENSITY_WEIGHT = 0.92;
    private static final double DETAIL_DENSITY_WEIGHT = 0.16;
    private static final double BASE_DENSITY_OFFSET = 0.04;
    private static final double CAVERN_BIAS_RANGE = 34.0;
    private static final double CAVERN_BIAS_STRENGTH = 0.16;
    private static final double MID_HEIGHT = 64.0;

    private static final int LOWER_SOLID_BAND_END = 28;
    private static final double LOWER_SOLID_BAND_DIVISOR = 18.0;
    private static final int UPPER_SOLID_BAND_START = 100;
    private static final double UPPER_SOLID_BAND_DIVISOR = 14.0;

    private static final int AIR_SCAN_DISTANCE = 4;
    private static final int HELL_SURFACE_LAVA_MARGIN_BELOW = 1;
    private static final int HELL_SURFACE_LAVA_MARGIN_ABOVE = 6;
    private static final double HELL_SOUL_THRESHOLD = 0.36;
    private static final double HELL_GRAVEL_THRESHOLD = 0.56;
    private static final double WART_BLOCK_THRESHOLD = 0.58;
    private static final double SOUL_SOIL_THRESHOLD = 0.0;
    private static final double BASALT_DELTAS_MAGMA_THRESHOLD = 0.68;
    private static final double BASALT_DELTAS_STATE_THRESHOLD = 0.12;

    private static final BlockState AIR = BlockTypes.AIR.getDefaultState();
    private static final BlockState BEDROCK = BlockTypes.BEDROCK.getDefaultState();
    private static final BlockState NETHERRACK = BlockTypes.NETHERRACK.getDefaultState();
    private static final BlockState BASALT = BlockTypes.BASALT.getDefaultState();
    private static final BlockState BLACKSTONE = BlockTypes.BLACKSTONE.getDefaultState();
    private static final BlockState MAGMA = BlockTypes.MAGMA.getDefaultState();
    private static final BlockState SOUL_SAND = BlockTypes.SOUL_SAND.getDefaultState();
    private static final BlockState SOUL_SOIL = BlockTypes.SOUL_SOIL.getDefaultState();
    private static final BlockState GRAVEL = BlockTypes.GRAVEL.getDefaultState();
    private static final BlockState CRIMSON_NYLIUM = BlockTypes.CRIMSON_NYLIUM.getDefaultState();
    private static final BlockState WARPED_NYLIUM = BlockTypes.WARPED_NYLIUM.getDefaultState();
    private static final BlockState NETHER_WART_BLOCK = BlockTypes.NETHER_WART_BLOCK.getDefaultState();
    private static final BlockState WARPED_WART_BLOCK = BlockTypes.WARPED_WART_BLOCK.getDefaultState();
    private static final BlockState LAVA = BlockTypes.LAVA.getDefaultState();

    private final NetherGeneratorPreset preset;
    private final NetherBiomeSelector biomeSelector;
    private final LayeredValueNoise densityNoise;
    private final LayeredValueNoise detailNoise;
    private final LayeredValueNoise biomeVariationNoise;
    private final LayeredValueNoise patchNoise;
    private final LayeredValueNoise soulNoise;
    private final LayeredValueNoise stateNoise;
    private final LayeredValueNoise wartNoise;

    NetherTerrainGenerator(NetherGeneratorPreset preset) {
        this.preset = preset;
        this.biomeSelector = new NetherBiomeSelector(preset);
        this.densityNoise = new LayeredValueNoise(preset.seed() ^ 0x1a2b3c4dL);
        this.detailNoise = new LayeredValueNoise(preset.seed() ^ 0x5e6f7788L);
        this.biomeVariationNoise = new LayeredValueNoise(preset.seed() ^ 0x6d72aa13L);
        this.patchNoise = new LayeredValueNoise(preset.seed() ^ 0x13579bdfL);
        this.soulNoise = new LayeredValueNoise(preset.seed() ^ 0x2468ace0L);
        this.stateNoise = new LayeredValueNoise(preset.seed() ^ 0x0f0f0f0fL);
        this.wartNoise = new LayeredValueNoise(preset.seed() ^ 0x55aa55aaL);
    }

    void generate(UnsafeChunk chunk) {
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        for (int localX = 0; localX < CHUNK_SIZE; localX++) {
            for (int localZ = 0; localZ < CHUNK_SIZE; localZ++) {
                int worldX = baseX + localX;
                int worldZ = baseZ + localZ;
                generateColumn(chunk, localX, localZ, worldX, worldZ);
            }
        }
    }

    private void generateColumn(UnsafeChunk chunk, int localX, int localZ, int worldX, int worldZ) {
        NetherBiome biome = biomeSelector.pick(worldX, worldZ);
        fillBiomeColumn(chunk, localX, localZ, biome);
        generateBaseColumn(chunk, localX, localZ, worldX, worldZ, biome);
        applySurfaceRules(chunk, localX, localZ, worldX, worldZ, biome);
    }

    private void fillBiomeColumn(UnsafeChunk chunk, int localX, int localZ, NetherBiome biome) {
        for (int y = chunk.getDimensionInfo().minHeight(); y <= chunk.getDimensionInfo().maxHeight(); y++) {
            chunk.setBiome(localX, y, localZ, biome.biomeType());
        }
    }

    private void generateBaseColumn(UnsafeChunk chunk, int localX, int localZ, int worldX, int worldZ, NetherBiome biome) {
        Random random = new Random(SeedMixer.mixSeed(preset.seed(), worldX, worldZ, 0x44556677L));
        int floorBedrockThickness = MIN_BEDROCK_THICKNESS + random.nextInt(BEDROCK_THICKNESS_VARIATION);
        int ceilingBedrockThickness = MIN_BEDROCK_THICKNESS + random.nextInt(BEDROCK_THICKNESS_VARIATION);

        for (int y = MIN_Y; y <= MAX_Y; y++) {
            if (isBedrockLayer(y, floorBedrockThickness, ceilingBedrockThickness)) {
                chunk.setBlockState(localX, y, localZ, BEDROCK);
                continue;
            }

            placeBaseBlock(chunk, localX, y, localZ, worldX, worldZ, biome);
        }
    }

    private boolean isBedrockLayer(int y, int floorBedrockThickness, int ceilingBedrockThickness) {
        return y < floorBedrockThickness || y >= MAX_Y + 1 - ceilingBedrockThickness;
    }

    private void placeBaseBlock(UnsafeChunk chunk, int localX, int y, int localZ, int worldX, int worldZ, NetherBiome biome) {
        double density = sampleDensity(worldX, y, worldZ, biome);
        if (density > SOLID_DENSITY_THRESHOLD) {
            chunk.setBlockState(localX, y, localZ, NETHERRACK);
        } else if (y <= preset.lavaLevel()) {
            chunk.setBlockState(localX, y, localZ, LAVA);
        } else {
            chunk.setBlockState(localX, y, localZ, AIR);
        }
    }

    private double sampleDensity(int worldX, int y, int worldZ, NetherBiome biome) {
        double primary = sampleNoise(densityNoise, PRIMARY_DENSITY_SETTINGS, worldX, y, worldZ);
        double detail = sampleNoise(detailNoise, DETAIL_DENSITY_SETTINGS, worldX, y, worldZ) * DETAIL_DENSITY_WEIGHT;
        double biomeVariation = sampleNoise(biomeVariationNoise, BIOME_VARIATION_SETTINGS, worldX, y, worldZ) * biome.roughness();
        double cavernBias = sampleCavernBias(y);

        double density = primary * PRIMARY_DENSITY_WEIGHT + detail + BASE_DENSITY_OFFSET + biome.densityBias() + biomeVariation - cavernBias;
        return applyVerticalDensityBias(density, y);
    }

    private double sampleNoise(LayeredValueNoise noise, NoiseSettings settings, int worldX, int y, int worldZ) {
        return noise.sample3D(
                worldX * settings.scaleX(),
                y * settings.scaleY(),
                worldZ * settings.scaleZ(),
                settings.octaves(),
                settings.lacunarity(),
                settings.persistence()
        );
    }

    private double sampleCavernBias(int y) {
        return Math.max(0.0, 1.0 - Math.abs(y - MID_HEIGHT) / CAVERN_BIAS_RANGE) * CAVERN_BIAS_STRENGTH;
    }

    private double applyVerticalDensityBias(double density, int y) {
        if (y < LOWER_SOLID_BAND_END) {
            density += (LOWER_SOLID_BAND_END - y) / LOWER_SOLID_BAND_DIVISOR;
        }
        if (y > UPPER_SOLID_BAND_START) {
            density += (y - UPPER_SOLID_BAND_START) / UPPER_SOLID_BAND_DIVISOR;
        }
        return density;
    }

    private void applySurfaceRules(UnsafeChunk chunk, int localX, int localZ, int worldX, int worldZ, NetherBiome biome) {
        for (int y = MAX_Y - 1; y >= MIN_Y + 1; y--) {
            BlockState currentState = chunk.getBlockState(localX, y, localZ);
            if (currentState.getBlockType() != BlockTypes.NETHERRACK) {
                continue;
            }

            boolean topExposed = isOpenToAir(chunk, localX, y + 1, localZ, 1);
            boolean ceilingExposed = isOpenToAir(chunk, localX, y - 1, localZ, -1);
            if (!topExposed && !ceilingExposed) {
                continue;
            }

            double patch = sampleNoise(patchNoise, PATCH_SETTINGS, worldX, y, worldZ);
            double soul = sampleNoise(soulNoise, SOUL_SETTINGS, worldX, y, worldZ);
            double state = sampleNoise(stateNoise, STATE_SETTINGS, worldX, y, worldZ);
            double wart = sampleNoise(wartNoise, WART_SETTINGS, worldX, y, worldZ);

            switch (biome) {
                case HELL -> applyHellSurface(chunk, localX, y, localZ, topExposed, patch, soul);
                case SOUL_SAND_VALLEY -> applySoulSandValleySurface(chunk, localX, y, localZ, topExposed, ceilingExposed, soul);
                case CRIMSON_FOREST -> applyCrimsonForestSurface(chunk, localX, y, localZ, topExposed, wart);
                case WARPED_FOREST -> applyWarpedForestSurface(chunk, localX, y, localZ, topExposed, wart);
                case BASALT_DELTAS -> applyBasaltDeltasSurface(chunk, localX, y, localZ, topExposed, ceilingExposed, patch, state);
            }
        }
    }

    private void applyHellSurface(UnsafeChunk chunk, int localX, int y, int localZ, boolean topExposed, double patch, double soul) {
        if (!topExposed || !isNearLavaSea(y)) {
            return;
        }

        if (soul > HELL_SOUL_THRESHOLD) {
            replaceDownward(chunk, localX, y, localZ, 2, SOUL_SAND);
        } else if (patch > HELL_GRAVEL_THRESHOLD) {
            replaceDownward(chunk, localX, y, localZ, 2, GRAVEL);
        }
    }

    private void applySoulSandValleySurface(UnsafeChunk chunk, int localX, int y, int localZ, boolean topExposed, boolean ceilingExposed, double soul) {
        BlockState surface = soul > SOUL_SOIL_THRESHOLD ? SOUL_SAND : SOUL_SOIL;
        if (topExposed) {
            replaceDownward(chunk, localX, y, localZ, 3, surface);
        }
        if (ceilingExposed) {
            chunk.setBlockState(localX, y, localZ, surface);
        }
    }

    private void applyCrimsonForestSurface(UnsafeChunk chunk, int localX, int y, int localZ, boolean topExposed, double wart) {
        if (!topExposed || y <= preset.lavaLevel() + 2) {
            return;
        }

        chunk.setBlockState(localX, y, localZ, wart > WART_BLOCK_THRESHOLD ? NETHER_WART_BLOCK : CRIMSON_NYLIUM);
    }

    private void applyWarpedForestSurface(UnsafeChunk chunk, int localX, int y, int localZ, boolean topExposed, double wart) {
        if (!topExposed || y <= preset.lavaLevel() + 2) {
            return;
        }

        chunk.setBlockState(localX, y, localZ, wart > WART_BLOCK_THRESHOLD ? WARPED_WART_BLOCK : WARPED_NYLIUM);
    }

    private void applyBasaltDeltasSurface(UnsafeChunk chunk, int localX, int y, int localZ, boolean topExposed, boolean ceilingExposed, double patch, double state) {
        if (!topExposed && !ceilingExposed) {
            return;
        }

        BlockState replacement;
        if (topExposed && patch > BASALT_DELTAS_MAGMA_THRESHOLD) {
            replacement = MAGMA;
        } else if (ceilingExposed || state > BASALT_DELTAS_STATE_THRESHOLD) {
            replacement = BASALT;
        } else {
            replacement = BLACKSTONE;
        }

        chunk.setBlockState(localX, y, localZ, replacement);
        if (topExposed) {
            replaceDownward(chunk, localX, y - 1, localZ, 2, replacement == MAGMA ? BLACKSTONE : replacement);
        }
    }

    private void replaceDownward(UnsafeChunk chunk, int localX, int startY, int localZ, int depth, BlockState replacement) {
        for (int offset = 0; offset < depth; offset++) {
            int y = startY - offset;
            if (y < MIN_Y || y > MAX_Y) {
                return;
            }
            if (chunk.getBlockState(localX, y, localZ).getBlockType() != BlockTypes.NETHERRACK) {
                return;
            }
            chunk.setBlockState(localX, y, localZ, replacement);
        }
    }

    private boolean isNearLavaSea(int y) {
        return y >= preset.lavaLevel() - HELL_SURFACE_LAVA_MARGIN_BELOW
                && y <= preset.lavaLevel() + HELL_SURFACE_LAVA_MARGIN_ABOVE;
    }

    private boolean isOpenToAir(UnsafeChunk chunk, int localX, int startY, int localZ, int direction) {
        for (int distance = 0; distance < AIR_SCAN_DISTANCE; distance++) {
            int y = startY + distance * direction;
            if (y < MIN_Y || y > MAX_Y) {
                return false;
            }

            BlockState state = chunk.getBlockState(localX, y, localZ);
            BlockType<?> blockType = state.getBlockType();
            if (blockType == BlockTypes.AIR) {
                return true;
            }
            if (state.getBlockStateData().isSolid()) {
                return false;
            }
        }

        return false;
    }

    @Value(staticConstructor = "of")
    @Accessors(fluent = true)
    private static class NoiseSettings {
        double scaleX;
        double scaleY;
        double scaleZ;
        int octaves;
        double lacunarity;
        double persistence;
    }
}
