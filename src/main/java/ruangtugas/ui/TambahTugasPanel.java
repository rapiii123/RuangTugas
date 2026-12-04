package ruangtugas.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import ruangtugas.Tugas;
import ruangtugas.service.TaskAnalyticsService;

/**
 * Halaman form untuk menambahkan tugas kuliah baru beserta validasi input dan deadline.
 */
public class TambahTugasPanel extends JPanel {

    private static final int MAX_INPUT_LENGTH = 100;

    private final JTextField namaField = new JTextField();
    private final JTextField matkulField = new JTextField();
    private final JComboBox<String> tanggalBox = new JComboBox<>();
    private final JComboBox<String> bulanBox = new JComboBox<>(
        new String[] {
            "Januari", "Februari", "Maret",
            "April", "Mei", "Juni",
            "Juli", "Agustus", "September",
            "Oktober", "November", "Desember"
        }
    );
    private final JComboBox<String> tahunBox = new JComboBox<>();
    private final JComboBox<String> statusBox = new JComboBox<>(
        new String[] {
            TaskAnalyticsService.STATUS_BELUM,
            TaskAnalyticsService.STATUS_PROSES,
            TaskAnalyticsService.STATUS_SELESAI
        }
    );

    private final JButton tombolSimpan = Theme.tombolAksi("Simpan tugas");
    private final JButton tombolBatal = Theme.tombolSekunder("Batal");
    private final JLabel statusLabel = new JLabel(" ");

    public TambahTugasPanel(Consumer<Tugas> onSimpanTugas, Runnable onBatal) {
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(30, 34, 28, 34));

        add(
            Theme.judulHalaman(
                "Tambah Tugas",
                "Catat tugas baru agar tidak ada deadline yang terlewat."
            ),
            BorderLayout.NORTH
        );

