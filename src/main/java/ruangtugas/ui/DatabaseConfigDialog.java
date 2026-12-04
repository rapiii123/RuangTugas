package ruangtugas.ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Properties;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import ruangtugas.HibernateUtil;
import ruangtugas.util.AppLogger;
import ruangtugas.util.AppPaths;
import ruangtugas.util.ErrorMessageHelper;

/**
 * Dialog pengaturan koneksi MySQL yang disimpan ke AppData pengguna
 * sehingga aplikasi desktop dapat dikonfigurasi tanpa mengedit kode atau XML.
 */
public class DatabaseConfigDialog extends JDialog {

    private final JTextField hostField = new JTextField();
    private final JTextField portField = new JTextField();
    private final JTextField dbNameField = new JTextField();
    private final JTextField userField = new JTextField();
    private final JPasswordField passField = new JPasswordField();
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton btnUji = Theme.tombolSekunder("Uji Koneksi");
    private final JButton btnSimpan = Theme.tombolAksi("Simpan Pengaturan");
    private final Properties baseProps;
    private boolean saved = false;

    public DatabaseConfigDialog(Frame owner) {
        super(owner, "Pengaturan Koneksi Database", true);
        setSize(520, 420);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.SURFACE);

        baseProps = HibernateUtil.loadDatabaseProperties();
        hostField.setText(baseProps.getProperty("db.host", "localhost"));
        portField.setText(baseProps.getProperty("db.port", "3306"));
        dbNameField.setText(baseProps.getProperty("db.name", "ruangtugas"));
        userField.setText(baseProps.getProperty("db.username", "root"));
        passField.setText(baseProps.getProperty("db.password", ""));

        Theme.gayaInput(hostField);
        Theme.gayaInput(portField);
        Theme.gayaInput(dbNameField);
        Theme.gayaInput(userField);
        passField.setFont(Theme.FONT_REGULAR);
        passField.setForeground(Theme.TEXT);
        passField.setBackground(Theme.SURFACE);
        passField.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)
            )
        );
        passField.setPreferredSize(new java.awt.Dimension(280, 40));

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.SURFACE);
        content.setBorder(new EmptyBorder(20, 24, 18, 24));

        JLabel info = new JLabel(
            "<html>Konfigurasi disimpan aman di folder AppData:<br><b>"
            + AppPaths.getUserConfigFile()
            + "</b></html>"
        );
        info.setFont(Theme.FONT_SMALL);
        info.setForeground(Theme.MUTED);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 10, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Host MySQL", hostField);
        addRow(form, gbc, 1, "Port", portField);
        addRow(form, gbc, 2, "Nama Database", dbNameField);
        addRow(form, gbc, 3, "Username", userField);
        addRow(form, gbc, 4, "Password", passField);

        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.MUTED);

        JButton btnBatal = Theme.tombolSekunder("Tutup");
        btnBatal.setPreferredSize(new java.awt.Dimension(95, 40));
        btnBatal.addActionListener(e -> dispose());
        btnUji.addActionListener(e -> ujiKoneksi());
        btnSimpan.addActionListener(e -> simpan());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(btnUji);
        buttonRow.add(btnBatal);
        buttonRow.add(btnSimpan);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.NORTH);
        bottom.add(buttonRow, BorderLayout.SOUTH);

        content.add(info, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_BOLD_13);
        lbl.setForeground(Theme.TEXT);
        lbl.setPreferredSize(new java.awt.Dimension(115, 36));
        form.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(comp, gbc);
        gbc.insets = new Insets(0, 0, 10, 12);
    }

    private Properties collectProperties() {
        Properties props = new Properties();
        props.putAll(baseProps);
        props.setProperty("db.host", hostField.getText().trim());
        props.setProperty("db.port", portField.getText().trim());
        props.setProperty("db.name", dbNameField.getText().trim());
        props.setProperty("db.username", userField.getText().trim());
        props.setProperty("db.password", new String(passField.getPassword()));
        return props;
    }

    private void ujiKoneksi() {
        Properties props = collectProperties();
        btnUji.setEnabled(false);
        btnSimpan.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        statusLabel.setForeground(Theme.MUTED);
        statusLabel.setText("Menguji koneksi ke server MySQL...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                HibernateUtil.testConnection(props);
                return null;
            }

            @Override
            protected void done() {
                btnUji.setEnabled(true);
                btnSimpan.setEnabled(true);
                setCursor(Cursor.getDefaultCursor());
                try {
                    get();
                    statusLabel.setForeground(Theme.SUCCESS_DARK);
                    statusLabel.setText("Koneksi berhasil! Server MySQL aktif.");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    AppLogger.warn("Uji koneksi database gagal.", cause);
                    statusLabel.setForeground(Theme.DANGER);
                    statusLabel.setText("Koneksi gagal. Periksa host, port, atau layanan MySQL XAMPP.");
                    JOptionPane.showMessageDialog(
                        DatabaseConfigDialog.this,
                        ErrorMessageHelper.toUserMessage("Uji koneksi database gagal.", cause),
                        "Uji Koneksi",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    private void simpan() {
        String dbName = dbNameField.getText().trim();
        if (!dbName.matches("[a-zA-Z0-9_]+")) {
            JOptionPane.showMessageDialog(
                this,
                "Nama database hanya boleh berisi huruf, angka, dan garis bawah."
            );
            return;
        }
        try {
            HibernateUtil.saveUserDatabaseProperties(collectProperties());
            saved = true;
            JOptionPane.showMessageDialog(
                this,
                "Pengaturan koneksi berhasil disimpan.\nJika aplikasi sudah berjalan, muat ulang atau buka kembali aplikasi untuk menerapkan perubahan.",
                "Pengaturan Disimpan",
                JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } catch (Exception ex) {
            AppLogger.error("Gagal menyimpan konfigurasi database.", ex);
            JOptionPane.showMessageDialog(
                this,
                ErrorMessageHelper.toUserMessage("Gagal menyimpan pengaturan database.", ex),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
