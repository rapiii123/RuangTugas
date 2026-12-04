package ruangtugas.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import ruangtugas.Tugas;
import ruangtugas.service.TaskAnalyticsService;
import ruangtugas.service.TaskAnalyticsService.DeadlineFilter;
import ruangtugas.service.TaskAnalyticsService.SortOption;

/**
 * Halaman Daftar Tugas dengan pencarian real-time, filter status & deadline,
 * pengurutan, edit detail tugas, ubah status, hapus, serta cetak laporan PDF.
 */
public class DaftarTugasPanel extends JPanel {

    private final DefaultListModel<Tugas> taskModel = new DefaultListModel<>();
    private final JList<Tugas> taskList = new JList<>(taskModel);
    private final CardLayout daftarCardLayout = new CardLayout();
    private final JPanel daftarContent = new JPanel(daftarCardLayout);

    private final JTextField searchField = new JTextField();
    private final JComboBox<String> filterStatusBox = new JComboBox<>(
        new String[] {
            "Semua Status",
            TaskAnalyticsService.STATUS_BELUM,
            TaskAnalyticsService.STATUS_PROSES,
            TaskAnalyticsService.STATUS_SELESAI
        }
    );
    private final JComboBox<String> filterDeadlineBox = new JComboBox<>(
        new String[] {
            "Semua Deadline",
            "Hari Ini",
            "7 Hari Ke Depan",
            "Terlewat"
        }
    );
    private final JComboBox<String> sortBox = new JComboBox<>(
        new String[] {
            "Deadline Terdekat",
            "Terbaru Ditambahkan",
            "Nama Tugas A-Z"
        }
    );
    private final JButton btnResetFilter = Theme.tombolSekunder("Reset");
    private final JLabel countInfoLabel = new JLabel("Menampilkan 0 tugas");
    private final JLabel statusLabel = new JLabel(" ");

    private final JButton tombolCetakLaporan = Theme.tombolSekunder("Cetak Laporan");
    private final JButton tombolEdit = Theme.tombolSekunder("Edit Tugas");
    private final JButton tombolUbahStatus = Theme.tombolSekunder("Ubah Status");
    private final JButton tombolHapus = Theme.tombolSekunder("Hapus Tugas");

    private List<Tugas> allTasks = Collections.emptyList();

