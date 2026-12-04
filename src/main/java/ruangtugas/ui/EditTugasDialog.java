package ruangtugas.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.YearMonth;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import ruangtugas.Tugas;
import ruangtugas.service.TaskAnalyticsService;

/**
 * Dialog modal untuk mengubah detail tugas (nama, mata kuliah, deadline, dan status).
 */
public class EditTugasDialog extends JDialog {

    private static final int MAX_INPUT_LENGTH = 100;
    private static final String[] NAMA_BULAN = {
        "Januari", "Februari", "Maret",
        "April", "Mei", "Juni",
        "Juli", "Agustus", "September",
        "Oktober", "November", "Desember"
    };

    private final JTextField namaField = new JTextField();
    private final JTextField matkulField = new JTextField();
    private final JComboBox<String> tanggalBox = new JComboBox<>();
    private final JComboBox<String> bulanBox = new JComboBox<>(NAMA_BULAN);
    private final JComboBox<String> tahunBox = new JComboBox<>();
    private final JComboBox<String> statusBox = new JComboBox<>(
        new String[] {
            TaskAnalyticsService.STATUS_BELUM,
            TaskAnalyticsService.STATUS_PROSES,
            TaskAnalyticsService.STATUS_SELESAI
        }
    );

    private boolean confirmed = false;
    private String resultNama;
    private String resultMatkul;
    private LocalDate resultDeadline;
    private String resultStatus;

    public EditTugasDialog(Frame owner, Tugas tugas) {
        super(owner, "Edit Tugas", true);
        setSize(560, 390);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        Theme.gayaInput(namaField);
        Theme.gayaInput(matkulField);
        Theme.gayaCombo(tanggalBox);
        Theme.gayaCombo(bulanBox);
        Theme.gayaCombo(tahunBox);
        Theme.gayaCombo(statusBox);

        int tahunSekarang = LocalDate.now().getYear();
        int tahunTugas = tugas.getDeadline() != null ? tugas.getDeadline().getYear() : tahunSekarang;
        int minTahun = Math.min(tahunSekarang - 2, tahunTugas);
        int maxTahun = Math.max(tahunSekarang + 10, tahunTugas);
        for (int t = minTahun; t <= maxTahun; t++) {
            tahunBox.addItem(String.valueOf(t));
        }

        LocalDate initialDate = tugas.getDeadline() != null ? tugas.getDeadline() : LocalDate.now();
        tahunBox.setSelectedItem(String.valueOf(initialDate.getYear()));
        bulanBox.setSelectedIndex(initialDate.getMonthValue() - 1);
        perbaruiTanggal();
        tanggalBox.setSelectedItem(String.valueOf(initialDate.getDayOfMonth()));

        bulanBox.addActionListener(e -> perbaruiTanggal());
        tahunBox.addActionListener(e -> perbaruiTanggal());

        namaField.setText(tugas.getNamaTugas());
        matkulField.setText(tugas.getMataKuliah());
        statusBox.setSelectedItem(tugas.getStatus());

        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setBackground(Theme.SURFACE);
        wrapper.setBorder(new EmptyBorder(22, 24, 20, 24));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 14, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel deadlinePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        deadlinePanel.setOpaque(false);
        tanggalBox.setPreferredSize(new java.awt.Dimension(78, 40));
        bulanBox.setPreferredSize(new java.awt.Dimension(130, 40));
        tahunBox.setPreferredSize(new java.awt.Dimension(95, 40));
        deadlinePanel.add(tanggalBox);
        deadlinePanel.add(bulanBox);
        deadlinePanel.add(tahunBox);

        addRow(form, gbc, 0, "Nama tugas", namaField);
        addRow(form, gbc, 1, "Mata kuliah", matkulField);
        addRow(form, gbc, 2, "Deadline", deadlinePanel);
        addRow(form, gbc, 3, "Status", statusBox);

        JButton btnBatal = Theme.tombolSekunder("Batal");
        JButton btnSimpan = Theme.tombolAksi("Simpan Perubahan");

        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> onSave());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(btnBatal);
        actions.add(btnSimpan);

        wrapper.add(form, BorderLayout.CENTER);
        wrapper.add(actions, BorderLayout.SOUTH);

        add(wrapper, BorderLayout.CENTER);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_BOLD_13);
        lbl.setForeground(Theme.TEXT);
        lbl.setPreferredSize(new java.awt.Dimension(105, 38));
        form.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        form.add(comp, gbc);
        gbc.insets = new Insets(0, 0, 14, 12);
    }

    private void perbaruiTanggal() {
        if (bulanBox.getSelectedIndex() < 0 || tahunBox.getSelectedItem() == null) {
            return;
        }
        int oldDay = 1;
        if (tanggalBox.getSelectedItem() != null) {
            oldDay = Integer.parseInt((String) tanggalBox.getSelectedItem());
        }
        int bulan = bulanBox.getSelectedIndex() + 1;
        int tahun = Integer.parseInt((String) tahunBox.getSelectedItem());
        int maxDay = YearMonth.of(tahun, bulan).lengthOfMonth();

        tanggalBox.removeAllItems();
        for (int d = 1; d <= maxDay; d++) {
            tanggalBox.addItem(String.valueOf(d));
        }
        tanggalBox.setSelectedItem(String.valueOf(Math.min(oldDay, maxDay)));
    }

    private void onSave() {
        String nama = namaField.getText().trim();
        String matkul = matkulField.getText().trim();
        if (nama.isEmpty() || matkul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama tugas dan mata kuliah harus diisi.");
            return;
        }
        if (nama.length() > MAX_INPUT_LENGTH || matkul.length() > MAX_INPUT_LENGTH) {
            JOptionPane.showMessageDialog(
                this,
                "Nama tugas dan mata kuliah maksimal " + MAX_INPUT_LENGTH + " karakter."
            );
            return;
        }

        try {
            int tanggal = Integer.parseInt((String) tanggalBox.getSelectedItem());
            int bulan = bulanBox.getSelectedIndex() + 1;
            int tahun = Integer.parseInt((String) tahunBox.getSelectedItem());
            resultDeadline = LocalDate.of(tahun, bulan, tanggal);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tanggal deadline tidak valid.");
            return;
        }

        resultNama = nama;
        resultMatkul = matkul;
        resultStatus = (String) statusBox.getSelectedItem();
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getResultNama() {
        return resultNama;
    }

    public String getResultMatkul() {
        return resultMatkul;
    }

    public LocalDate getResultDeadline() {
        return resultDeadline;
    }

    public String getResultStatus() {
        return resultStatus;
    }
}
