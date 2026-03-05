package org.clexagod.netherworldgen.generator;

import org.clexagod.netherworldgen.generator.noise.FractalPerlinNoise;

public final class NetherBiomeSelector {
    private static final double BIOME_SCALE = 1.0 / 256.0;
    private static final double SHIFT_SCALE = 1.0 / 704.0;
    private static final double SHIFT_STRENGTH = 36.0;
    private static final double PRIMARY_THRESHOLD = 0.16;

    private final NetherGeneratorPreset preset;
    private final FractalPerlinNoise shiftXNoise;
    private final FractalPerlinNoise shiftZNoise;
    private final FractalPerlinNoise primaryBiomeNoise;
    private final FractalPerlinNoise secondaryBiomeNoise;
    private final FractalPerlinNoise regionNoise;

    public NetherBiomeSelector(NetherGeneratorPreset preset) {
        this.preset = preset;
        this.shiftXNoise = new FractalPerlinNoise(preset.seed() ^ 0x14f4c3a2L, 2, 2.0, 0.5);
        this.shiftZNoise = new FractalPerlinNoise(preset.seed() ^ 0x39aaf17bL, 2, 2.0, 0.5);
        this.primaryBiomeNoise = new FractalPerlinNoise(preset.seed() ^ 0x51f15e5dL, 3, 2.0, 0.55);
        this.secondaryBiomeNoise = new FractalPerlinNoise(preset.seed() ^ 0x77c0ffeeL, 3, 2.0, 0.55);
        this.regionNoise = new FractalPerlinNoise(preset.seed() ^ 0x34ab91ffL, 2, 2.0, 0.5);
    }

    public NetherBiome pick(int worldX, int worldZ) {
        if (!preset.modernBiomes()) {
            return NetherBiome.HELL;
        }

        double shiftX = shiftXNoise.sample2D(worldX * SHIFT_SCALE, worldZ * SHIFT_SCALE) * SHIFT_STRENGTH;
        double shiftZ = shiftZNoise.sample2D(worldZ * SHIFT_SCALE, worldX * SHIFT_SCALE) * SHIFT_STRENGTH;
        double sampleX = (worldX + shiftX) * BIOME_SCALE;
        double sampleZ = (worldZ + shiftZ) * BIOME_SCALE;

        double region = regionNoise.sample2D(sampleX * 0.8, sampleZ * 0.8);
        double primary = clamp(primaryBiomeNoise.sample2D(sampleX, sampleZ) * 0.86 + region * 0.14);
        double secondary = clamp(secondaryBiomeNoise.sample2D(sampleZ, sampleX) * 0.80 - region * 0.10);

        if (primary >= PRIMARY_THRESHOLD) {
            return secondary >= 0.0 ? NetherBiome.WARPED_FOREST : NetherBiome.CRIMSON_FOREST;
        }
        if (primary <= -PRIMARY_THRESHOLD) {
            return secondary >= 0.0 ? NetherBiome.BASALT_DELTAS : NetherBiome.SOUL_SAND_VALLEY;
        }
        return NetherBiome.HELL;
    }

    private static double clamp(double value) {
        return Math.max(-1.0, Math.min(1.0, value));
    }
}
