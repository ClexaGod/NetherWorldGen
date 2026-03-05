package org.clexagod.netherworldgen.generator.noise;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class LayeredValueNoise {
    private final long seed;

    public double sample2D(double x, double z, int octaves, double lacunarity, double persistence) {
        double value = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double amplitudeSum = 0.0;

        for (int octave = 0; octave < octaves; octave++) {
            value += sampleSingle2D(x * frequency, z * frequency) * amplitude;
            amplitudeSum += amplitude;
            amplitude *= persistence;
            frequency *= lacunarity;
        }

        return amplitudeSum == 0.0 ? 0.0 : value / amplitudeSum;
    }

    public double sample3D(double x, double y, double z, int octaves, double lacunarity, double persistence) {
        double value = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double amplitudeSum = 0.0;

        for (int octave = 0; octave < octaves; octave++) {
            value += sampleSingle3D(x * frequency, y * frequency, z * frequency) * amplitude;
            amplitudeSum += amplitude;
            amplitude *= persistence;
            frequency *= lacunarity;
        }

        return amplitudeSum == 0.0 ? 0.0 : value / amplitudeSum;
    }

    private double sampleSingle2D(double x, double z) {
        int x0 = fastFloor(x);
        int z0 = fastFloor(z);
        int x1 = x0 + 1;
        int z1 = z0 + 1;
        double fx = x - x0;
        double fz = z - z0;
        double u = fade(fx);
        double v = fade(fz);

        double v00 = hash(x0, 0, z0);
        double v10 = hash(x1, 0, z0);
        double v01 = hash(x0, 0, z1);
        double v11 = hash(x1, 0, z1);

        return lerp(lerp(v00, v10, u), lerp(v01, v11, u), v);
    }

    private double sampleSingle3D(double x, double y, double z) {
        int x0 = fastFloor(x);
        int y0 = fastFloor(y);
        int z0 = fastFloor(z);
        int x1 = x0 + 1;
        int y1 = y0 + 1;
        int z1 = z0 + 1;

        double fx = x - x0;
        double fy = y - y0;
        double fz = z - z0;
        double u = fade(fx);
        double v = fade(fy);
        double w = fade(fz);

        double v000 = hash(x0, y0, z0);
        double v100 = hash(x1, y0, z0);
        double v010 = hash(x0, y1, z0);
        double v110 = hash(x1, y1, z0);
        double v001 = hash(x0, y0, z1);
        double v101 = hash(x1, y0, z1);
        double v011 = hash(x0, y1, z1);
        double v111 = hash(x1, y1, z1);

        double x00 = lerp(v000, v100, u);
        double x10 = lerp(v010, v110, u);
        double x01 = lerp(v001, v101, u);
        double x11 = lerp(v011, v111, u);

        double y0Blend = lerp(x00, x10, v);
        double y1Blend = lerp(x01, x11, v);
        return lerp(y0Blend, y1Blend, w);
    }

    private double hash(int x, int y, int z) {
        long mixed = seed;
        mixed ^= 0x9E3779B97F4A7C15L * x;
        mixed = Long.rotateLeft(mixed, 17);
        mixed ^= 0xC2B2AE3D27D4EB4FL * y;
        mixed = Long.rotateLeft(mixed, 19);
        mixed ^= 0x165667B19E3779F9L * z;
        mixed ^= mixed >>> 33;
        mixed *= 0xff51afd7ed558ccdl;
        mixed ^= mixed >>> 33;
        mixed *= 0xc4ceb9fe1a85ec53l;
        mixed ^= mixed >>> 33;
        return ((mixed >>> 11) * 0x1.0p-53) * 2.0 - 1.0;
    }

    private static int fastFloor(double value) {
        int floor = (int) value;
        return value < floor ? floor - 1 : floor;
    }

    private static double fade(double value) {
        return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
