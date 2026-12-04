package ruangtugas.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Pengelola pencatatan log aplikasi ke folder AppData pengguna
 * untuk kebutuhan debugging tanpa menampilkan stack trace ke pengguna.
 */
public final class AppLogger {

    private static final Logger LOGGER = Logger.getLogger("RuangTugas");
    private static volatile boolean initialized = false;

    private AppLogger() {
    }

    private static synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        initialized = true;
        LOGGER.setLevel(Level.INFO);

        try {
            Path logDir = AppPaths.getLogDirectory();
            Files.createDirectories(logDir);
            Path logFile = logDir.resolve("ruangtugas.log");

            FileHandler fileHandler = new FileHandler(logFile.toString(), 1_048_576, 3, true);
            fileHandler.setEncoding("UTF-8");
            fileHandler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fileHandler);
        } catch (IOException | SecurityException ex) {
            LOGGER.log(Level.WARNING, "Tidak dapat membuat file log, log hanya dicatat ke konsol.", ex);
        }
    }

    public static void info(String message) {
        ensureInitialized();
        LOGGER.log(Level.INFO, message);
    }

    public static void warn(String message, Throwable throwable) {
        ensureInitialized();
        LOGGER.log(Level.WARNING, message, throwable);
    }

    public static void error(String message, Throwable throwable) {
        ensureInitialized();
        LOGGER.log(Level.SEVERE, message, throwable);
    }
}
