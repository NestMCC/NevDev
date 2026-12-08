package com.nestmc.nevtimasion;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Menyimpan nilai asli opsi selama tweak aktif. Bila game tertutup atau crash saat opsi
 * masih diturunkan, nilai asli dipulihkan pada peluncuran berikutnya.
 */
final class StateFile {
    private StateFile() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("nevtimasion-state.properties");
    }

    static void save(Properties props) {
        try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            props.store(w, "Nevtimasion: nilai asli opsi video (dipulihkan otomatis)");
        } catch (IOException e) {
            Nevtimasion.LOGGER.warn("Could not write state file", e);
        }
    }

    static Properties load() {
        Path file = file();
        if (!Files.isRegularFile(file)) {
            return null;
        }
        Properties props = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(r);
            return props;
        } catch (IOException e) {
            Nevtimasion.LOGGER.warn("Could not read state file", e);
            return null;
        }
    }

    static void delete() {
        try {
            Files.deleteIfExists(file());
        } catch (IOException ignored) {
        }
    }
}
