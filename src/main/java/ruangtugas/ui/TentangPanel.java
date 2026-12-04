package ruangtugas.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import ruangtugas.util.AppPaths;

/**
 * Halaman Tentang RuangTugas beserta informasi versi desktop, pintasan keyboard,
 * dan akses ke dialog pengaturan database.
 */
public class TentangPanel extends JPanel {

    public TentangPanel(Runnable onBukaPengaturanDatabase) {
        setLayout(new BorderLayout(0, 22));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 34, 28, 34));

        add(
            Theme.judulHalaman(
                "Tentang RuangTugas",
                "Kenali aplikasi desktop yang membantu tugas kuliah tetap teratur."
            ),
            BorderLayout.NORTH
        );

        JPanel about = Theme.kartu();
        about.setLayout(new BoxLayout(about, BoxLayout.Y_AXIS));
        about.setBorder(new EmptyBorder(28, 30, 28, 30));

        JLabel badge = new JLabel("RUANGTUGAS DESKTOP VERSI 1.0.0");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(Theme.ACCENT);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel headline = new JLabel(
            "Fokus pada belajar. Deadline tetap terpantau."
        );
        headline.setFont(new Font("Segoe UI", Font.BOLD, 23));
        headline.setForeground(Theme.TEXT);
        headline.setBorder(new EmptyBorder(12, 0, 10, 0));
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
            "<html><div style='width: 580px'>"
            + "RuangTugas adalah aplikasi desktop pribadi untuk membantu mahasiswa "
            + "mencatat tugas, memantau statistik progres, mencari dan menyaring tugas, "
            + "melihat kalender deadline, menerima pengingat tenggat waktu, serta mencetak laporan PDF."
            + "</div></html>"
        );
        description.setFont(Theme.FONT_REGULAR);
        description.setForeground(Theme.MUTED);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        about.add(badge);
        about.add(headline);
        about.add(description);
        about.add(Box.createVerticalStrut(22));

        JPanel features = new JPanel(new GridLayout(1, 3, 12, 0));
        features.setOpaque(false);
        features.setAlignmentX(Component.LEFT_ALIGNMENT);

        features.add(
            kartuFitur(
                "01",
                "Statistik & Progres",
                "Pantau total tugas, progres, dan prioritas deadline langsung dari Dashboard."
            )
        );
        features.add(
            kartuFitur(
                "02",
                "Kalender & Pengingat",
                "Lihat jadwal deadline bulanan serta pengingat tugas yang mendekati jatuh tempo."
            )
        );
        features.add(
            kartuFitur(
                "03",
                "Cari, Filter & PDF",
                "Temukan tugas dengan cepat, perbarui status, dan ekspor laporan PDF."
            )
        );

        about.add(features);
        about.add(Box.createVerticalStrut(20));

        JLabel shortcuts = new JLabel(
            "<html><b>Pintasan Keyboard:</b> &nbsp; Ctrl+N (Tambah Tugas) &nbsp;|&nbsp; Ctrl+F (Cari Tugas) &nbsp;|&nbsp; F5 (Muat Ulang Data)</html>"
        );
        shortcuts.setFont(Theme.FONT_SMALL);
        shortcuts.setForeground(Theme.TEXT);
        shortcuts.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dataLoc = new JLabel(
            "Folder data & log: " + AppPaths.getAppDataDirectory()
        );
        dataLoc.setFont(Theme.FONT_SMALL);
        dataLoc.setForeground(Theme.MUTED);
        dataLoc.setBorder(new EmptyBorder(6, 0, 0, 0));
        dataLoc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tech = new JLabel(
            "Dibangun dengan Java 17, Java Swing, Spring Framework, Hibernate ORM, MySQL, dan JasperReports."
        );
        tech.setFont(Theme.FONT_SMALL);
        tech.setForeground(Theme.MUTED);
        tech.setBorder(new EmptyBorder(6, 0, 0, 0));
        tech.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDbConfig = Theme.tombolSekunder("Pengaturan Database");
        btnDbConfig.setPreferredSize(new java.awt.Dimension(175, 38));
        btnDbConfig.addActionListener(e -> onBukaPengaturanDatabase.run());

        JPanel footerBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 12));
        footerBar.setOpaque(false);
        footerBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        footerBar.add(btnDbConfig);

        about.add(shortcuts);
        about.add(dataLoc);
        about.add(tech);
        about.add(footerBar);

        add(about, BorderLayout.CENTER);
    }

    private JPanel kartuFitur(String nomor, String judul, String keterangan) {
        JPanel feature = Theme.kartu();
        feature.setLayout(new BoxLayout(feature, BoxLayout.Y_AXIS));
        feature.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel number = new JLabel(nomor);
        number.setFont(Theme.FONT_BOLD_12);
        number.setForeground(Theme.ACCENT);

        JLabel title = new JLabel(judul);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Theme.TEXT);
        title.setBorder(new EmptyBorder(8, 0, 5, 0));

        JLabel copy = new JLabel(
            "<html><div style='width: 145px'>" + keterangan + "</div></html>"
        );
        copy.setFont(Theme.FONT_SMALL);
        copy.setForeground(Theme.MUTED);

        feature.add(number);
        feature.add(title);
        feature.add(copy);
        return feature;
    }
}
