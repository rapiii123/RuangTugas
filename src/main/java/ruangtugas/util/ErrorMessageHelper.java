package ruangtugas.util;

import java.io.IOException;
import java.net.ConnectException;
import java.sql.SQLException;
import java.util.Locale;

/**
 * Mengubah exception teknis menjadi pesan kesalahan yang mudah dipahami pengguna.
 */
public final class ErrorMessageHelper {

    private ErrorMessageHelper() {
    }

    public static String toUserMessage(String konteks, Throwable throwable) {
        if (throwable == null) {
            return konteks + ".";
        }

        if (throwable instanceof IllegalArgumentException) {
            return throwable.getMessage();
        }

        String penyebabKoneksi = deteksiMasalahDatabase(throwable);
        if (penyebabKoneksi != null) {
            return konteks + "\n\n" + penyebabKoneksi;
        }

        if (containsCause(throwable, IOException.class)) {
            return konteks
                + "\n\nPastikan folder tujuan dapat diakses dan file tidak sedang dibuka oleh aplikasi lain.";
        }

        return konteks
            + "\n\nSilakan coba lagi. Detail teknis telah dicatat di:\n"
            + AppPaths.getLogDirectory().resolve("ruangtugas.log");
    }

    public static String formatStartupError(Throwable throwable) {
        String masalahDb = deteksiMasalahDatabase(throwable);
        if (masalahDb != null) {
            return "Aplikasi belum dapat terhubung ke database.\n\n" + masalahDb;
        }
        return "Aplikasi gagal dijalankan.\n\nPeriksa konfigurasi aplikasi atau lihat detail log di:\n"
            + AppPaths.getLogDirectory().resolve("ruangtugas.log");
    }

    private static String deteksiMasalahDatabase(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            String className = current.getClass().getName().toLowerCase(Locale.ROOT);
            String msg = current.getMessage() == null
                ? ""
                : current.getMessage().toLowerCase(Locale.ROOT);

            if (current instanceof ConnectException
                    || className.contains("communicationsexception")
                    || msg.contains("communications link failure")
                    || msg.contains("connection refused")) {
                return "Server MySQL tidak merespons.\n"
                    + "Pastikan layanan MySQL pada XAMPP sudah aktif (Start) dan berjalan di port yang sesuai.";
            }

            if (msg.contains("unknown database")) {
                return "Database RuangTugas belum tersedia atau gagal dibuat otomatis.\n"
                    + "Periksa nama database pada Pengaturan Koneksi Database.";
            }

            if (msg.contains("access denied for user")) {
                return "Username atau password database MySQL tidak sesuai.\n"
                    + "Periksa pengaturan koneksi database Anda.";
            }

            if (msg.contains("doesn't exist") || msg.contains("missing table")) {
                return "Tabel tugas belum tersedia di database.\n"
                    + "Pastikan skema database sudah siap atau jalankan ulang aplikasi setelah MySQL aktif.";
            }

            if (msg.contains("data truncation") || msg.contains("data too long")) {
                return "Teks yang dimasukkan melebihi batas panjang kolom database (maksimal 100 karakter).";
            }

            if (current instanceof SQLException) {
                return "Terjadi gangguan koneksi atau query database MySQL.\n"
                    + "Pastikan MySQL pada XAMPP aktif dan konfigurasi koneksi benar.";
            }

            current = current.getCause();
        }
        return null;
    }

    private static boolean containsCause(Throwable throwable, Class<? extends Throwable> targetType) {
        Throwable current = throwable;
        while (current != null) {
            if (targetType.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
