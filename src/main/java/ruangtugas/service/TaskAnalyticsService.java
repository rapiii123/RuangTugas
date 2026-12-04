package ruangtugas.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ruangtugas.Tugas;

/**
 * Menyediakan perhitungan statistik dashboard, pencarian/filter/pengurutan daftar tugas,
 * kalender deadline, dan deteksi notifikasi tenggat waktu secara murni (tanpa I/O).
 */
public final class TaskAnalyticsService {

    public static final String STATUS_BELUM = "Belum Dikerjakan";
    public static final String STATUS_PROSES = "Sedang Dikerjakan";
    public static final String STATUS_SELESAI = "Selesai";

    public enum DeadlineFilter {
        SEMUA,
        HARI_INI,
        TUJUH_HARI,
        TERLEWAT
    }

    public enum SortOption {
        DEADLINE_TERDEKAT,
        TERBARU,
        NAMA_ASC
    }

    public enum DeadlineUrgency {
        SELESAI,
        TERLEWAT,
        HARI_INI,
        MENDEKATI,
        AMAN
    }

    public record DashboardSummary(
        int total,
        int belumDikerjakan,
        int sedangDikerjakan,
        int selesai,
        int terlewat,
        int mendekatiDeadline,
        int persentaseSelesai,
        List<Tugas> tugasPrioritas,
        Map<String, Integer> jumlahPerMatkul
    ) {
    }

    public record DeadlineAlertSummary(
        List<Tugas> terlewat,
        List<Tugas> hariIni,
        List<Tugas> mendekati
    ) {
        public int totalPenting() {
            return terlewat.size() + hariIni.size() + mendekati.size();
        }

        public boolean hasAlerts() {
            return totalPenting() > 0;
        }
    }

    private TaskAnalyticsService() {
    }

    public static boolean isSelesai(Tugas tugas) {
        return tugas != null && STATUS_SELESAI.equalsIgnoreCase(tugas.getStatus());
    }

    public static DeadlineUrgency evaluasiUrgensi(Tugas tugas, LocalDate today) {
        if (isSelesai(tugas)) {
            return DeadlineUrgency.SELESAI;
        }
        if (tugas == null || tugas.getDeadline() == null) {
            return DeadlineUrgency.AMAN;
        }
        long selisihHari = ChronoUnit.DAYS.between(today, tugas.getDeadline());
        if (selisihHari < 0) {
            return DeadlineUrgency.TERLEWAT;
        }
        if (selisihHari == 0) {
            return DeadlineUrgency.HARI_INI;
        }
        if (selisihHari <= 3) {
            return DeadlineUrgency.MENDEKATI;
        }
        return DeadlineUrgency.AMAN;
    }

    public static String formatBadgeDeadline(Tugas tugas, LocalDate today) {
        if (isSelesai(tugas)) {
            return "Selesai";
        }
        if (tugas == null || tugas.getDeadline() == null) {
            return "-";
        }
        long selisihHari = ChronoUnit.DAYS.between(today, tugas.getDeadline());
        if (selisihHari < 0) {
            return "Terlewat " + Math.abs(selisihHari) + " hari";
        }
        if (selisihHari == 0) {
            return "Deadline hari ini";
        }
        if (selisihHari == 1) {
            return "Besok";
        }
        if (selisihHari <= 3) {
            return selisihHari + " hari lagi";
        }
        return selisihHari + " hari lagi";
    }

    public static DashboardSummary hitungRingkasan(List<Tugas> daftarTugas, LocalDate today) {
        int total = daftarTugas.size();
        int belum = 0;
        int proses = 0;
        int selesai = 0;
        int terlewat = 0;
        int mendekati = 0;
        Map<String, Integer> perMatkul = new LinkedHashMap<>();
        List<Tugas> aktif = new ArrayList<>();

        for (Tugas tugas : daftarTugas) {
            if (tugas == null) {
                continue;
            }
            String status = tugas.getStatus() == null ? "" : tugas.getStatus().trim();
            if (STATUS_SELESAI.equalsIgnoreCase(status)) {
                selesai++;
            } else if (STATUS_PROSES.equalsIgnoreCase(status)) {
                proses++;
                aktif.add(tugas);
            } else {
                belum++;
                aktif.add(tugas);
            }

            DeadlineUrgency urgency = evaluasiUrgensi(tugas, today);
            if (urgency == DeadlineUrgency.TERLEWAT) {
                terlewat++;
            } else if (urgency == DeadlineUrgency.HARI_INI || urgency == DeadlineUrgency.MENDEKATI) {
                mendekati++;
            }

            if (!STATUS_SELESAI.equalsIgnoreCase(status)) {
                String matkul = tugas.getMataKuliah() == null || tugas.getMataKuliah().isBlank()
                    ? "Lainnya"
                    : tugas.getMataKuliah().trim();
                perMatkul.merge(matkul, 1, Integer::sum);
            }
        }

        aktif.sort(
            Comparator.comparing(
                Tugas::getDeadline,
                Comparator.nullsLast(Comparator.naturalOrder())
            ).thenComparingInt(Tugas::getId)
        );

        List<Tugas> prioritas = aktif.size() > 5 ? new ArrayList<>(aktif.subList(0, 5)) : aktif;
        int persentase = total == 0 ? 0 : (int) Math.round((selesai * 100.0) / total);

        return new DashboardSummary(
            total,
            belum,
            proses,
            selesai,
            terlewat,
            mendekati,
            persentase,
            prioritas,
            perMatkul
        );
    }

