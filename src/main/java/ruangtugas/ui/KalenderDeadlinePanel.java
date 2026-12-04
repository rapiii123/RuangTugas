package ruangtugas.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import ruangtugas.Tugas;
import ruangtugas.service.TaskAnalyticsService;

/**
 * Halaman Kalender Deadline bulanan interaktif untuk memantau distribusi deadline
 * dan melihat/menambah tugas pada tanggal tertentu.
 */
public class KalenderDeadlinePanel extends JPanel {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern(
        "MMMM yyyy",
        Locale.forLanguageTag("id-ID")
    );
    private static final DateTimeFormatter FULL_DATE_FORMAT = DateTimeFormatter.ofPattern(
        "EEEE, d MMMM yyyy",
        Locale.forLanguageTag("id-ID")
    );
    private static final String[] HARI_HEADER = {
        "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"
    };

    private YearMonth displayedMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();
    private List<Tugas> allTasks = Collections.emptyList();

    private final JLabel monthTitleLabel = new JLabel();
    private final JPanel calendarGrid = new JPanel(new GridLayout(0, 7, 6, 6));
    private final JLabel selectedDateTitle = new JLabel();
    private final DefaultListModel<Tugas> dayTaskModel = new DefaultListModel<>();
    private final JList<Tugas> dayTaskList = new JList<>(dayTaskModel);

    private final JButton btnPrev = Theme.tombolSekunder("< Sebelumnya");
    private final JButton btnToday = Theme.tombolSekunder("Hari Ini");
    private final JButton btnNext = Theme.tombolSekunder("Berikutnya >");
    private final JButton btnTambahDiTanggal = Theme.tombolAksi("+ Tambah di Tanggal Ini");
    private final JButton btnUbahStatus = Theme.tombolSekunder("Ubah Status");

