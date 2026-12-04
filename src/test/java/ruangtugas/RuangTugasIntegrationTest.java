package ruangtugas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import ruangtugas.config.SpringConfig;

class RuangTugasIntegrationTest {

    private static AnnotationConfigApplicationContext context;
    private static TugasService tugasService;
    private static JasperReportService reportService;

    @BeforeAll
    static void setupSpring() {
        context = new AnnotationConfigApplicationContext(SpringConfig.class);
        tugasService = context.getBean(TugasService.class);
        reportService = context.getBean(JasperReportService.class);
    }

    @AfterAll
    static void teardownSpring() {
        if (context != null) {
            context.close();
        }
        HibernateUtil.shutdown();
    }

    @Test
    void validasiInputMenolakDataTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> tugasService.simpanTugas(null));
        assertThrows(
            IllegalArgumentException.class,
            () -> tugasService.simpanTugas(new Tugas("   ", "RPL", LocalDate.now(), "Belum Dikerjakan"))
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> tugasService.simpanTugas(new Tugas("X".repeat(101), "RPL", LocalDate.now(), "Belum Dikerjakan"))
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> tugasService.ubahStatusTugas(0, "Selesai")
        );
    }

    @Test
    void crudTugasDanEksporPdfBerjalanDenganBenar() {
        Tugas baru = new Tugas(
            "Uji Integrasi JUnit",
            "Rekayasa Perangkat Lunak",
            LocalDate.now().plusDays(2),
            "Belum Dikerjakan"
        );

        tugasService.simpanTugas(baru);
        assertTrue(baru.getId() > 0);

        try {
            tugasService.perbaruiTugas(
                baru.getId(),
                "Uji Integrasi Diperbarui",
                "RPL 2",
                LocalDate.now().plusDays(4),
                "Sedang Dikerjakan"
            );

            List<Tugas> daftar = tugasService.ambilSemuaTugas();
            Tugas tersimpan = daftar.stream()
                .filter(t -> t.getId() == baru.getId())
                .findFirst()
                .orElse(null);

            assertNotNull(tersimpan);
            assertEquals("Uji Integrasi Diperbarui", tersimpan.getNamaTugas());
            assertEquals("Sedang Dikerjakan", tersimpan.getStatus());

            byte[] pdfBytes = reportService.generateLaporanTugas();
            assertNotNull(pdfBytes);
            assertTrue(pdfBytes.length > 500);
            assertEquals("%PDF-", new String(pdfBytes, 0, 5));
        } finally {
            tugasService.hapusTugas(baru.getId());
        }
    }
}
