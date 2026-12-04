package ruangtugas;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import ruangtugas.config.SpringConfig;
import ruangtugas.service.TaskAnalyticsService;
import ruangtugas.service.TaskAnalyticsService.DeadlineAlertSummary;
import ruangtugas.ui.DaftarTugasPanel;
import ruangtugas.ui.DashboardPanel;
import ruangtugas.ui.DatabaseConfigDialog;
import ruangtugas.ui.EditTugasDialog;
import ruangtugas.ui.KalenderDeadlinePanel;
import ruangtugas.ui.TambahTugasPanel;
import ruangtugas.ui.TentangPanel;
import ruangtugas.ui.Theme;
import ruangtugas.util.AppIconFactory;
import ruangtugas.util.AppLogger;
import ruangtugas.util.ErrorMessageHelper;
import ruangtugas.util.NotificationHelper;

public class RuangTugas extends JFrame {

    private static final String PAGE_DASHBOARD = "dashboard";
    private static final String PAGE_DAFTAR = "daftar";
    private static final String PAGE_TAMBAH = "tambah";
    private static final String PAGE_KALENDER = "kalender";
    private static final String PAGE_TENTANG = "tentang";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final JButton btnDashboard;
    private final JButton btnDaftar;
    private final JButton btnTambah;
    private final JButton btnKalender;
    private final JButton btnPengingat;
    private final JButton btnTentang;
    private JButton activeNavButton;

    private final DashboardPanel dashboardPanel;
    private final DaftarTugasPanel daftarPanel;
    private final TambahTugasPanel tambahPanel;
    private final KalenderDeadlinePanel kalenderPanel;
    private final TentangPanel tentangPanel;

    private final TugasService tugasService;
    private final JasperReportService jasperReportService;
    private final NotificationHelper notificationHelper = new NotificationHelper();

    private List<Tugas> cachedTasks = Collections.emptyList();
    private boolean busy = false;
    private volatile boolean closing = false;
    private SwingWorker<?, ?> activeWorker;
    private boolean initialNotificationShown = false;

    public RuangTugas(TugasService tugasService, JasperReportService jasperReportService) {
        this.tugasService = tugasService;
        this.jasperReportService = jasperReportService;

        setTitle("RuangTugas - Manajemen Tugas Mahasiswa");
        setIconImages(AppIconFactory.createWindowIcons());
        setSize(1160, 760);
        setMinimumSize(new Dimension(920, 640));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(232, 0));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setBorder(new EmptyBorder(26, 16, 22, 16));

        JLabel logo = new JLabel("  RT   RuangTugas");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setBorder(new EmptyBorder(0, 4, 28, 0));

        JLabel menuLabel = new JLabel("MENU");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuLabel.setForeground(new Color(148, 163, 184));
        menuLabel.setBorder(new EmptyBorder(0, 10, 10, 0));

        btnDashboard = buatTombolSidebar("  Dashboard");
        btnDaftar = buatTombolSidebar("  Daftar Tugas");
        btnTambah = buatTombolSidebar("  +   Tambah Tugas");
        btnKalender = buatTombolSidebar("  Kalender Deadline");
        btnPengingat = buatTombolSidebar("  Pengingat");
        btnTentang = buatTombolSidebar("  Tentang");

