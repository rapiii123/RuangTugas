package ruangtugas.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;

import ruangtugas.Tugas;
import ruangtugas.service.TaskAnalyticsService;
import ruangtugas.service.TaskAnalyticsService.DeadlineUrgency;

/**
 * Renderer baris tugas dengan indikator urgensi deadline dan status pengerjaan.
 */
public class TugasRenderer extends JPanel implements ListCellRenderer<Tugas> {

    private static final DateTimeFormatter DEADLINE_FORMATTER = DateTimeFormatter.ofPattern(
        "d MMM yyyy",
        Locale.forLanguageTag("id-ID")
    );

    private final JLabel nama = new JLabel();
    private final JLabel detail = new JLabel();
    private final JLabel badgeDeadline = new JLabel();
    private final JLabel status = new JLabel();

    public TugasRenderer() {
        setLayout(new BorderLayout(12, 5));
        setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(12, 16, 12, 16)
            )
        );

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

        nama.setFont(Theme.FONT_BOLD_15);
        detail.setFont(Theme.FONT_SMALL);
        detail.setForeground(Theme.MUTED);

        copy.add(nama);
        copy.add(Box.createVerticalStrut(5));
        copy.add(detail);

        JPanel rightMeta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        rightMeta.setOpaque(false);

        badgeDeadline.setFont(Theme.FONT_BOLD_12);
        badgeDeadline.setOpaque(true);
        badgeDeadline.setBorder(new EmptyBorder(4, 10, 4, 10));

        status.setFont(Theme.FONT_BOLD_12);
        status.setOpaque(true);
        status.setBorder(new EmptyBorder(4, 10, 4, 10));

        rightMeta.add(badgeDeadline);
        rightMeta.add(status);

        add(copy, BorderLayout.CENTER);
        add(rightMeta, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(
        JList<? extends Tugas> list,
        Tugas tugas,
        int index,
        boolean isSelected,
        boolean cellHasFocus
    ) {
        LocalDate today = LocalDate.now();
        nama.setText(tugas.getNamaTugas());

        String teksDeadline = tugas.getDeadline() != null
            ? tugas.getDeadline().format(DEADLINE_FORMATTER)
            : "-";

        detail.setText(
            tugas.getMataKuliah()
            + "  \u2022  Deadline "
            + teksDeadline
        );

        DeadlineUrgency urgency = TaskAnalyticsService.evaluasiUrgensi(tugas, today);
        badgeDeadline.setText(TaskAnalyticsService.formatBadgeDeadline(tugas, today));
        if (urgency == DeadlineUrgency.TERLEWAT) {
            badgeDeadline.setBackground(Theme.DANGER_SOFT);
            badgeDeadline.setForeground(Theme.DANGER);
        } else if (urgency == DeadlineUrgency.HARI_INI || urgency == DeadlineUrgency.MENDEKATI) {
            badgeDeadline.setBackground(Theme.WARNING_SOFT);
            badgeDeadline.setForeground(Theme.WARNING_DARK);
        } else if (urgency == DeadlineUrgency.SELESAI) {
            badgeDeadline.setBackground(Theme.SUCCESS_SOFT);
            badgeDeadline.setForeground(Theme.SUCCESS_DARK);
        } else {
            badgeDeadline.setBackground(Theme.ACCENT_SOFT);
            badgeDeadline.setForeground(Theme.ACCENT);
        }

        String statusText = tugas.getStatus();
        status.setText(statusText);
        if (TaskAnalyticsService.STATUS_SELESAI.equalsIgnoreCase(statusText)) {
            status.setBackground(Theme.SUCCESS_SOFT);
            status.setForeground(Theme.SUCCESS_DARK);
        } else if (TaskAnalyticsService.STATUS_PROSES.equalsIgnoreCase(statusText)) {
            status.setBackground(Theme.WARNING_SOFT);
            status.setForeground(Theme.WARNING_DARK);
        } else {
            status.setBackground(new Color(241, 245, 249));
            status.setForeground(Theme.MUTED);
        }

        setBackground(isSelected ? new Color(239, 246, 255) : Theme.SURFACE);
        nama.setForeground(Theme.TEXT);

        return this;
    }
}
