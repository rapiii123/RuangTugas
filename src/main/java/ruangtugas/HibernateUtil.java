package ruangtugas;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import ruangtugas.util.AppLogger;
import ruangtugas.util.AppPaths;

/**
 * Pengelola SessionFactory Hibernate dengan pembacaan konfigurasi database terpisah
 * serta inisialisasi database otomatis agar siap berjalan pada database kosong.
 */
public class HibernateUtil {

    private static final String DEFAULT_CONFIG_RESOURCE = "database.properties";
    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            sessionFactory = buildSessionFactory();
        }
        return sessionFactory;
    }

    public static Properties loadDatabaseProperties() {
        Properties props = new Properties();

        try (InputStream stream = HibernateUtil.class.getClassLoader().getResourceAsStream(DEFAULT_CONFIG_RESOURCE)) {
            if (stream != null) {
                props.load(stream);
            }
        } catch (IOException ex) {
            AppLogger.warn("Gagal membaca konfigurasi default database.properties dari classpath.", ex);
        }

        Path localConfig = AppPaths.resolveReadableConfigFile();
        if (localConfig != null) {
            try (InputStream localStream = Files.newInputStream(localConfig)) {
                props.load(localStream);
                AppLogger.info("Memuat konfigurasi database lokal dari " + localConfig);
            } catch (IOException ex) {
                AppLogger.warn("Gagal membaca konfigurasi lokal dari " + localConfig, ex);
            }
        }

        return props;
    }

    public static void saveUserDatabaseProperties(Properties props) throws IOException {
        Path userConfig = AppPaths.getUserConfigFile();
        Files.createDirectories(userConfig.getParent());
        try (OutputStream out = Files.newOutputStream(userConfig)) {
            props.store(out, "Konfigurasi koneksi MySQL RuangTugas");
        }
        AppLogger.info("Konfigurasi database pengguna disimpan ke " + userConfig);
    }

    public static void testConnection(Properties dbProps) throws SQLException {
        String host = dbProps.getProperty("db.host", "localhost").trim();
        String port = dbProps.getProperty("db.port", "3306").trim();
        String dbName = dbProps.getProperty("db.name", "ruangtugas").trim();
        String username = dbProps.getProperty("db.username", "root").trim();
        String password = dbProps.getProperty("db.password", "");
        String params = dbProps.getProperty(
            "db.params",
            "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta"
        ).trim();

        validateDbName(dbName);
        String serverUrl = buildJdbcUrl(host, port, "", params);
        try (
            Connection connection = DriverManager.getConnection(serverUrl, username, password);
            Statement statement = connection.createStatement()
        ) {
            statement.execute("SELECT 1");
        }
    }

    private static SessionFactory buildSessionFactory() {
        Properties dbProps = loadDatabaseProperties();

        String host = dbProps.getProperty("db.host", "localhost").trim();
        String port = dbProps.getProperty("db.port", "3306").trim();
        String dbName = dbProps.getProperty("db.name", "ruangtugas").trim();
        String username = dbProps.getProperty("db.username", "root").trim();
        String password = dbProps.getProperty("db.password", "");
        String params = dbProps.getProperty(
            "db.params",
            "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta"
        ).trim();

        validateDbName(dbName);
        ensureDatabaseExists(host, port, dbName, username, password, params);

        String jdbcUrl = buildJdbcUrl(host, port, dbName, params);

        try {
            Configuration configuration = new Configuration().configure("hibernate.cfg.xml");
            configuration.setProperty("hibernate.connection.url", jdbcUrl);
            configuration.setProperty("hibernate.connection.username", username);
            configuration.setProperty("hibernate.connection.password", password);
            configuration.setProperty(
                "hibernate.show_sql",
                dbProps.getProperty("hibernate.show_sql", "false").trim()
            );
            configuration.setProperty(
                "hibernate.format_sql",
                dbProps.getProperty("hibernate.format_sql", "false").trim()
            );
            configuration.setProperty(
                "hibernate.hbm2ddl.auto",
                dbProps.getProperty("hibernate.hbm2ddl.auto", "update").trim()
            );

            SessionFactory factory = configuration.buildSessionFactory();
            AppLogger.info("SessionFactory Hibernate berhasil diinisialisasi untuk database '" + dbName + "'.");
            return factory;
        } catch (RuntimeException ex) {
            AppLogger.error("Gagal membangun SessionFactory Hibernate.", ex);
            throw ex;
        }
    }

    private static void validateDbName(String dbName) {
        if (dbName == null || !dbName.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalArgumentException(
                "Nama database tidak valid: hanya huruf, angka, dan garis bawah yang diizinkan."
            );
        }
    }

    private static void ensureDatabaseExists(
        String host,
        String port,
        String dbName,
        String username,
        String password,
        String params
    ) {
        String serverUrl = buildJdbcUrl(host, port, "", params);
        String sql = "CREATE DATABASE IF NOT EXISTS `" + dbName
            + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci";

        try (
            Connection connection = DriverManager.getConnection(serverUrl, username, password);
            Statement statement = connection.createStatement()
        ) {
            statement.executeUpdate(sql);
        } catch (SQLException ex) {
            AppLogger.error("Gagal memeriksa atau membuat database '" + dbName + "'.", ex);
            throw new IllegalStateException("Gagal mengakses server database MySQL.", ex);
        }
    }

    private static String buildJdbcUrl(String host, String port, String dbName, String params) {
        StringBuilder url = new StringBuilder("jdbc:mysql://")
            .append(host)
            .append(":")
            .append(port)
            .append("/");
        if (dbName != null && !dbName.isEmpty()) {
            url.append(dbName);
        }
        if (params != null && !params.isEmpty()) {
            url.append("?").append(params);
        }
        return url.toString();
    }

    public static synchronized void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            AppLogger.info("SessionFactory Hibernate telah ditutup.");
        }
        sessionFactory = null;
    }
}
