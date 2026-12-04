package ruangtugas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import ruangtugas.Tugas;
import ruangtugas.service.TaskAnalyticsService.DashboardSummary;
import ruangtugas.service.TaskAnalyticsService.DeadlineAlertSummary;
import ruangtugas.service.TaskAnalyticsService.DeadlineFilter;
import ruangtugas.service.TaskAnalyticsService.DeadlineUrgency;
import ruangtugas.service.TaskAnalyticsService.SortOption;

class TaskAnalyticsServiceTest {

    private final LocalDate today = LocalDate.of(2026, 12, 4);

    private Tugas buatTugas(int id, String nama, String matkul, LocalDate deadline, String status) {
        Tugas t = new Tugas(nama, matkul, deadline, status);
        t.setId(id);
        return t;
    }

    @Test
    void hitungRingkasanMenghitungStatistikDenganBenar() {
        List<Tugas> data = List.of(
            buatTugas(1, "Laporan RPL", "RPL 2", today.minusDays(1), "Belum Dikerjakan"),
            buatTugas(2, "Kuis Basis Data", "Basis Data", today, "Sedang Dikerjakan"),
            buatTugas(3, "Makalah PBO", "PBO", today.plusDays(2), "Belum Dikerjakan"),
            buatTugas(4, "Resume Jaringan", "Jarkom", today.minusDays(3), "Selesai")
        );

        DashboardSummary summary = TaskAnalyticsService.hitungRingkasan(data, today);

        assertEquals(4, summary.total());
        assertEquals(2, summary.belumDikerjakan());
        assertEquals(1, summary.sedangDikerjakan());
        assertEquals(1, summary.selesai());
        assertEquals(1, summary.terlewat());
        assertEquals(2, summary.mendekatiDeadline());
        assertEquals(25, summary.persentaseSelesai());
        assertEquals(3, summary.tugasPrioritas().size());
        assertEquals(1, summary.tugasPrioritas().get(0).getId());
        assertEquals(1, summary.jumlahPerMatkul().get("RPL 2"));
        assertFalse(summary.jumlahPerMatkul().containsKey("Jarkom"));
    }

    @Test
    void filterDanUrutkanMenyaringPencarianStatusDanDeadline() {
        List<Tugas> data = List.of(
            buatTugas(1, "Tugas Swing", "PBO", today.plusDays(5), "Belum Dikerjakan"),
            buatTugas(2, "Audit RPL", "RPL 2", today, "Sedang Dikerjakan"),
            buatTugas(3, "Desain ERD", "Basis Data", today.minusDays(2), "Belum Dikerjakan"),
            buatTugas(4, "Unit Test RPL", "RPL 2", today.plusDays(1), "Selesai")
        );

        List<Tugas> cariRpl = TaskAnalyticsService.filterDanUrutkan(
            data,
            "rpl",
            "Semua Status",
            DeadlineFilter.SEMUA,
            SortOption.DEADLINE_TERDEKAT,
            today
        );
        assertEquals(2, cariRpl.size());
        assertEquals(2, cariRpl.get(0).getId());

        List<Tugas> terlewat = TaskAnalyticsService.filterDanUrutkan(
            data,
            "",
            "Semua Status",
            DeadlineFilter.TERLEWAT,
            SortOption.TERBARU,
            today
        );
        assertEquals(1, terlewat.size());
        assertEquals(3, terlewat.get(0).getId());

        List<Tugas> hariIni = TaskAnalyticsService.filterDanUrutkan(
            data,
            "",
            "Sedang Dikerjakan",
            DeadlineFilter.HARI_INI,
            SortOption.NAMA_ASC,
            today
        );
        assertEquals(1, hariIni.size());
        assertEquals("Audit RPL", hariIni.get(0).getNamaTugas());
    }

    @Test
    void kumpulkanNotifikasiMengabaikanTugasSelesai() {
        List<Tugas> data = List.of(
            buatTugas(1, "Terlewat", "MK1", today.minusDays(1), "Belum Dikerjakan"),
            buatTugas(2, "Hari Ini", "MK2", today, "Sedang Dikerjakan"),
            buatTugas(3, "Besok", "MK3", today.plusDays(1), "Belum Dikerjakan"),
            buatTugas(4, "Sudah Beres", "MK4", today.minusDays(2), "Selesai"),
            buatTugas(5, "Masih Lama", "MK5", today.plusDays(10), "Belum Dikerjakan")
        );

        DeadlineAlertSummary alerts = TaskAnalyticsService.kumpulkanNotifikasi(data, today);

        assertTrue(alerts.hasAlerts());
        assertEquals(1, alerts.terlewat().size());
        assertEquals(1, alerts.hariIni().size());
        assertEquals(1, alerts.mendekati().size());
        assertEquals(3, alerts.totalPenting());
        assertEquals(DeadlineUrgency.SELESAI, TaskAnalyticsService.evaluasiUrgensi(data.get(3), today));
    }

    @Test
    void tugasPadaTanggalMengembalikanDaftarSesuaiTanggal() {
        List<Tugas> data = List.of(
            buatTugas(1, "A", "MK", today, "Selesai"),
            buatTugas(2, "B", "MK", today, "Belum Dikerjakan"),
            buatTugas(3, "C", "MK", today.plusDays(1), "Belum Dikerjakan")
        );

        List<Tugas> hasil = TaskAnalyticsService.tugasPadaTanggal(data, today);
        assertEquals(2, hasil.size());
        assertEquals(2, hasil.get(0).getId());
        assertEquals(1, hasil.get(1).getId());
    }
}
