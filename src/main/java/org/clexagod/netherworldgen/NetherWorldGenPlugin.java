package org.clexagod.netherworldgen;

import org.allaymc.api.plugin.Plugin;
import org.allaymc.api.registry.Registries;
import org.clexagod.netherworldgen.generator.NetherWorldGeneratorFactory;

public final class NetherWorldGenPlugin extends Plugin {
    @Override
    public void onLoad() {
        Registries.WORLD_GENERATOR_FACTORIES.register(
                NetherWorldGeneratorFactory.NAME,
                new NetherWorldGeneratorFactory()
        );
        pluginLogger.info("Registered {} world generator", NetherWorldGeneratorFactory.NAME);
    }

    @Override
    public void onEnable() {
        pluginLogger.info("NetherWorldGen plugin enabled");
    }

    @Override
    public void onDisable() {
        pluginLogger.info("NetherWorldGen plugin disabled");
    }
}
