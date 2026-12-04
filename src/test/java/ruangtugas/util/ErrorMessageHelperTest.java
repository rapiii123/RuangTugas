package ruangtugas.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.ConnectException;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class ErrorMessageHelperTest {

    @Test
    void menerjemahkanErrorKoneksiMenjadiPesanRamah() {
        RuntimeException ex = new RuntimeException(
            "Communications link failure",
            new ConnectException("Connection refused: connect")
        );
        String msg = ErrorMessageHelper.formatStartupError(ex);
        assertTrue(msg.contains("XAMPP"));
        assertTrue(msg.contains("MySQL"));
    }

    @Test
    void menerjemahkanErrorSqlDanIoDenganJelas() {
        String dbMsg = ErrorMessageHelper.toUserMessage(
            "Gagal menyimpan",
            new SQLException("Access denied for user 'root'@'localhost'")
        );
        assertTrue(dbMsg.contains("Username atau password"));

        String ioMsg = ErrorMessageHelper.toUserMessage(
            "Gagal menulis PDF",
            new IOException("Access is denied")
        );
        assertTrue(ioMsg.contains("folder tujuan"));
    }
}
