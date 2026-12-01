package beasiswa.ui;

import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;
import beasiswa.service.BeasiswaService;
import beasiswa.service.ValidasiException;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/** Form tambah info. Validasi tetap di BeasiswaService; dialog hanya menampilkan pesannya. */
public class FormBeasiswaDialog extends JDialog {
    private final BeasiswaService service;
    private Beasiswa hasil;

    private final JTextField namaPengirim = new JTextField(25);
    private final JTextField namaBeasiswa = new JTextField(25);
    private final JTextField penyelenggara = new JTextField(25);
    private final JSpinner deadline = new JSpinner(new SpinnerDateModel());
    private final JComboBox<Jenjang> jenjang = new JComboBox<>(Jenjang.values());
    private final JComboBox<Kategori> kategori = new JComboBox<>(Kategori.values());
    private final JTextField link = new JTextField(25);
    private final JTextArea deskripsi = new JTextArea(5, 25);

    public FormBeasiswaDialog(Frame owner, BeasiswaService service, String pengirimTerakhir) {
        super(owner, "Tambah Info Beasiswa", true);
        this.service = service;

        namaPengirim.setText(pengirimTerakhir);
        deadline.setEditor(new JSpinner.DateEditor(deadline, "dd-MM-yyyy"));
        deadline.setValue(Date.from(LocalDate.now().plusDays(30).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        jenjang.setSelectedIndex(-1);
        kategori.setSelectedIndex(-1);
        link.setToolTipText("Opsional, diawali http:// atau https://");
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        int row = 0;
        baris(form, row++, "Nama Pengirim *", namaPengirim);
        baris(form, row++, "Nama Beasiswa *", namaBeasiswa);
        baris(form, row++, "Penyelenggara *", penyelenggara);
        baris(form, row++, "Deadline *", deadline);
        baris(form, row++, "Jenjang *", jenjang);
        baris(form, row++, "Kategori *", kategori);
        baris(form, row++, "Link", link);
        baris(form, row, "Deskripsi", new JScrollPane(deskripsi));

        JButton simpan = new JButton("Simpan");
        JButton batal = new JButton("Batal");
        simpan.addActionListener(e -> simpan());
        batal.addActionListener(e -> dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(batal);
        tombol.add(simpan);
        getRootPane().setDefaultButton(simpan);

        add(form, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static void baris(JPanel p, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.NORTHWEST;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        p.add(field, c);
    }

    private void simpan() {
        LocalDate tgl = ((Date) deadline.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        try {
            hasil = service.tambah(namaPengirim.getText(), namaBeasiswa.getText(), penyelenggara.getText(), tgl,
                    (Jenjang) jenjang.getSelectedItem(), (Kategori) kategori.getSelectedItem(),
                    link.getText(), deskripsi.getText());
            dispose();
        } catch (ValidasiException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input belum benar", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan ke file:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isTersimpan() {
        return hasil != null;
    }

    /** Info yang baru disimpan, atau null jika dialog dibatalkan. */
    public Beasiswa getHasil() {
        return hasil;
    }

    public String getNamaPengirim() {
        return namaPengirim.getText().trim();
    }
}
