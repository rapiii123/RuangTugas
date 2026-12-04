package ruangtugas.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import ruangtugas.Tugas;
import ruangtugas.service.TaskAnalyticsService;
import ruangtugas.service.TaskAnalyticsService.DashboardSummary;
import ruangtugas.service.TaskAnalyticsService.DeadlineAlertSummary;
import ruangtugas.service.TaskAnalyticsService.DeadlineUrgency;

/**
 * Halaman Dashboard dengan statistik tugas lengkap, progres penyelesaian,
 * daftar prioritas deadline terdekat, statistik per mata kuliah, serta banner pengingat.
 */
public class DashboardPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern(
        "d MMM yyyy",
        Locale.forLanguageTag("id-ID")
    );

    private final JLabel totalCount = new JLabel("0");
    private final JLabel belumCount = new JLabel("0");
    private final JLabel progressCount = new JLabel("0");
    private final JLabel completedCount = new JLabel("0");
    private final JLabel perhatianCount = new JLabel("0");
    private final JLabel progressLabel = new JLabel("0% selesai (0 dari 0 tugas)");
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    private final JPanel alertBanner = new JPanel(new BorderLayout(12, 6));
    private final JLabel alertTitleLabel = new JLabel();
    private final JLabel alertDescLabel = new JLabel();
    private final JButton btnLihatPengingat = Theme.tombolSekunder("Lihat Detail");

    private final JPanel prioritasListPanel = new JPanel();
    private final JPanel matkulListPanel = new JPanel();

    private final JButton tombolLihatDaftar;
    private final JButton tombolTambahCepat;

    public DashboardPanel(
        Runnable onLihatDaftar,
        Runnable onTambahTugas,
        Runnable onLihatPengingat,
        Runnable onBukaKalender
    ) {
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 34, 28, 34));

        add(
            Theme.judulHalaman(
                "Dashboard",
                "Ringkasan statistik, progres pengerjaan, dan prioritas deadline kuliahmu."
            ),
            BorderLayout.NORTH
        );

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        // Hero card
        JPanel hero = new JPanel(new BorderLayout(20, 10));
        hero.setBackground(Theme.ACCENT_SOFT);
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heroCopy = new JPanel();
        heroCopy.setOpaque(false);
        heroCopy.setLayout(new BoxLayout(heroCopy, BoxLayout.Y_AXIS));

        JLabel sambutan = new JLabel("Hai, selamat datang!");
        sambutan.setFont(new Font("Segoe UI", Font.BOLD, 22));
        sambutan.setForeground(Theme.TEXT);
        sambutan.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel deskripsi = new JLabel(
            "Atur tugasmu hari ini, supaya deadline terasa lebih ringan."
        );
        deskripsi.setFont(Theme.FONT_REGULAR);
        deskripsi.setForeground(Theme.MUTED);
        deskripsi.setBorder(new EmptyBorder(7, 0, 0, 0));
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        heroCopy.add(sambutan);
        heroCopy.add(deskripsi);

        JPanel heroActions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 8));
        heroActions.setOpaque(false);
        tombolTambahCepat = Theme.tombolSekunder("+ Tambah");
        tombolTambahCepat.setPreferredSize(new Dimension(112, 40));
        tombolTambahCepat.addActionListener(e -> onTambahTugas.run());

        tombolLihatDaftar = Theme.tombolAksi("Lihat daftar tugas");
        tombolLihatDaftar.addActionListener(e -> onLihatDaftar.run());

        heroActions.add(tombolTambahCepat);
        heroActions.add(tombolLihatDaftar);

        hero.add(heroCopy, BorderLayout.CENTER);
        hero.add(heroActions, BorderLayout.EAST);

        isi.add(hero);
        isi.add(Box.createVerticalStrut(14));

        // Banner pengingat deadline (muncul jika ada yang terlewat / mendekati)
        alertBanner.setBackground(Theme.WARNING_SOFT);
        alertBanner.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(new Color(253, 230, 138), 1, true),
                new EmptyBorder(12, 16, 12, 16)
            )
        );
        alertBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        alertBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        alertBanner.setVisible(false);

        JPanel alertTextPanel = new JPanel();
        alertTextPanel.setOpaque(false);
        alertTextPanel.setLayout(new BoxLayout(alertTextPanel, BoxLayout.Y_AXIS));
        alertTitleLabel.setFont(Theme.FONT_BOLD_13);
        alertTitleLabel.setForeground(Theme.WARNING_DARK);
        alertDescLabel.setFont(Theme.FONT_SMALL);
        alertDescLabel.setForeground(Theme.TEXT);
        alertTextPanel.add(alertTitleLabel);
        alertTextPanel.add(Box.createVerticalStrut(2));
        alertTextPanel.add(alertDescLabel);

        btnLihatPengingat.setPreferredSize(new Dimension(120, 34));
        btnLihatPengingat.addActionListener(e -> onLihatPengingat.run());

        alertBanner.add(alertTextPanel, BorderLayout.CENTER);
        alertBanner.add(btnLihatPengingat, BorderLayout.EAST);

        isi.add(alertBanner);
        isi.add(Box.createVerticalStrut(16));

        // Judul Ringkasan
        JLabel ringkasan = new JLabel("Statistik tugas");
        ringkasan.setFont(Theme.FONT_BOLD_18);
        ringkasan.setForeground(Theme.TEXT);
        ringkasan.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(ringkasan);
        isi.add(Box.createVerticalStrut(12));

        // 5 Kartu Statistik
        JPanel statistik = new JPanel(new GridLayout(1, 5, 12, 0));
        statistik.setOpaque(false);
        statistik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);

        statistik.add(kartuStatistik("Total tugas", totalCount, Theme.ACCENT));
        statistik.add(kartuStatistik("Belum dikerjakan", belumCount, Theme.MUTED));
        statistik.add(kartuStatistik("Sedang dikerjakan", progressCount, Theme.WARNING));
        statistik.add(kartuStatistik("Selesai", completedCount, Theme.SUCCESS));
        statistik.add(kartuStatistik("Perlu perhatian", perhatianCount, Theme.DANGER));

        isi.add(statistik);
        isi.add(Box.createVerticalStrut(16));

        // Kartu Progress Penyelesaian
        JPanel progressCard = Theme.kartu();
        progressCard.setLayout(new BorderLayout(0, 10));
        progressCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        progressCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        progressCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel progressHeader = new JPanel(new BorderLayout());
        progressHeader.setOpaque(false);
        JLabel progressTitle = new JLabel("Progres penyelesaian keseluruhan");
        progressTitle.setFont(Theme.FONT_BOLD_15);
        progressTitle.setForeground(Theme.TEXT);
        progressLabel.setFont(Theme.FONT_BOLD_13);
        progressLabel.setForeground(Theme.ACCENT);
        progressHeader.add(progressTitle, BorderLayout.WEST);
        progressHeader.add(progressLabel, BorderLayout.EAST);

        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setPreferredSize(new Dimension(100, 12));
        progressBar.setForeground(Theme.SUCCESS);
        progressBar.setBackground(new Color(226, 232, 240));
        progressBar.setBorderPainted(false);

        progressCard.add(progressHeader, BorderLayout.NORTH);
        progressCard.add(progressBar, BorderLayout.CENTER);

        isi.add(progressCard);
        isi.add(Box.createVerticalStrut(16));

        // Bagian Bawah: 2 Kolom (Prioritas Deadline & Statistik per Mata Kuliah)
        JPanel lowerGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        lowerGrid.setOpaque(false);
        lowerGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Kolom Kiri: Prioritas Deadline
        JPanel prioritasCard = Theme.kartu();
        prioritasCard.setLayout(new BorderLayout(0, 10));
        prioritasCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel prioritasHeader = new JPanel(new BorderLayout());
        prioritasHeader.setOpaque(false);
        JLabel prioritasTitle = new JLabel("Deadline terdekat");
        prioritasTitle.setFont(Theme.FONT_BOLD_15);
        prioritasTitle.setForeground(Theme.TEXT);
        JButton btnKalender = new JButton("Buka Kalender");
        btnKalender.setFont(Theme.FONT_BOLD_12);
        btnKalender.setForeground(Theme.ACCENT);
        btnKalender.setContentAreaFilled(false);
        btnKalender.setBorderPainted(false);
        btnKalender.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        btnKalender.addActionListener(e -> onBukaKalender.run());
        prioritasHeader.add(prioritasTitle, BorderLayout.WEST);
        prioritasHeader.add(btnKalender, BorderLayout.EAST);

        prioritasListPanel.setOpaque(false);
        prioritasListPanel.setLayout(new BoxLayout(prioritasListPanel, BoxLayout.Y_AXIS));
        prioritasCard.add(prioritasHeader, BorderLayout.NORTH);
        prioritasCard.add(prioritasListPanel, BorderLayout.CENTER);

        // Kolom Kanan: Statistik Mata Kuliah + Tips Kecil
        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));

        JPanel matkulCard = Theme.kartu();
        matkulCard.setLayout(new BorderLayout(0, 10));
        matkulCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        matkulCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel matkulTitle = new JLabel("Tugas aktif per mata kuliah");
        matkulTitle.setFont(Theme.FONT_BOLD_15);
        matkulTitle.setForeground(Theme.TEXT);

        matkulListPanel.setOpaque(false);
        matkulListPanel.setLayout(new BoxLayout(matkulListPanel, BoxLayout.Y_AXIS));
        matkulCard.add(matkulTitle, BorderLayout.NORTH);
        matkulCard.add(matkulListPanel, BorderLayout.CENTER);

        JPanel tip = Theme.kartu();
        tip.setLayout(new BorderLayout(0, 6));
        tip.setBorder(new EmptyBorder(14, 18, 14, 18));
        tip.setAlignmentX(Component.LEFT_ALIGNMENT);
        tip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel tipTitle = new JLabel("Tips kecil");
        tipTitle.setFont(Theme.FONT_BOLD_15);
        tipTitle.setForeground(Theme.TEXT);

        JLabel tipCopy = new JLabel(
            "<html>Pecah tugas besar menjadi langkah sederhana dan mulai lebih awal.</html>"
        );
        tipCopy.setFont(Theme.FONT_SMALL);
        tipCopy.setForeground(Theme.MUTED);

        tip.add(tipTitle, BorderLayout.NORTH);
        tip.add(tipCopy, BorderLayout.CENTER);

        rightCol.add(matkulCard);
        rightCol.add(Box.createVerticalStrut(14));
        rightCol.add(tip);

        lowerGrid.add(prioritasCard);
        lowerGrid.add(rightCol);

        isi.add(lowerGrid);

        JScrollPane scrollPane = new JScrollPane(isi);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Theme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel kartuStatistik(String label, JLabel nilai, Color accent) {
        JPanel card = Theme.kartu();
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(15, 16, 15, 16));

        JLabel labelStat = new JLabel(label);
        labelStat.setFont(Theme.FONT_SMALL);
        labelStat.setForeground(Theme.MUTED);

        nilai.setFont(new Font("Segoe UI", Font.BOLD, 28));
        nilai.setForeground(accent);

        card.add(labelStat, BorderLayout.NORTH);
        card.add(nilai, BorderLayout.CENTER);
        return card;
    }

    public void updateData(List<Tugas> daftarTugas) {
        LocalDate today = LocalDate.now();
        DashboardSummary summary = TaskAnalyticsService.hitungRingkasan(daftarTugas, today);
        DeadlineAlertSummary alerts = TaskAnalyticsService.kumpulkanNotifikasi(daftarTugas, today);

        totalCount.setText(String.valueOf(summary.total()));
        belumCount.setText(String.valueOf(summary.belumDikerjakan()));
        progressCount.setText(String.valueOf(summary.sedangDikerjakan()));
        completedCount.setText(String.valueOf(summary.selesai()));
        perhatianCount.setText(String.valueOf(summary.terlewat() + summary.mendekatiDeadline()));

        progressBar.setValue(summary.persentaseSelesai());
        progressLabel.setText(
            summary.persentaseSelesai() + "% selesai (" + summary.selesai() + " dari " + summary.total() + " tugas)"
        );

        updateAlertBanner(alerts);
        updatePrioritasList(summary.tugasPrioritas(), today);
        updateMatkulList(summary.jumlahPerMatkul());
    }

    private void updateAlertBanner(DeadlineAlertSummary alerts) {
        if (!alerts.hasAlerts()) {
            alertBanner.setVisible(false);
            return;
        }
        if (!alerts.terlewat().isEmpty()) {
            alertBanner.setBackground(Theme.DANGER_SOFT);
            alertBanner.setBorder(
                BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(254, 202, 202), 1, true),
                    new EmptyBorder(12, 16, 12, 16)
                )
            );
            alertTitleLabel.setForeground(Theme.DANGER);
            alertTitleLabel.setText("Perhatian: Ada tugas melewati deadline!");
        } else {
            alertBanner.setBackground(Theme.WARNING_SOFT);
            alertBanner.setBorder(
                BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(253, 230, 138), 1, true),
                    new EmptyBorder(12, 16, 12, 16)
                )
            );
            alertTitleLabel.setForeground(Theme.WARNING_DARK);
            alertTitleLabel.setText("Pengingat deadline mendekati");
        }

        StringBuilder desc = new StringBuilder();
        if (!alerts.terlewat().isEmpty()) {
            desc.append(alerts.terlewat().size()).append(" terlewat  ");
        }
        if (!alerts.hariIni().isEmpty()) {
            desc.append(alerts.hariIni().size()).append(" jatuh tempo hari ini  ");
        }
        if (!alerts.mendekati().isEmpty()) {
            desc.append(alerts.mendekati().size()).append(" deadline dalam 3 hari");
        }
        alertDescLabel.setText(desc.toString().trim());
        alertBanner.setVisible(true);
    }

    private void updatePrioritasList(List<Tugas> prioritas, LocalDate today) {
        prioritasListPanel.removeAll();
        if (prioritas.isEmpty()) {
            JLabel kosong = new JLabel("Tidak ada tugas aktif saat ini.");
            kosong.setFont(Theme.FONT_SMALL);
            kosong.setForeground(Theme.MUTED);
            kosong.setBorder(new EmptyBorder(6, 0, 6, 0));
            prioritasListPanel.add(kosong);
        } else {
            for (Tugas tugas : prioritas) {
                JPanel row = new JPanel(new BorderLayout(8, 2));
                row.setOpaque(false);
                row.setBorder(
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                        new EmptyBorder(8, 2, 8, 2)
                    )
                );
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

                JPanel left = new JPanel();
                left.setOpaque(false);
                left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
                JLabel nama = new JLabel(tugas.getNamaTugas());
                nama.setFont(Theme.FONT_BOLD_13);
                nama.setForeground(Theme.TEXT);

                String tgl = tugas.getDeadline() != null ? tugas.getDeadline().format(DATE_FORMAT) : "-";
                JLabel sub = new JLabel(tugas.getMataKuliah() + "  \u2022  " + tgl);
                sub.setFont(Theme.FONT_SMALL);
                sub.setForeground(Theme.MUTED);
                left.add(nama);
                left.add(sub);

                JLabel badge = new JLabel(TaskAnalyticsService.formatBadgeDeadline(tugas, today));
                badge.setFont(Theme.FONT_BOLD_12);
                DeadlineUrgency urgency = TaskAnalyticsService.evaluasiUrgensi(tugas, today);
                if (urgency == DeadlineUrgency.TERLEWAT) {
                    badge.setForeground(Theme.DANGER);
                } else if (urgency == DeadlineUrgency.HARI_INI || urgency == DeadlineUrgency.MENDEKATI) {
                    badge.setForeground(Theme.WARNING_DARK);
                } else {
                    badge.setForeground(Theme.ACCENT);
                }

                row.add(left, BorderLayout.CENTER);
                row.add(badge, BorderLayout.EAST);
                prioritasListPanel.add(row);
            }
        }
        prioritasListPanel.revalidate();
        prioritasListPanel.repaint();
    }

    private void updateMatkulList(Map<String, Integer> perMatkul) {
        matkulListPanel.removeAll();
        if (perMatkul.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada tugas aktif per mata kuliah.");
            kosong.setFont(Theme.FONT_SMALL);
            kosong.setForeground(Theme.MUTED);
            kosong.setBorder(new EmptyBorder(6, 0, 6, 0));
            matkulListPanel.add(kosong);
        } else {
            int count = 0;
            for (Map.Entry<String, Integer> entry : perMatkul.entrySet()) {
                if (count >= 5) {
                    break;
                }
                JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setOpaque(false);
                row.setBorder(
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                        new EmptyBorder(7, 2, 7, 2)
                    )
                );
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

                JLabel mk = new JLabel(entry.getKey());
                mk.setFont(Theme.FONT_REGULAR);
                mk.setForeground(Theme.TEXT);

                JLabel qty = new JLabel(entry.getValue() + " tugas");
                qty.setFont(Theme.FONT_BOLD_12);
                qty.setForeground(Theme.ACCENT);

                row.add(mk, BorderLayout.CENTER);
                row.add(qty, BorderLayout.EAST);
                matkulListPanel.add(row);
                count++;
            }
        }
        matkulListPanel.revalidate();
        matkulListPanel.repaint();
    }

    public void setControlsEnabled(boolean enabled) {
        tombolLihatDaftar.setEnabled(enabled);
        tombolTambahCepat.setEnabled(enabled);
        btnLihatPengingat.setEnabled(enabled);
    }
}
