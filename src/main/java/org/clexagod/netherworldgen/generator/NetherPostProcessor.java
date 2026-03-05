package org.clexagod.netherworldgen.generator;

import org.allaymc.api.world.generator.context.PostProcessContext;
import org.allaymc.api.world.generator.function.PostProcessor;

public final class NetherPostProcessor implements PostProcessor {
    @Override
    public boolean apply(PostProcessContext postProcessContext) {
        // Reserved for final cleanup steps such as ceiling/floor passes or structure hooks.
        return true;
    }
}
