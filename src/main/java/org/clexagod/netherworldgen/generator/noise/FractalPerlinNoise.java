package org.clexagod.netherworldgen.generator.noise;

import org.clexagod.netherworldgen.generator.SeedMixer;

public final class FractalPerlinNoise {
    private final ImprovedPerlinNoise[] octaves;
    private final double lacunarity;
    private final double persistence;
    private final double normalizationFactor;

    public FractalPerlinNoise(long seed, int octaveCount, double lacunarity, double persistence) {
        this.lacunarity = lacunarity;
        this.persistence = persistence;
        this.octaves = new ImprovedPerlinNoise[octaveCount];

        double amplitude = 1.0;
        double normalizationFactor = 0.0;
        for (int octave = 0; octave < octaveCount; octave++) {
            long octaveSeed = SeedMixer.mixSeed(seed, octave, 0, 0x6ac690c5a5f2c37bL);
            octaves[octave] = new ImprovedPerlinNoise(octaveSeed);
            normalizationFactor += amplitude;
            amplitude *= persistence;
        }
        this.normalizationFactor = normalizationFactor == 0.0 ? 1.0 : normalizationFactor;
    }

    public double sample2D(double x, double z) {
        double value = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;

        for (var octave : octaves) {
            value += octave.sample2D(x * frequency, z * frequency) * amplitude;
            amplitude *= persistence;
            frequency *= lacunarity;
        }

        return value / normalizationFactor;
    }

    public double sample3D(double x, double y, double z) {
        double value = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;

        for (var octave : octaves) {
            value += octave.sample(x * frequency, y * frequency, z * frequency) * amplitude;
            amplitude *= persistence;
            frequency *= lacunarity;
        }

        return value / normalizationFactor;
    }
}