    public KalenderDeadlinePanel(
        Consumer<LocalDate> onTambahPadaTanggal,
        Consumer<Tugas> onUbahStatus
    ) {
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 34, 28, 34));

        add(
            Theme.judulHalaman(
                "Kalender Deadline",
                "Lihat sebaran jadwal deadline bulanan dan detail tugas per tanggal."
            ),
            BorderLayout.NORTH
        );

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);

        // Panel Kiri: Kalender Bulanan
        JPanel calCard = Theme.kartu();
        calCard.setLayout(new BorderLayout(0, 12));
        calCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setOpaque(false);

        monthTitleLabel.setFont(Theme.FONT_BOLD_18);
        monthTitleLabel.setForeground(Theme.TEXT);

        btnPrev.setPreferredSize(new Dimension(115, 34));
        btnToday.setPreferredSize(new Dimension(85, 34));
        btnNext.setPreferredSize(new Dimension(115, 34));

        JPanel navBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        navBtns.setOpaque(false);
        navBtns.add(btnPrev);
        navBtns.add(btnToday);
        navBtns.add(btnNext);

        navBar.add(monthTitleLabel, BorderLayout.WEST);
        navBar.add(navBtns, BorderLayout.EAST);

        JPanel gridContainer = new JPanel(new BorderLayout(0, 8));
        gridContainer.setOpaque(false);

        JPanel weekdayHeader = new JPanel(new GridLayout(1, 7, 6, 0));
        weekdayHeader.setOpaque(false);
        for (String h : HARI_HEADER) {
            JLabel lbl = new JLabel(h, SwingConstants.CENTER);
            lbl.setFont(Theme.FONT_BOLD_12);
            lbl.setForeground(Theme.MUTED);
            weekdayHeader.add(lbl);
        }

        calendarGrid.setOpaque(false);
        gridContainer.add(weekdayHeader, BorderLayout.NORTH);
        gridContainer.add(calendarGrid, BorderLayout.CENTER);

        // Legenda warna
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        legend.setOpaque(false);
        legend.add(createLegendDot(Theme.DANGER, "Terlewat"));
        legend.add(createLegendDot(Theme.WARNING, "Hari ini / <= 3 hari"));
        legend.add(createLegendDot(Theme.ACCENT, "Terjadwal"));
        legend.add(createLegendDot(Theme.SUCCESS, "Semua selesai"));

        calCard.add(navBar, BorderLayout.NORTH);
        calCard.add(gridContainer, BorderLayout.CENTER);
        calCard.add(legend, BorderLayout.SOUTH);

        // Panel Kanan: Detail Tanggal Terpilih
        JPanel detailCard = Theme.kartu();
        detailCard.setLayout(new BorderLayout(0, 12));
        detailCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        detailCard.setPreferredSize(new Dimension(340, 0));

        selectedDateTitle.setFont(Theme.FONT_BOLD_15);
        selectedDateTitle.setForeground(Theme.TEXT);

        dayTaskList.setBackground(Theme.SURFACE);
        dayTaskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dayTaskList.setFixedCellHeight(78);
        dayTaskList.setCellRenderer(new TugasRenderer());

        JScrollPane dayScroll = new JScrollPane(dayTaskList);
        dayScroll.setBorder(BorderFactory.createEmptyBorder());
        dayScroll.getViewport().setBackground(Theme.SURFACE);

        JPanel detailActions = new JPanel();
        detailActions.setOpaque(false);
        detailActions.setLayout(new BoxLayout(detailActions, BoxLayout.Y_AXIS));

        btnTambahDiTanggal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnUbahStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnTambahDiTanggal.setAlignmentX(LEFT_ALIGNMENT);
        btnUbahStatus.setAlignmentX(LEFT_ALIGNMENT);

        detailActions.add(btnTambahDiTanggal);
        detailActions.add(Box.createVerticalStrut(8));
        detailActions.add(btnUbahStatus);

        detailCard.add(selectedDateTitle, BorderLayout.NORTH);
        detailCard.add(dayScroll, BorderLayout.CENTER);
        detailCard.add(detailActions, BorderLayout.SOUTH);

        body.add(calCard, BorderLayout.CENTER);
        body.add(detailCard, BorderLayout.EAST);

        add(body, BorderLayout.CENTER);

        btnPrev.addActionListener(e -> {
            displayedMonth = displayedMonth.minusMonths(1);
            renderCalendar();
        });
        btnNext.addActionListener(e -> {
            displayedMonth = displayedMonth.plusMonths(1);
            renderCalendar();
        });
        btnToday.addActionListener(e -> {
            LocalDate today = LocalDate.now();
            displayedMonth = YearMonth.from(today);
            selectedDate = today;
            renderCalendar();
            renderSelectedDayTasks();
        });

        btnTambahDiTanggal.addActionListener(e -> onTambahPadaTanggal.accept(selectedDate));
        btnUbahStatus.addActionListener(e -> {
            Tugas terpilih = dayTaskList.getSelectedValue();
            if (terpilih == null) {
                JOptionPane.showMessageDialog(this, "Pilih tugas pada daftar tanggal terlebih dahulu.");
                return;
            }
            onUbahStatus.accept(terpilih);
        });

        renderCalendar();
        renderSelectedDayTasks();
    }

    private JPanel createLegendDot(Color color, String labelText) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setBackground(color);
        dot.setPreferredSize(new Dimension(10, 10));
        JLabel text = new JLabel(labelText);
        text.setFont(Theme.FONT_SMALL);
        text.setForeground(Theme.MUTED);
        item.add(dot);
        item.add(text);
        return item;
    }

    public void setTasks(List<Tugas> tasks) {
        this.allTasks = tasks != null ? tasks : Collections.emptyList();
        renderCalendar();
        renderSelectedDayTasks();
    }

    private void renderCalendar() {
        String title = displayedMonth.format(MONTH_FORMAT);
        if (!title.isEmpty()) {
            title = title.substring(0, 1).toUpperCase(Locale.forLanguageTag("id-ID")) + title.substring(1);
        }
        monthTitleLabel.setText(title);

        calendarGrid.removeAll();
        LocalDate firstOfMonth = displayedMonth.atDay(1);
        int leadingEmpty = firstOfMonth.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        int daysInMonth = displayedMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < leadingEmpty; i++) {
            JPanel emptyCell = new JPanel();
            emptyCell.setOpaque(false);
            calendarGrid.add(emptyCell);
        }

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = displayedMonth.atDay(day);
            calendarGrid.add(createDayCell(date, today));
        }

        int totalCells = leadingEmpty + daysInMonth;
        int trailingEmpty = (7 - (totalCells % 7)) % 7;
        for (int i = 0; i < trailingEmpty; i++) {
            JPanel emptyCell = new JPanel();
            emptyCell.setOpaque(false);
            calendarGrid.add(emptyCell);
        }

        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    private JButton createDayCell(LocalDate date, LocalDate today) {
        List<Tugas> tasksForDate = TaskAnalyticsService.tugasPadaTanggal(allTasks, date);
        boolean isSelected = date.equals(selectedDate);
        boolean isToday = date.equals(today);

        JButton cell = new JButton();
        cell.setLayout(new BorderLayout(2, 2));
        cell.setFocusPainted(false);
        cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cell.setMargin(new java.awt.Insets(4, 6, 4, 6));

        Color bg = Theme.SURFACE;
        Color borderColor = Theme.BORDER;
        int borderThickness = 1;

        if (isToday) {
            bg = Theme.ACCENT_SOFT;
        }
        if (isSelected) {
            borderColor = Theme.ACCENT;
            borderThickness = 2;
        }
        cell.setBackground(bg);
        cell.setBorder(new LineBorder(borderColor, borderThickness, true));

        JLabel dayLbl = new JLabel(String.valueOf(date.getDayOfMonth()));
        dayLbl.setFont(isToday ? Theme.FONT_BOLD_13 : Theme.FONT_REGULAR);
        dayLbl.setForeground(isToday ? Theme.ACCENT : Theme.TEXT);
        cell.add(dayLbl, BorderLayout.NORTH);

        if (!tasksForDate.isEmpty()) {
            long activeCount = tasksForDate.stream().filter(t -> !TaskAnalyticsService.isSelesai(t)).count();
            Color badgeBg;
            Color badgeFg;
            if (activeCount == 0) {
                badgeBg = Theme.SUCCESS_SOFT;
                badgeFg = Theme.SUCCESS_DARK;
            } else if (date.isBefore(today)) {
                badgeBg = Theme.DANGER_SOFT;
                badgeFg = Theme.DANGER;
            } else if (!date.isAfter(today.plusDays(3))) {
                badgeBg = Theme.WARNING_SOFT;
                badgeFg = Theme.WARNING_DARK;
            } else {
                badgeBg = Theme.ACCENT_SOFT;
                badgeFg = Theme.ACCENT;
            }

            JLabel badge = new JLabel(tasksForDate.size() + " tugas", SwingConstants.CENTER);
            badge.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 10));
            badge.setOpaque(true);
            badge.setBackground(badgeBg);
            badge.setForeground(badgeFg);
            badge.setBorder(new EmptyBorder(2, 4, 2, 4));
            cell.add(badge, BorderLayout.SOUTH);
        }

        cell.addActionListener(e -> {
            selectedDate = date;
            renderCalendar();
            renderSelectedDayTasks();
        });
        return cell;
    }

    private void renderSelectedDayTasks() {
        String dateText = selectedDate.format(FULL_DATE_FORMAT);
        if (!dateText.isEmpty()) {
            dateText = dateText.substring(0, 1).toUpperCase(Locale.forLanguageTag("id-ID")) + dateText.substring(1);
        }
        selectedDateTitle.setText(dateText);

        dayTaskModel.clear();
        List<Tugas> tasks = TaskAnalyticsService.tugasPadaTanggal(allTasks, selectedDate);
        for (Tugas t : tasks) {
            dayTaskModel.addElement(t);
        }
    }

    public void setControlsEnabled(boolean enabled) {
        btnPrev.setEnabled(enabled);
        btnToday.setEnabled(enabled);
        btnNext.setEnabled(enabled);
        btnTambahDiTanggal.setEnabled(enabled);
        btnUbahStatus.setEnabled(enabled);
    }
}
