package org.clexagod.netherworldgen.generator;

import org.allaymc.api.world.generator.WorldGenerator;

import java.util.function.Function;

public final class NetherWorldGeneratorFactory implements Function<String, WorldGenerator> {
    public static final String NAME = "NETHER_WORLD";

    @Override
    public WorldGenerator apply(String preset) {
        var config = NetherGeneratorPreset.from(preset);
        return WorldGenerator.builder()
                .name(NAME)
                .preset(config.toPresetString())
                .noisers(new NetherNoiser(config))
                .populators(new NetherPopulator(config))
                .postProcessors(new NetherPostProcessor())
                .build();
    }
}
