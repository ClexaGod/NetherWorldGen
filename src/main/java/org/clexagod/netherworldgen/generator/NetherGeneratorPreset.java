package org.clexagod.netherworldgen.generator;

import java.util.Locale;

public record NetherGeneratorPreset(
        long seed,
        int lavaLevel,
        boolean modernBiomes,
        boolean generateGlowstone,
        boolean generateFire,
        boolean generateQuartz,
        boolean generateGold,
        boolean generateAncientDebris,
        boolean generateFungi,
        boolean generateBiomeDecorations
) {
    private static final String PRESET_ENTRY_SEPARATOR = "[,;]";
    private static final int MIN_LAVA_LEVEL = 0;
    private static final int MAX_LAVA_LEVEL = 63;

    public static final int DEFAULT_LAVA_LEVEL = 31;

    public static NetherGeneratorPreset from(String preset) {
        long seed = 0L;
        int lavaLevel = DEFAULT_LAVA_LEVEL;
        boolean modernBiomes = true;
        boolean generateGlowstone = true;
        boolean generateFire = true;
        boolean generateQuartz = true;
        boolean generateGold = true;
        boolean generateAncientDebris = true;
        boolean generateFungi = true;
        boolean generateBiomeDecorations = true;

        if (preset != null && !preset.isBlank()) {
            for (var entry : preset.split(PRESET_ENTRY_SEPARATOR)) {
                var parts = splitKeyValue(entry);
                if (parts == null) {
                    continue;
                }

                var key = parts[0];
                var value = parts[1];
                try {
                    switch (key) {
                        case "seed" -> seed = Long.parseLong(value);
                        case "lava-level", "lava_level", "lavalevel" -> lavaLevel = Integer.parseInt(value);
                        case "modern-biomes", "modern_biomes", "modernbiomes" -> modernBiomes = Boolean.parseBoolean(value);
                        case "glowstone" -> generateGlowstone = Boolean.parseBoolean(value);
                        case "fire" -> generateFire = Boolean.parseBoolean(value);
                        case "quartz" -> generateQuartz = Boolean.parseBoolean(value);
                        case "gold" -> generateGold = Boolean.parseBoolean(value);
                        case "ancient-debris", "ancient_debris", "ancientdebris" -> generateAncientDebris = Boolean.parseBoolean(value);
                        case "fungi" -> generateFungi = Boolean.parseBoolean(value);
                        case "biome-decorations", "biome_decorations", "biomedecorations", "decorations" -> {
                            generateBiomeDecorations = Boolean.parseBoolean(value);
                        }
                        default -> {
                        }
                    }
                } catch (NumberFormatException ignored) {
                    // Malformed values fall back to defaults.
                }
            }
        }

        lavaLevel = clampLavaLevel(lavaLevel);
        return new NetherGeneratorPreset(
                seed,
                lavaLevel,
                modernBiomes,
                generateGlowstone,
                generateFire,
                generateQuartz,
                generateGold,
                generateAncientDebris,
                generateFungi,
                generateBiomeDecorations
        );
    }

    public String toPresetString() {
        return "seed=" + seed +
               ";lava-level=" + lavaLevel +
               ";modern-biomes=" + modernBiomes +
               ";glowstone=" + generateGlowstone +
               ";fire=" + generateFire +
               ";quartz=" + generateQuartz +
               ";gold=" + generateGold +
               ";ancient-debris=" + generateAncientDebris +
               ";fungi=" + generateFungi +
               ";biome-decorations=" + generateBiomeDecorations;
    }

    private static String[] splitKeyValue(String entry) {
        var parts = entry.split("=", 2);
        if (parts.length != 2) {
            return null;
        }

        return new String[]{
                parts[0].trim().toLowerCase(Locale.ROOT),
                parts[1].trim()
        };
    }

    private static int clampLavaLevel(int lavaLevel) {
        return Math.max(MIN_LAVA_LEVEL, Math.min(MAX_LAVA_LEVEL, lavaLevel));
    }
}
