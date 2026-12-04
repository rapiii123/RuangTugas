package ruangtugas.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Menentukan lokasi direktori data pengguna (log dan konfigurasi lokal)
 * yang selalu dapat ditulisi saat aplikasi berjalan dari folder instalasi Windows.
 */
public final class AppPaths {

    private static final String APP_DIR_NAME = "RuangTugas";

    private AppPaths() {
    }

    public static Path getAppDataDirectory() {
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.isBlank()) {
            return Paths.get(localAppData, APP_DIR_NAME);
        }
        String userHome = System.getProperty("user.home", ".");
        return Paths.get(userHome, "." + APP_DIR_NAME.toLowerCase());
    }

    public static Path getLogDirectory() {
        return getAppDataDirectory().resolve("logs");
    }

    public static Path getUserConfigFile() {
        return getAppDataDirectory().resolve("config").resolve("database.properties");
    }

    /**
     * Mengembalikan file konfigurasi lokal yang ada:
     * prioritas di folder instalasi/dev (config/database.properties) jika ada,
     * lalu di folder AppData pengguna (%LOCALAPPDATA%/RuangTugas/config/database.properties).
     */
    public static Path resolveReadableConfigFile() {
        Path workingDirConfig = Paths.get("config", "database.properties");
        if (Files.isRegularFile(workingDirConfig)) {
            return workingDirConfig;
        }
        Path userConfig = getUserConfigFile();
        if (Files.isRegularFile(userConfig)) {
            return userConfig;
        }
        return null;
    }
}
