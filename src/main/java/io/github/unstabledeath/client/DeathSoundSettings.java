package io.github.unstabledeath.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public record DeathSoundSettings(boolean proximitySound, int volume) {
    private static final Logger LOGGER = LoggerFactory.getLogger("Unstable Death");
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("unstable_death.properties");
    private static final DeathSoundSettings DEFAULT = new DeathSoundSettings(false, 100);
    private static DeathSoundSettings current = load();

    public DeathSoundSettings {
        volume = Math.clamp(volume, 0, 100);
    }

    public static DeathSoundSettings get() {
        return current;
    }

    static void save(DeathSoundSettings settings) {
        if (settings.equals(current)) {
            return;
        }

        current = settings;
        try {
            Files.createDirectories(PATH.getParent());
            Path temporary = Files.createTempFile(PATH.getParent(), "unstable_death", ".tmp");
            try {
                Files.writeString(temporary, "proximitySound=" + settings.proximitySound()
                    + "\nvolume=" + settings.volume() + "\n");
                Files.move(temporary, PATH, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException exception) {
            LOGGER.warn("Could not save Unstable Death settings", exception);
        }
    }

    private static DeathSoundSettings load() {
        var properties = new Properties();
        try (var reader = Files.newBufferedReader(PATH)) {
            properties.load(reader);
            return new DeathSoundSettings(
                Boolean.parseBoolean(properties.getProperty("proximitySound", "false")),
                Integer.parseInt(properties.getProperty("volume", "100"))
            );
        } catch (NoSuchFileException exception) {
            return DEFAULT;
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.warn("Could not read Unstable Death settings", exception);
            return DEFAULT;
        }
    }
}
