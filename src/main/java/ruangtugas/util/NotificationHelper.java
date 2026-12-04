package ruangtugas.util;

import java.awt.AWTException;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import ruangtugas.Tugas;
import ruangtugas.service.TaskAnalyticsService.DeadlineAlertSummary;

/**
 * Mengelola notifikasi desktop Windows melalui SystemTray dan format ringkasan pengingat deadline.
 */
public final class NotificationHelper {

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern(
        "d MMM yyyy",
        Locale.forLanguageTag("id-ID")
    );

    private TrayIcon trayIcon;

    public void initSystemTray(Runnable onOpenWindow, Runnable onShowAlerts) {
        if (!SystemTray.isSupported() || trayIcon != null) {
            return;
        }
        try {
            SystemTray tray = SystemTray.getSystemTray();
            PopupMenu popup = new PopupMenu();

            MenuItem openItem = new MenuItem("Buka RuangTugas");
            openItem.addActionListener(e -> onOpenWindow.run());

            MenuItem alertItem = new MenuItem("Lihat Pengingat Deadline");
            alertItem.addActionListener(e -> onShowAlerts.run());

            popup.add(openItem);
            popup.add(alertItem);

            trayIcon = new TrayIcon(
                AppIconFactory.createIconImage(16),
                "RuangTugas - Manajemen Tugas Mahasiswa",
                popup
            );
            trayIcon.setImageAutoSize(true);
            trayIcon.addActionListener(e -> onOpenWindow.run());
            tray.add(trayIcon);
        } catch (AWTException | SecurityException ex) {
            AppLogger.warn("SystemTray tidak dapat diaktifkan pada lingkungan ini.", ex);
            trayIcon = null;
        }
    }

    public void showDesktopNotificationIfUrgent(DeadlineAlertSummary summary) {
        if (trayIcon == null || summary == null || !summary.hasAlerts()) {
            return;
        }
        StringBuilder body = new StringBuilder();
        if (!summary.terlewat().isEmpty()) {
            body.append(summary.terlewat().size()).append(" tugas terlewat. ");
        }
        if (!summary.hariIni().isEmpty()) {
            body.append(summary.hariIni().size()).append(" tugas deadline hari ini. ");
        }
        if (!summary.mendekati().isEmpty()) {
            body.append(summary.mendekati().size()).append(" tugas mendekati deadline (<= 3 hari).");
        }

        TrayIcon.MessageType type = (!summary.terlewat().isEmpty() || !summary.hariIni().isEmpty())
            ? TrayIcon.MessageType.WARNING
            : TrayIcon.MessageType.INFO;

        trayIcon.displayMessage("Pengingat Deadline RuangTugas", body.toString().trim(), type);
    }

    public void dispose() {
        if (trayIcon != null && SystemTray.isSupported()) {
            SystemTray.getSystemTray().remove(trayIcon);
            trayIcon = null;
        }
    }

    public static String buildAlertMessage(DeadlineAlertSummary summary, LocalDate today) {
        if (summary == null || !summary.hasAlerts()) {
            return "Semua aman! Tidak ada tugas yang terlewat atau mendekati deadline dalam 3 hari ke depan.";
        }

        StringBuilder sb = new StringBuilder();
        appendSection(sb, "Terlewat Deadline (" + summary.terlewat().size() + ")", summary.terlewat());
        appendSection(sb, "Deadline Hari Ini (" + summary.hariIni().size() + ")", summary.hariIni());
        appendSection(sb, "Mendekati Deadline <= 3 Hari (" + summary.mendekati().size() + ")", summary.mendekati());
        return sb.toString().trim();
    }

    private static void appendSection(StringBuilder sb, String title, List<Tugas> items) {
        if (items.isEmpty()) {
            return;
        }
        sb.append(title).append(":\n");
        int limit = Math.min(items.size(), 6);
        for (int i = 0; i < limit; i++) {
            Tugas t = items.get(i);
            String tgl = t.getDeadline() != null ? t.getDeadline().format(SHORT_DATE) : "-";
            sb.append("  - ")
                .append(t.getNamaTugas())
                .append(" (")
                .append(t.getMataKuliah())
                .append(" - ")
                .append(tgl)
                .append(")\n");
        }
        if (items.size() > limit) {
            sb.append("  ... dan ").append(items.size() - limit).append(" tugas lainnya.\n");
        }
        sb.append("\n");
    }
}
