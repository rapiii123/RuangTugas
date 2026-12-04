package ruangtugas.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Konstanta warna, tipografi, dan pembuat komponen UI bersama untuk konsistensi tampilan RuangTugas.
 */
public final class Theme {

    public static final Color BACKGROUND = new Color(244, 247, 251);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SIDEBAR = new Color(24, 39, 67);
    public static final Color SIDEBAR_HOVER = new Color(42, 61, 94);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(107, 120, 139);
    public static final Color ACCENT = new Color(59, 130, 246);
    public static final Color ACCENT_SOFT = new Color(231, 240, 255);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color SUCCESS = new Color(16, 185, 129);
    public static final Color SUCCESS_DARK = new Color(5, 150, 105);
    public static final Color WARNING = new Color(245, 158, 11);
    public static final Color WARNING_DARK = new Color(180, 83, 9);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_SOFT = new Color(254, 242, 242);
    public static final Color WARNING_SOFT = new Color(255, 251, 235);
    public static final Color SUCCESS_SOFT = new Color(236, 253, 245);

    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD_12 = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BOLD_13 = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BOLD_15 = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BOLD_18 = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);

    private Theme() {
    }

    public static JPanel halamanDasar() {
        JPanel panel = new JPanel(new java.awt.BorderLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(30, 34, 28, 34));
        return panel;
    }

    public static JPanel judulHalaman(String judul, String deskripsi) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(judul);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descriptionLabel = new JLabel(deskripsi);
        descriptionLabel.setFont(FONT_REGULAR);
        descriptionLabel.setForeground(MUTED);
        descriptionLabel.setBorder(new EmptyBorder(5, 0, 0, 0));
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(titleLabel);
        header.add(descriptionLabel);

        return header;
    }

    public static JPanel kartu() {
        JPanel card = new JPanel();
        card.setBackground(SURFACE);
        card.setBorder(new LineBorder(BORDER, 1, true));
        return card;
    }

    public static JButton tombolAksi(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(FONT_BOLD_13);
        tombol.setForeground(Color.WHITE);
        tombol.setBackground(ACCENT);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setBorder(new EmptyBorder(10, 18, 10, 18));
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    public static JButton tombolSekunder(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(FONT_BOLD_13);
        tombol.setForeground(TEXT);
        tombol.setBackground(SURFACE);
        tombol.setFocusPainted(false);
        tombol.setBorder(new LineBorder(BORDER, 1, true));
        tombol.setPreferredSize(new Dimension(130, 40));
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    public static void gayaInput(JTextField input) {
        input.setFont(FONT_REGULAR);
        input.setForeground(TEXT);
        input.setBackground(SURFACE);
        input.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)
            )
        );
        input.setPreferredSize(new Dimension(280, 40));
    }

    public static void gayaCombo(JComboBox<String> combo) {
        combo.setFont(FONT_REGULAR);
        combo.setForeground(TEXT);
        combo.setBackground(SURFACE);
        combo.setBorder(new LineBorder(BORDER, 1, true));
        combo.setPreferredSize(new Dimension(145, 40));
    }
}
