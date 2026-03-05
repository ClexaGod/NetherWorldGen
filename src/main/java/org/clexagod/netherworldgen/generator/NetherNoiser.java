package org.clexagod.netherworldgen.generator;

import org.allaymc.api.world.generator.context.NoiseContext;
import org.allaymc.api.world.generator.function.Noiser;

public final class NetherNoiser implements Noiser {
    private final NetherTerrainGenerator terrainGenerator;

    public NetherNoiser(NetherGeneratorPreset preset) {
        this.terrainGenerator = new NetherTerrainGenerator(preset);
    }

    @Override
    public boolean apply(NoiseContext context) {
        terrainGenerator.generate(context.getCurrentChunk());
        return true;
    }
}
