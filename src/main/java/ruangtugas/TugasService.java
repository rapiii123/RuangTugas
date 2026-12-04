package ruangtugas;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import ruangtugas.util.AppLogger;

@Repository
public class TugasService {

    private static final int MAX_NAMA_LENGTH = 100;
    private static final int MAX_MATKUL_LENGTH = 100;
    private static final int MAX_STATUS_LENGTH = 30;

    private final SessionFactory sessionFactory;

    // Constructor Injection
    public TugasService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    // Menambahkan tugas
    public void simpanTugas(Tugas tugas) {
        if (tugas == null) {
            throw new IllegalArgumentException("Data tugas tidak boleh kosong.");
        }

        String nama = validasiTeks(tugas.getNamaTugas(), "Nama tugas", MAX_NAMA_LENGTH);
        String matkul = validasiTeks(tugas.getMataKuliah(), "Mata kuliah", MAX_MATKUL_LENGTH);
        String status = validasiTeks(tugas.getStatus(), "Status tugas", MAX_STATUS_LENGTH);
        if (tugas.getDeadline() == null) {
            throw new IllegalArgumentException("Deadline tugas harus diisi.");
        }

        tugas.setNamaTugas(nama);
        tugas.setMataKuliah(matkul);
        tugas.setStatus(status);

        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(tugas);
            transaction.commit();
        } catch (RuntimeException ex) {
            rollbackSilently(transaction);
            AppLogger.error("Gagal menyimpan tugas ke database.", ex);
            throw ex;
        }
    }

    // Mengambil seluruh daftar tugas
    public List<Tugas> ambilSemuaTugas() {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            session.setDefaultReadOnly(true);
            transaction = session.beginTransaction();
            List<Tugas> hasil = session.createQuery(
                "FROM Tugas ORDER BY id DESC",
                Tugas.class
            ).getResultList();
            transaction.commit();
            return hasil;
        } catch (RuntimeException ex) {
            rollbackSilently(transaction);
            AppLogger.error("Gagal mengambil daftar tugas dari database.", ex);
            throw ex;
        }
    }

    // Memperbarui detail tugas secara penuh
    public void perbaruiTugas(int id, String namaTugas, String mataKuliah, LocalDate deadline, String status) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID tugas tidak valid.");
        }
        String namaValid = validasiTeks(namaTugas, "Nama tugas", MAX_NAMA_LENGTH);
        String matkulValid = validasiTeks(mataKuliah, "Mata kuliah", MAX_MATKUL_LENGTH);
        String statusValid = validasiTeks(status, "Status tugas", MAX_STATUS_LENGTH);
        if (deadline == null) {
            throw new IllegalArgumentException("Deadline tugas harus diisi.");
        }

        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Tugas tugas = session.get(Tugas.class, id);
            if (tugas == null) {
                throw new IllegalArgumentException("Tugas tidak ditemukan atau sudah dihapus.");
            }
            tugas.setNamaTugas(namaValid);
            tugas.setMataKuliah(matkulValid);
            tugas.setDeadline(deadline);
            tugas.setStatus(statusValid);
            transaction.commit();
        } catch (RuntimeException ex) {
            rollbackSilently(transaction);
            if (!(ex instanceof IllegalArgumentException)) {
                AppLogger.error("Gagal memperbarui tugas dengan ID " + id, ex);
            }
            throw ex;
        }
    }

    // Memperbarui status tugas berdasarkan ID.
    public void ubahStatusTugas(int id, String status) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID tugas tidak valid.");
        }
        String statusValid = validasiTeks(status, "Status tugas", MAX_STATUS_LENGTH);

        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Tugas tugas = session.get(Tugas.class, id);
            if (tugas == null) {
                throw new IllegalArgumentException("Tugas tidak ditemukan atau sudah dihapus.");
            }

            tugas.setStatus(statusValid);
            transaction.commit();
        } catch (RuntimeException ex) {
            rollbackSilently(transaction);
            if (!(ex instanceof IllegalArgumentException)) {
                AppLogger.error("Gagal memperbarui status tugas dengan ID " + id, ex);
            }
            throw ex;
        }
    }

    // Menghapus tugas berdasarkan ID
    public void hapusTugas(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID tugas tidak valid.");
        }

        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Tugas tugas = session.get(Tugas.class, id);
            if (tugas == null) {
                throw new IllegalArgumentException("Tugas tidak ditemukan atau sudah dihapus.");
            }
            session.remove(tugas);
            transaction.commit();
        } catch (RuntimeException ex) {
            rollbackSilently(transaction);
            if (!(ex instanceof IllegalArgumentException)) {
                AppLogger.error("Gagal menghapus tugas dengan ID " + id, ex);
            }
            throw ex;
        }
    }

    private String validasiTeks(String nilai, String namaField, int maxLength) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " harus diisi.");
        }
        String trimmed = nilai.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(
                namaField + " maksimal " + maxLength + " karakter."
            );
        }
        return trimmed;
    }

    private void rollbackSilently(Transaction transaction) {
        if (transaction != null && transaction.isActive()) {
            try {
                transaction.rollback();
            } catch (RuntimeException rollbackEx) {
                AppLogger.warn("Gagal melakukan rollback transaksi Hibernate.", rollbackEx);
            }
        }
    }
}