    public static List<Tugas> filterDanUrutkan(
        List<Tugas> daftarTugas,
        String kataKunci,
        String statusFilter,
        DeadlineFilter deadlineFilter,
        SortOption sortOption,
        LocalDate today
    ) {
        String query = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        List<Tugas> hasil = new ArrayList<>();

        for (Tugas tugas : daftarTugas) {
            if (tugas == null) {
                continue;
            }
            if (!query.isEmpty()) {
                String nama = tugas.getNamaTugas() == null ? "" : tugas.getNamaTugas().toLowerCase(Locale.ROOT);
                String matkul = tugas.getMataKuliah() == null ? "" : tugas.getMataKuliah().toLowerCase(Locale.ROOT);
                if (!nama.contains(query) && !matkul.contains(query)) {
                    continue;
                }
            }

            if (statusFilter != null && !"Semua Status".equalsIgnoreCase(statusFilter)) {
                if (!statusFilter.equalsIgnoreCase(tugas.getStatus())) {
                    continue;
                }
            }

            if (deadlineFilter != null && deadlineFilter != DeadlineFilter.SEMUA) {
                LocalDate deadline = tugas.getDeadline();
                if (deadline == null) {
                    continue;
                }
                if (deadlineFilter == DeadlineFilter.HARI_INI && !deadline.equals(today)) {
                    continue;
                }
                if (deadlineFilter == DeadlineFilter.TUJUH_HARI) {
                    if (deadline.isBefore(today) || deadline.isAfter(today.plusDays(7))) {
                        continue;
                    }
                }
                if (deadlineFilter == DeadlineFilter.TERLEWAT) {
                    if (!deadline.isBefore(today) || isSelesai(tugas)) {
                        continue;
                    }
                }
            }

            hasil.add(tugas);
        }

        if (sortOption == SortOption.DEADLINE_TERDEKAT) {
            hasil.sort(
                Comparator.comparing((Tugas t) -> isSelesai(t))
                    .thenComparing(Tugas::getDeadline, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Comparator.comparingInt(Tugas::getId).reversed())
            );
        } else if (sortOption == SortOption.NAMA_ASC) {
            hasil.sort(
                Comparator.comparing(
                    t -> t.getNamaTugas() == null ? "" : t.getNamaTugas().toLowerCase(Locale.ROOT)
                )
            );
        } else {
            hasil.sort(Comparator.comparingInt(Tugas::getId).reversed());
        }

        return hasil;
    }

    public static DeadlineAlertSummary kumpulkanNotifikasi(List<Tugas> daftarTugas, LocalDate today) {
        List<Tugas> terlewat = new ArrayList<>();
        List<Tugas> hariIni = new ArrayList<>();
        List<Tugas> mendekati = new ArrayList<>();

        List<Tugas> terurut = new ArrayList<>(daftarTugas);
        terurut.sort(
            Comparator.comparing(Tugas::getDeadline, Comparator.nullsLast(Comparator.naturalOrder()))
        );

        for (Tugas tugas : terurut) {
            DeadlineUrgency urgency = evaluasiUrgensi(tugas, today);
            if (urgency == DeadlineUrgency.TERLEWAT) {
                terlewat.add(tugas);
            } else if (urgency == DeadlineUrgency.HARI_INI) {
                hariIni.add(tugas);
            } else if (urgency == DeadlineUrgency.MENDEKATI) {
                mendekati.add(tugas);
            }
        }

        return new DeadlineAlertSummary(terlewat, hariIni, mendekati);
    }

    public static List<Tugas> tugasPadaTanggal(List<Tugas> daftarTugas, LocalDate tanggal) {
        List<Tugas> hasil = new ArrayList<>();
        for (Tugas tugas : daftarTugas) {
            if (tugas != null && tanggal.equals(tugas.getDeadline())) {
                hasil.add(tugas);
            }
        }
        hasil.sort(Comparator.comparing((Tugas t) -> isSelesai(t)).thenComparingInt(Tugas::getId));
        return hasil;
    }
}
