package org.clexagod.netherworldgen.generator;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import org.allaymc.api.world.biome.BiomeType;
import org.allaymc.api.world.biome.BiomeTypes;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum NetherBiome {
    HELL(BiomeTypes.HELL, 0.0, 0.0, 0.00, 0.03),
    SOUL_SAND_VALLEY(BiomeTypes.SOULSAND_VALLEY, 0.0, -0.50, -0.04, 0.03),
    CRIMSON_FOREST(BiomeTypes.CRIMSON_FOREST, 0.40, 0.0, 0.04, 0.04),
    WARPED_FOREST(BiomeTypes.WARPED_FOREST, 0.0, 0.375, 0.03, 0.04),
    BASALT_DELTAS(BiomeTypes.BASALT_DELTAS, -0.50, 0.175, 0.06, 0.08);

    private final BiomeType biomeType;
    private final double temperature;
    private final double humidity;
    private final double densityBias;
    private final double roughness;

    public double distanceSquared(double temperature, double humidity) {
        double temperatureDelta = this.temperature - temperature;
        double humidityDelta = this.humidity - humidity;
        return temperatureDelta * temperatureDelta + humidityDelta * humidityDelta;
    }

    public static NetherBiome nearest(double temperature, double humidity) {
        NetherBiome best = HELL;
        double bestDistance = Double.MAX_VALUE;

        for (var biome : values()) {
            double distance = biome.distanceSquared(temperature, humidity);
            if (distance < bestDistance) {
                best = biome;
                bestDistance = distance;
            }
        }

        return best;
    }
}
