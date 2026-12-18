package dev.fweigel.sulfurcubesplus.backport;

import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public record SulfurCubeSpawnConfig(boolean enabled, int weight, int minGroup, int maxGroup) {

    public static final SulfurCubeSpawnConfig DEFAULT = new SulfurCubeSpawnConfig(true, 100, 2, 4);
    public static SulfurCubeSpawnConfig INSTANCE = DEFAULT;

    public static SulfurCubeSpawnConfig load(Path configDir) {
        Path file = configDir.resolve(SulfurCubesPlus.MOD_ID + ".properties");
        Properties properties = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                properties.load(reader);
            } catch (IOException e) {
                SulfurCubesPlus.LOGGER.warn("Could not read {}", file, e);
            }
        }
        boolean enabled = Boolean.parseBoolean(properties.getProperty("natural_spawning", String.valueOf(DEFAULT.enabled)));
        int weight = parse(properties, "spawn_weight", DEFAULT.weight, 0);
        int minGroup = parse(properties, "min_group_size", DEFAULT.minGroup, 1);
        int maxGroup = Math.max(minGroup, parse(properties, "max_group_size", DEFAULT.maxGroup, 1));
        INSTANCE = new SulfurCubeSpawnConfig(enabled && weight > 0, weight, minGroup, maxGroup);
        if (!Files.exists(file)) {
            properties.setProperty("natural_spawning", String.valueOf(enabled));
            properties.setProperty("spawn_weight", String.valueOf(weight));
            properties.setProperty("min_group_size", String.valueOf(minGroup));
            properties.setProperty("max_group_size", String.valueOf(maxGroup));
            try {
                Files.createDirectories(configDir);
                try (Writer writer = Files.newBufferedWriter(file)) {
                    properties.store(writer, "Sulfur cube spawning in Dripstone Caves");
                }
            } catch (IOException e) {
                SulfurCubesPlus.LOGGER.warn("Could not write {}", file, e);
            }
        }
        return INSTANCE;
    }

    private static int parse(Properties properties, String key, int fallback, int min) {
        try {
            return Math.max(min, Integer.parseInt(properties.getProperty(key, String.valueOf(fallback)).trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