        sidebar.add(logo);
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnDashboard);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnDaftar);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnTambah);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnKalender);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnPengingat);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnTentang);
        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel(
            "<html>Teman kecil untuk<br>deadline kuliahmu.</html>"
        );
        footer.setForeground(new Color(148, 163, 184));
        footer.setFont(Theme.FONT_SMALL);
        footer.setBorder(new EmptyBorder(15, 10, 0, 0));
        sidebar.add(footer);

        dashboardPanel = new DashboardPanel(
            () -> bukaHalaman(PAGE_DAFTAR, btnDaftar, true),
            () -> bukaTambahTugas(LocalDate.now()),
            this::tampilkanDialogPengingat,
            () -> bukaHalaman(PAGE_KALENDER, btnKalender, true)
        );
        daftarPanel = new DaftarTugasPanel(
            this::editTugas,
            this::ubahStatusTugas,
            this::konfirmasiHapusTugas,
            this::cetakLaporanTugas
        );
        tambahPanel = new TambahTugasPanel(
            this::simpanTugasBaru,
            () -> bukaHalaman(PAGE_DAFTAR, btnDaftar, true)
        );
        kalenderPanel = new KalenderDeadlinePanel(
            this::bukaTambahTugas,
            this::ubahStatusTugas
        );
        tentangPanel = new TentangPanel(this::bukaPengaturanDatabase);

        contentPanel.setBackground(Theme.BACKGROUND);
        contentPanel.add(dashboardPanel, PAGE_DASHBOARD);
        contentPanel.add(daftarPanel, PAGE_DAFTAR);
        contentPanel.add(tambahPanel, PAGE_TAMBAH);
        contentPanel.add(kalenderPanel, PAGE_KALENDER);
        contentPanel.add(tentangPanel, PAGE_TENTANG);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        btnDashboard.addActionListener(e -> bukaHalaman(PAGE_DASHBOARD, btnDashboard, false));
        btnDaftar.addActionListener(e -> bukaHalaman(PAGE_DAFTAR, btnDaftar, true));
        btnTambah.addActionListener(e -> bukaTambahTugas(LocalDate.now()));
        btnKalender.addActionListener(e -> bukaHalaman(PAGE_KALENDER, btnKalender, true));
        btnPengingat.addActionListener(e -> tampilkanDialogPengingat());
        btnTentang.addActionListener(e -> bukaHalaman(PAGE_TENTANG, btnTentang, false));

        setActiveNavButton(btnDashboard);
        daftarPintasanKeyboard();
        notificationHelper.initSystemTray(
            () -> SwingUtilities.invokeLater(this::tampilkanJendelaDariTray),
            () -> SwingUtilities.invokeLater(this::tampilkanDialogPengingat)
        );

        muatTugas();
    }

    private JButton buatTombolSidebar(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setHorizontalAlignment(SwingConstants.LEFT);
        tombol.setBackground(Theme.SIDEBAR);
        tombol.setForeground(Color.WHITE);
        tombol.setFont(Theme.FONT_REGULAR);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        tombol.setPreferredSize(new Dimension(196, 44));
        tombol.setBorder(new EmptyBorder(0, 10, 0, 10));

        tombol.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (tombol.isEnabled() && tombol != activeNavButton) {
                    tombol.setBackground(Theme.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (tombol != activeNavButton) {
                    tombol.setBackground(Theme.SIDEBAR);
                }
            }
        });

        return tombol;
    }

    private void setActiveNavButton(JButton active) {
        this.activeNavButton = active;
        JButton[] allNav = {btnDashboard, btnDaftar, btnTambah, btnKalender, btnTentang};
        for (JButton btn : allNav) {
            btn.setBackground(btn == active ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR);
        }
    }

    private void bukaHalaman(String page, JButton navButton, boolean refreshData) {
        setActiveNavButton(navButton);
        cardLayout.show(contentPanel, page);
        if (refreshData) {
            muatTugas();
        }
    }

    private void bukaTambahTugas(LocalDate tanggalAwal) {
        tambahPanel.setTanggalAwal(tanggalAwal);
        setActiveNavButton(btnTambah);
        cardLayout.show(contentPanel, PAGE_TAMBAH);
        SwingUtilities.invokeLater(tambahPanel::fokusInput);
    }

    private void daftarPintasanKeyboard() {
        JComponent root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK),
            "shortcutTambah"
        );
        root.getActionMap().put("shortcutTambah", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!busy) {
                    bukaTambahTugas(LocalDate.now());
                }
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK),
            "shortcutCari"
        );
        root.getActionMap().put("shortcutCari", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!busy) {
                    setActiveNavButton(btnDaftar);
                    cardLayout.show(contentPanel, PAGE_DAFTAR);
                    daftarPanel.fokusPencarian();
                }
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0),
            "shortcutRefresh"
        );
        root.getActionMap().put("shortcutRefresh", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!busy) {
                    muatTugas();
                }
            }
        });
    }

    private void muatTugas() {
        jalankanProsesBackground(
            "Memuat daftar tugas...",
            tugasService::ambilSemuaTugas,
            daftarTugas -> {
                this.cachedTasks = daftarTugas;
                dashboardPanel.updateData(daftarTugas);
                daftarPanel.setTasks(daftarTugas);
                kalenderPanel.setTasks(daftarTugas);

                DeadlineAlertSummary alerts = TaskAnalyticsService.kumpulkanNotifikasi(
                    daftarTugas,
                    LocalDate.now()
                );
                updatePengingatBadge(alerts);

                if (!initialNotificationShown) {
                    initialNotificationShown = true;
                    notificationHelper.showDesktopNotificationIfUrgent(alerts);
                }
            },
            "Gagal memuat daftar tugas dari database."
        );
    }

    private void updatePengingatBadge(DeadlineAlertSummary alerts) {
        if (alerts != null && alerts.hasAlerts()) {
            btnPengingat.setText("  Pengingat (" + alerts.totalPenting() + ")");
        } else {
            btnPengingat.setText("  Pengingat");
        }
    }

    private void simpanTugasBaru(Tugas tugas) {
        jalankanProsesBackground(
            "Menyimpan tugas ke database...",
            () -> {
                tugasService.simpanTugas(tugas);
                return null;
            },
            ignored -> {
                JOptionPane.showMessageDialog(
                    this,
                    "Tugas berhasil disimpan ke database!"
                );
                tambahPanel.resetForm();
                bukaHalaman(PAGE_DAFTAR, btnDaftar, true);
            },
            "Gagal menyimpan tugas ke database."
        );
    }

    private void editTugas(Tugas tugas) {
        EditTugasDialog dialog = new EditTugasDialog(this, tugas);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }

        jalankanProsesBackground(
            "Menyimpan perubahan tugas...",
            () -> {
                tugasService.perbaruiTugas(
                    tugas.getId(),
                    dialog.getResultNama(),
                    dialog.getResultMatkul(),
                    dialog.getResultDeadline(),
                    dialog.getResultStatus()
                );
                return null;
            },
            ignored -> {
                JOptionPane.showMessageDialog(
                    this,
                    "Perubahan tugas berhasil disimpan."
                );
                muatTugas();
            },
            "Gagal memperbarui tugas."
        );
    }

    private void ubahStatusTugas(Tugas tugas) {
        JComboBox<String> pilihanStatus = new JComboBox<>(
            new String[] {
                TaskAnalyticsService.STATUS_BELUM,
                TaskAnalyticsService.STATUS_PROSES,
                TaskAnalyticsService.STATUS_SELESAI
            }
        );
        pilihanStatus.setSelectedItem(tugas.getStatus());
        Theme.gayaCombo(pilihanStatus);

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            pilihanStatus,
            "Ubah Status Tugas",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        String status = (String) pilihanStatus.getSelectedItem();
        if (status == null) {
            JOptionPane.showMessageDialog(this, "Pilih status tugas terlebih dahulu.");
            return;
        }

        jalankanProsesBackground(
            "Memperbarui status tugas...",
            () -> {
                tugasService.ubahStatusTugas(tugas.getId(), status);
                return null;
            },
            ignored -> {
                JOptionPane.showMessageDialog(this, "Status tugas berhasil diperbarui.");
                muatTugas();
            },
            "Gagal mengubah status tugas."
        );
    }

    private void konfirmasiHapusTugas(Tugas tugas) {
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus tugas \"" + tugas.getNamaTugas() + "\"?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        jalankanProsesBackground(
            "Menghapus tugas...",
            () -> {
                tugasService.hapusTugas(tugas.getId());
                return null;
            },
            ignored -> {
                JOptionPane.showMessageDialog(this, "Tugas berhasil dihapus.");
                muatTugas();
            },
            "Gagal menghapus tugas."
        );
    }

    private void cetakLaporanTugas() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan Tugas");
        fileChooser.setSelectedFile(new File("Laporan_Tugas_RuangTugas.pdf"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));

        int pilihan = fileChooser.showSaveDialog(this);
        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        final File targetFile = !selectedFile.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")
            ? new File(selectedFile.getAbsolutePath() + ".pdf")
            : selectedFile;

        if (targetFile.exists()) {
            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "File sudah ada. Apakah ingin menggantinya?",
                "Konfirmasi Simpan",
                JOptionPane.YES_NO_OPTION
            );
            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }
        }

        jalankanProsesBackground(
            "Membuat laporan PDF...",
            () -> {
                byte[] laporan = jasperReportService.generateLaporanTugas();
                try (FileOutputStream output = new FileOutputStream(targetFile)) {
                    output.write(laporan);
                }
                return targetFile;
            },
            fileHasil -> JOptionPane.showMessageDialog(
                this,
                "Laporan berhasil dibuat!\nLokasi: " + fileHasil.getAbsolutePath(),
                "Cetak Laporan",
                JOptionPane.INFORMATION_MESSAGE
            ),
            "Gagal membuat laporan PDF."
        );
    }

    private void tampilkanDialogPengingat() {
        DeadlineAlertSummary alerts = TaskAnalyticsService.kumpulkanNotifikasi(
            cachedTasks,
            LocalDate.now()
        );
        String message = NotificationHelper.buildAlertMessage(alerts, LocalDate.now());
        int type = (alerts.terlewat().isEmpty() && alerts.hariIni().isEmpty())
            ? JOptionPane.INFORMATION_MESSAGE
            : JOptionPane.WARNING_MESSAGE;

        JOptionPane.showMessageDialog(
            this,
            message,
            "Pengingat Deadline RuangTugas",
            type
        );
    }

    private void bukaPengaturanDatabase() {
        DatabaseConfigDialog dialog = new DatabaseConfigDialog(this);
        dialog.setVisible(true);
    }

    private void tampilkanJendelaDariTray() {
        setVisible(true);
        setExtendedState(JFrame.NORMAL);
        toFront();
        requestFocus();
    }

    private <T> void jalankanProsesBackground(
        String pesanProses,
        Callable<T> backgroundTask,
        Consumer<T> onSuccess,
        String pesanGagal
    ) {
        if (busy) {
            return;
        }

        setBusy(true, pesanProses);

        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() throws Exception {
                return backgroundTask.call();
            }

            @Override
            protected void done() {
                if (closing || isCancelled()) {
                    setBusy(false, " ");
                    return;
                }
                setBusy(false, " ");
                try {
                    T result = get();
                    onSuccess.accept(result);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    AppLogger.error(pesanGagal, cause);
                    JOptionPane.showMessageDialog(
                        RuangTugas.this,
                        ErrorMessageHelper.toUserMessage(pesanGagal, cause),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        this.activeWorker = worker;
        worker.execute();
    }

    @Override
    public void dispose() {
        closing = true;
        if (activeWorker != null && !activeWorker.isDone()) {
            activeWorker.cancel(true);
        }
        notificationHelper.dispose();
        super.dispose();
    }

    private void setBusy(boolean sedangProses, String pesan) {
        this.busy = sedangProses;
        setCursor(
            Cursor.getPredefinedCursor(
                sedangProses ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR
            )
        );

        boolean enabled = !sedangProses;
        btnDashboard.setEnabled(enabled);
        btnDaftar.setEnabled(enabled);
        btnTambah.setEnabled(enabled);
        btnKalender.setEnabled(enabled);
        btnPengingat.setEnabled(enabled);
        btnTentang.setEnabled(enabled);

        dashboardPanel.setControlsEnabled(enabled);
        daftarPanel.setControlsEnabled(enabled, pesan);
        tambahPanel.setControlsEnabled(enabled, pesan);
        kalenderPanel.setControlsEnabled(enabled);
    }

    // Titik awal program: inisialisasi dependency melalui Spring.
    public static void main(String[] args) {
        jalurStartupAplikasi();
    }

    private static void jalurStartupAplikasi() {
        AnnotationConfigApplicationContext context = null;

        try {
            context = new AnnotationConfigApplicationContext(SpringConfig.class);

            final AnnotationConfigApplicationContext springContext = context;
            final TugasService tugasService = springContext.getBean(TugasService.class);
            final JasperReportService jasperReportService =
                springContext.getBean(JasperReportService.class);

            SwingUtilities.invokeLater(() -> {
                try {
                    RuangTugas aplikasi = new RuangTugas(tugasService, jasperReportService);

                    aplikasi.addWindowListener(new WindowAdapter() {
                        @Override
                        public void windowClosed(WindowEvent e) {
                            aplikasi.notificationHelper.dispose();
                            springContext.close();
                            HibernateUtil.shutdown();
                        }
                    });

                    aplikasi.setVisible(true);
                } catch (Exception ex) {
                    AppLogger.error("Gagal menampilkan jendela utama aplikasi.", ex);
                    JOptionPane.showMessageDialog(
                        null,
                        ErrorMessageHelper.formatStartupError(ex),
                        "Kesalahan Aplikasi",
                        JOptionPane.ERROR_MESSAGE
                    );
                    springContext.close();
                    HibernateUtil.shutdown();
                }
            });
        } catch (Exception ex) {
            AppLogger.error("Gagal menginisialisasi Spring atau koneksi database.", ex);
            final AnnotationConfigApplicationContext failedContext = context;
            if (failedContext != null) {
                failedContext.close();
            }
            HibernateUtil.shutdown();

            SwingUtilities.invokeLater(() -> {
                String[] options = {"Coba Lagi", "Pengaturan Database", "Keluar"};
                int choice = JOptionPane.showOptionDialog(
                    null,
                    ErrorMessageHelper.formatStartupError(ex),
                    "Koneksi Database Bermasalah",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.ERROR_MESSAGE,
                    null,
                    options,
                    options[0]
                );

                if (choice == 0) {
                    new Thread(RuangTugas::jalurStartupAplikasi, "RuangTugas-RetryStartup").start();
                } else if (choice == 1) {
                    DatabaseConfigDialog configDialog = new DatabaseConfigDialog(null);
                    configDialog.setVisible(true);
                    if (configDialog.isSaved()) {
                        new Thread(RuangTugas::jalurStartupAplikasi, "RuangTugas-RetryStartup").start();
                    }
                }
            });
        }
    }
}
