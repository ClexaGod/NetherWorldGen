package org.clexagod.netherworldgen.generator;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SeedMixer {
    public long mixSeed(long seed, int x, int z, long salt) {
        long mixed = seed ^ salt;
        mixed ^= 0x9E3779B97F4A7C15L * x;
        mixed = Long.rotateLeft(mixed, 17);
        mixed ^= 0xC2B2AE3D27D4EB4FL * z;
        mixed ^= mixed >>> 33;
        mixed *= 0xff51afd7ed558ccdL;
        mixed ^= mixed >>> 33;
        mixed *= 0xc4ceb9fe1a85ec53L;
        mixed ^= mixed >>> 33;
        return mixed;
    }
}