    public DaftarTugasPanel(
        Consumer<Tugas> onEditTugas,
        Consumer<Tugas> onUbahStatus,
        Consumer<Tugas> onHapusTugas,
        Runnable onCetakLaporan
    ) {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 34, 28, 34));

        add(
            Theme.judulHalaman(
                "Daftar Tugas",
                "Cari, filter, ubah progres, atau cetak laporan daftar tugas kuliahmu."
            ),
            BorderLayout.NORTH
        );

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 12));
        centerWrapper.setOpaque(false);

        // Bar Pencarian & Filter
        JPanel filterCard = Theme.kartu();
        filterCard.setLayout(new BorderLayout(10, 10));
        filterCard.setBorder(new EmptyBorder(12, 14, 12, 14));

        Theme.gayaInput(searchField);
        searchField.setPreferredSize(new Dimension(240, 38));
        searchField.setToolTipText("Cari berdasarkan nama tugas atau mata kuliah (Ctrl+F)");

        Theme.gayaCombo(filterStatusBox);
        filterStatusBox.setPreferredSize(new Dimension(150, 38));
        Theme.gayaCombo(filterDeadlineBox);
        filterDeadlineBox.setPreferredSize(new Dimension(145, 38));
        Theme.gayaCombo(sortBox);
        sortBox.setPreferredSize(new Dimension(165, 38));
        btnResetFilter.setPreferredSize(new Dimension(80, 38));

        JPanel searchWrap = new JPanel(new BorderLayout(8, 0));
        searchWrap.setOpaque(false);
        JLabel searchLbl = new JLabel("Cari:");
        searchLbl.setFont(Theme.FONT_BOLD_13);
        searchLbl.setForeground(Theme.TEXT);
        searchWrap.add(searchLbl, BorderLayout.WEST);
        searchWrap.add(searchField, BorderLayout.CENTER);

        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controlsRow.setOpaque(false);
        controlsRow.add(filterStatusBox);
        controlsRow.add(filterDeadlineBox);
        controlsRow.add(sortBox);
        controlsRow.add(btnResetFilter);

        JPanel topFilterRow = new JPanel(new BorderLayout(10, 8));
        topFilterRow.setOpaque(false);
        topFilterRow.add(searchWrap, BorderLayout.CENTER);
        topFilterRow.add(controlsRow, BorderLayout.EAST);

        countInfoLabel.setFont(Theme.FONT_SMALL);
        countInfoLabel.setForeground(Theme.MUTED);

        filterCard.add(topFilterRow, BorderLayout.CENTER);
        filterCard.add(countInfoLabel, BorderLayout.SOUTH);

        // Daftar Kartu Tugas
        JPanel daftarCard = Theme.kartu();
        daftarCard.setLayout(new BorderLayout());
        daftarCard.setBorder(new EmptyBorder(8, 8, 8, 8));

        taskList.setFont(Theme.FONT_REGULAR);
        taskList.setBackground(Theme.SURFACE);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setFixedCellHeight(82);
        taskList.setCellRenderer(new TugasRenderer());
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tombolEdit.isEnabled()) {
                    Tugas selected = taskList.getSelectedValue();
                    if (selected != null) {
                        onEditTugas.accept(selected);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Theme.SURFACE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        daftarContent.setBackground(Theme.SURFACE);
        daftarContent.add(scrollPane, "list");
        daftarContent.add(createEmptyState(), "empty");
        daftarCard.add(daftarContent, BorderLayout.CENTER);

        centerWrapper.add(filterCard, BorderLayout.NORTH);
        centerWrapper.add(daftarCard, BorderLayout.CENTER);

        // Bar Aksi Bawah
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.MUTED);

        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonGroup.setOpaque(false);
        buttonGroup.add(tombolCetakLaporan);
        buttonGroup.add(tombolEdit);
        buttonGroup.add(tombolUbahStatus);
        buttonGroup.add(tombolHapus);

        JPanel actions = new JPanel(new BorderLayout(12, 0));
        actions.setOpaque(false);
        actions.add(statusLabel, BorderLayout.WEST);
        actions.add(buttonGroup, BorderLayout.EAST);

        add(centerWrapper, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        // Listeners Filter & Search
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilters();
            }
        });
        filterStatusBox.addActionListener(e -> applyFilters());
        filterDeadlineBox.addActionListener(e -> applyFilters());
        sortBox.addActionListener(e -> applyFilters());
        btnResetFilter.addActionListener(e -> resetFilters());

        // Listeners Tombol Aksi
        tombolEdit.addActionListener(e -> {
            Tugas terpilih = taskList.getSelectedValue();
            if (terpilih == null) {
                JOptionPane.showMessageDialog(this, "Pilih tugas yang ingin diedit.");
                return;
            }
            onEditTugas.accept(terpilih);
        });

        tombolUbahStatus.addActionListener(e -> {
            Tugas terpilih = taskList.getSelectedValue();
            if (terpilih == null) {
                JOptionPane.showMessageDialog(this, "Pilih tugas yang ingin diubah statusnya.");
                return;
            }
            onUbahStatus.accept(terpilih);
        });

        tombolHapus.addActionListener(e -> {
            Tugas terpilih = taskList.getSelectedValue();
            if (terpilih == null) {
                JOptionPane.showMessageDialog(this, "Pilih tugas yang ingin dihapus.");
                return;
            }
            onHapusTugas.accept(terpilih);
        });

        tombolCetakLaporan.addActionListener(e -> onCetakLaporan.run());
    }

    private JPanel createEmptyState() {
        JPanel emptyState = new JPanel();
        emptyState.setBackground(Theme.SURFACE);
        emptyState.setLayout(new BoxLayout(emptyState, BoxLayout.Y_AXIS));

        JLabel emptyTitle = new JLabel("Tidak ada tugas yang ditampilkan");
        emptyTitle.setFont(Theme.FONT_BOLD_18);
        emptyTitle.setForeground(Theme.TEXT);
        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emptyCopy = new JLabel(
            "Tambahkan tugas baru atau sesuaikan kata kunci pencarian/filter."
        );
        emptyCopy.setFont(Theme.FONT_REGULAR);
        emptyCopy.setForeground(Theme.MUTED);
        emptyCopy.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyState.add(Box.createVerticalGlue());
        emptyState.add(emptyTitle);
        emptyState.add(Box.createVerticalStrut(8));
        emptyState.add(emptyCopy);
        emptyState.add(Box.createVerticalGlue());
        return emptyState;
    }

    public void setTasks(List<Tugas> tasks) {
        this.allTasks = tasks != null ? tasks : Collections.emptyList();
        applyFilters();
    }

    public void resetFilters() {
        searchField.setText("");
        filterStatusBox.setSelectedIndex(0);
        filterDeadlineBox.setSelectedIndex(0);
        sortBox.setSelectedIndex(0);
        applyFilters();
    }

    public void fokusPencarian() {
        searchField.requestFocusInWindow();
        searchField.selectAll();
    }

    private void applyFilters() {
        String query = searchField.getText();
        String status = (String) filterStatusBox.getSelectedItem();
        DeadlineFilter deadlineFilter = mapDeadlineFilter(filterDeadlineBox.getSelectedIndex());
        SortOption sortOption = mapSortOption(sortBox.getSelectedIndex());

        List<Tugas> filtered = TaskAnalyticsService.filterDanUrutkan(
            allTasks,
            query,
            status,
            deadlineFilter,
            sortOption,
            LocalDate.now()
        );

        taskModel.clear();
        for (Tugas tugas : filtered) {
            taskModel.addElement(tugas);
        }

        daftarCardLayout.show(daftarContent, filtered.isEmpty() ? "empty" : "list");
        countInfoLabel.setText(
            "Menampilkan " + filtered.size() + " dari " + allTasks.size() + " tugas  (Klik 2x pada tugas untuk mengedit)"
        );
    }

    private DeadlineFilter mapDeadlineFilter(int index) {
        return switch (index) {
            case 1 -> DeadlineFilter.HARI_INI;
            case 2 -> DeadlineFilter.TUJUH_HARI;
            case 3 -> DeadlineFilter.TERLEWAT;
            default -> DeadlineFilter.SEMUA;
        };
    }

    private SortOption mapSortOption(int index) {
        return switch (index) {
            case 1 -> SortOption.TERBARU;
            case 2 -> SortOption.NAMA_ASC;
            default -> SortOption.DEADLINE_TERDEKAT;
        };
    }

    public void setControlsEnabled(boolean enabled, String statusText) {
        tombolCetakLaporan.setEnabled(enabled);
        tombolEdit.setEnabled(enabled);
        tombolUbahStatus.setEnabled(enabled);
        tombolHapus.setEnabled(enabled);
        statusLabel.setText(statusText == null || statusText.isBlank() ? " " : statusText);
    }
}