        JPanel formCard = Theme.kartu();
        formCard.setLayout(new BorderLayout(0, 20));
        formCard.setBorder(new EmptyBorder(26, 28, 24, 28));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 18, 14);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Theme.gayaInput(namaField);
        Theme.gayaInput(matkulField);

        int tahunSekarang = LocalDate.now().getYear();
        for (int tahun = tahunSekarang; tahun <= tahunSekarang + 10; tahun++) {
            tahunBox.addItem(String.valueOf(tahun));
        }

        bulanBox.addActionListener(e -> perbaruiTanggal());
        tahunBox.addActionListener(e -> perbaruiTanggal());

        JPanel panelDeadline = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelDeadline.setOpaque(false);
        panelDeadline.add(tanggalBox);
        panelDeadline.add(bulanBox);
        panelDeadline.add(tahunBox);

        Theme.gayaCombo(tanggalBox);
        Theme.gayaCombo(bulanBox);
        Theme.gayaCombo(tahunBox);
        Theme.gayaCombo(statusBox);

        setTanggalAwal(LocalDate.now());

        tambahBarisForm(form, gbc, 0, "Nama tugas", namaField);
        tambahBarisForm(form, gbc, 1, "Mata kuliah", matkulField);
        tambahBarisForm(form, gbc, 2, "Deadline", panelDeadline);
        tambahBarisForm(form, gbc, 3, "Status", statusBox);

        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.MUTED);

        JPanel formButtonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        formButtonGroup.setOpaque(false);
        formButtonGroup.add(tombolBatal);
        formButtonGroup.add(tombolSimpan);

        JPanel formActions = new JPanel(new BorderLayout(12, 0));
        formActions.setOpaque(false);
        formActions.add(statusLabel, BorderLayout.WEST);
        formActions.add(formButtonGroup, BorderLayout.EAST);

        tombolSimpan.addActionListener(e -> {
            Tugas tugas = validasiDanBuatTugas();
            if (tugas != null) {
                onSimpanTugas.accept(tugas);
            }
        });

        tombolBatal.addActionListener(e -> {
            resetForm();
            onBatal.run();
        });

        formCard.add(form, BorderLayout.NORTH);
        formCard.add(formActions, BorderLayout.SOUTH);
        add(formCard, BorderLayout.CENTER);
    }

    private Tugas validasiDanBuatTugas() {
        String nama = namaField.getText().trim();
        String matkul = matkulField.getText().trim();

        if (nama.isEmpty() || matkul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama tugas dan mata kuliah harus diisi.");
            return null;
        }
        if (nama.length() > MAX_INPUT_LENGTH) {
            JOptionPane.showMessageDialog(
                this,
                "Nama tugas maksimal " + MAX_INPUT_LENGTH + " karakter."
            );
            return null;
        }
        if (matkul.length() > MAX_INPUT_LENGTH) {
            JOptionPane.showMessageDialog(
                this,
                "Mata kuliah maksimal " + MAX_INPUT_LENGTH + " karakter."
            );
            return null;
        }

        String tanggalTerpilih = (String) tanggalBox.getSelectedItem();
        String tahunTerpilih = (String) tahunBox.getSelectedItem();
        if (tanggalTerpilih == null || tahunTerpilih == null || bulanBox.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih deadline terlebih dahulu.");
            return null;
        }

        try {
            int tanggal = Integer.parseInt(tanggalTerpilih);
            int bulan = bulanBox.getSelectedIndex() + 1;
            int tahun = Integer.parseInt(tahunTerpilih);
            LocalDate deadline = LocalDate.of(tahun, bulan, tanggal);
            String status = (String) statusBox.getSelectedItem();
            return new Tugas(nama, matkul, deadline, status);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tanggal deadline tidak valid.");
            return null;
        }
    }

    public void resetForm() {
        namaField.setText("");
        matkulField.setText("");
        statusBox.setSelectedIndex(0);
        setTanggalAwal(LocalDate.now());
    }

    public void setTanggalAwal(LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now();
        String yearStr = String.valueOf(target.getYear());
        boolean yearFound = false;
        for (int i = 0; i < tahunBox.getItemCount(); i++) {
            if (yearStr.equals(tahunBox.getItemAt(i))) {
                yearFound = true;
                break;
            }
        }
        if (!yearFound) {
            tahunBox.addItem(yearStr);
        }
        tahunBox.setSelectedItem(yearStr);
        bulanBox.setSelectedIndex(target.getMonthValue() - 1);
        perbaruiTanggal();
        tanggalBox.setSelectedItem(String.valueOf(target.getDayOfMonth()));
    }

    public void fokusInput() {
        namaField.requestFocusInWindow();
    }

    private void perbaruiTanggal() {
        if (bulanBox.getSelectedIndex() < 0 || tahunBox.getSelectedItem() == null) {
            return;
        }

        int tanggalLama = 1;
        if (tanggalBox.getSelectedItem() != null) {
            tanggalLama = Integer.parseInt((String) tanggalBox.getSelectedItem());
        }

        int bulan = bulanBox.getSelectedIndex() + 1;
        int tahun = Integer.parseInt((String) tahunBox.getSelectedItem());
        int jumlahHari = YearMonth.of(tahun, bulan).lengthOfMonth();

        tanggalBox.removeAllItems();
        for (int tanggal = 1; tanggal <= jumlahHari; tanggal++) {
            tanggalBox.addItem(String.valueOf(tanggal));
        }
        tanggalBox.setSelectedItem(String.valueOf(Math.min(tanggalLama, jumlahHari)));
    }

    private void tambahBarisForm(
        JPanel form,
        GridBagConstraints gbc,
        int baris,
        String label,
        JComponent input
    ) {
        gbc.gridy = baris;
        gbc.gridx = 0;
        gbc.weightx = 0;

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(Theme.FONT_BOLD_13);
        fieldLabel.setForeground(Theme.TEXT);
        fieldLabel.setPreferredSize(new Dimension(115, 40));

        form.add(fieldLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 18, 0);

        if (!(input instanceof JPanel)) {
            input.setPreferredSize(new Dimension(300, 42));
        }

        form.add(input, gbc);
        gbc.insets = new Insets(0, 0, 18, 14);
    }

    public void setControlsEnabled(boolean enabled, String statusText) {
        tombolSimpan.setEnabled(enabled);
        tombolBatal.setEnabled(enabled);
        statusLabel.setText(statusText == null || statusText.isBlank() ? " " : statusText);
    }
}
