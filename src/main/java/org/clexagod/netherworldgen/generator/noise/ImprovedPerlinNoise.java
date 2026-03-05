package org.clexagod.netherworldgen.generator.noise;

import java.util.Random;

public final class ImprovedPerlinNoise {
    private final int[] permutation = new int[512];

    public ImprovedPerlinNoise(long seed) {
        int[] source = new int[256];
        for (int i = 0; i < source.length; i++) {
            source[i] = i;
        }

        var random = new Random(seed);
        for (int i = source.length - 1; i > 0; i--) {
            int swapIndex = random.nextInt(i + 1);
            int swap = source[i];
            source[i] = source[swapIndex];
            source[swapIndex] = swap;
        }

        for (int i = 0; i < permutation.length; i++) {
            permutation[i] = source[i & 255];
        }
    }

    public double sample2D(double x, double z) {
        return sample(x, 0.0, z);
    }

    public double sample(double x, double y, double z) {
        int floorX = fastFloor(x);
        int floorY = fastFloor(y);
        int floorZ = fastFloor(z);

        int unitX = floorX & 255;
        int unitY = floorY & 255;
        int unitZ = floorZ & 255;

        double localX = x - floorX;
        double localY = y - floorY;
        double localZ = z - floorZ;

        double u = fade(localX);
        double v = fade(localY);
        double w = fade(localZ);

        int a = permutation[unitX] + unitY;
        int aa = permutation[a] + unitZ;
        int ab = permutation[a + 1] + unitZ;
        int b = permutation[unitX + 1] + unitY;
        int ba = permutation[b] + unitZ;
        int bb = permutation[b + 1] + unitZ;

        return lerp(w,
                lerp(v,
                        lerp(u, grad(permutation[aa], localX, localY, localZ), grad(permutation[ba], localX - 1.0, localY, localZ)),
                        lerp(u, grad(permutation[ab], localX, localY - 1.0, localZ), grad(permutation[bb], localX - 1.0, localY - 1.0, localZ))
                ),
                lerp(v,
                        lerp(u, grad(permutation[aa + 1], localX, localY, localZ - 1.0), grad(permutation[ba + 1], localX - 1.0, localY, localZ - 1.0)),
                        lerp(u, grad(permutation[ab + 1], localX, localY - 1.0, localZ - 1.0), grad(permutation[bb + 1], localX - 1.0, localY - 1.0, localZ - 1.0))
                )
        );
    }

    private static int fastFloor(double value) {
        int floor = (int) value;
        return value < floor ? floor - 1 : floor;
    }

    private static double fade(double value) {
        return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }

    private static double grad(int hash, double x, double y, double z) {
        int gradient = hash & 15;
        double u = gradient < 8 ? x : y;
        double v = gradient < 4 ? y : (gradient == 12 || gradient == 14 ? x : z);
        return ((gradient & 1) == 0 ? u : -u) + ((gradient & 2) == 0 ? v : -v);
    }
}
