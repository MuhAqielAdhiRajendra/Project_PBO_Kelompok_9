package beasiswa.ui;

import beasiswa.ai.DraftBeasiswa;
import beasiswa.ai.PenarikInfo;
import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;
import beasiswa.service.BeasiswaService;
import beasiswa.service.ValidasiException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.ExecutionException;

/**
 * Form tambah info. Validasi tetap di BeasiswaService; dialog hanya menampilkan
 * pesannya.
 */
public class FormBeasiswaDialog extends JDialog {
    private final BeasiswaService service;
    private final PenarikInfo penarik;
    private Beasiswa hasil;

    private final JTextArea masukan = new JTextArea(3, 28);
    private final JButton isiOtomatis = new JButton("Isi otomatis");

    private final JTextField namaPengirim = new JTextField(28);
    private final JTextField namaBeasiswa = new JTextField(28);
    private final JTextField penyelenggara = new JTextField(28);
    private final JSpinner deadline = new JSpinner(new SpinnerDateModel());
    private final JComboBox<Jenjang> jenjang = new JComboBox<>(Jenjang.values());
    private final JComboBox<Kategori> kategori = new JComboBox<>(Kategori.values());
    private final JTextField link = new JTextField(28);
    private final JTextArea deskripsi = new JTextArea(6, 28);

    public FormBeasiswaDialog(Frame owner, BeasiswaService service, PenarikInfo penarik, String pengirimTerakhir) {
        super(owner, "Tambah Info Beasiswa", true);
        this.service = service;
        this.penarik = penarik;

        namaPengirim.setText(pengirimTerakhir);
        deadline.setEditor(new JSpinner.DateEditor(deadline, "dd-MM-yyyy"));
        deadline.setValue(Date.from(LocalDate.now().plusDays(30).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        jenjang.setSelectedIndex(-1);
        kategori.setSelectedIndex(-1);
        pasangPlaceholder(jenjang, "Pilih jenjang...");
        pasangPlaceholder(kategori, "Pilih kategori...");
        link.setToolTipText("Opsional, diawali http:// atau https://");
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        int row = 0;
        baris(form, row++, "Nama Pengirim", true, namaPengirim);
        baris(form, row++, "Nama Beasiswa", true, namaBeasiswa);
        baris(form, row++, "Penyelenggara", true, penyelenggara);
        baris(form, row++, "Deadline", true, deadline);
        baris(form, row++, "Jenjang", true, jenjang);
        baris(form, row++, "Kategori", true, kategori);
        baris(form, row++, "Link", false, link);
        baris(form, row, "Deskripsi", false, new JScrollPane(deskripsi));

        JButton simpan = new JButton("Simpan");
        JButton batal = new JButton("Batal");
        simpan.addActionListener(e -> simpan());
        batal.addActionListener(e -> dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.add(batal);
        tombol.add(simpan);
        JLabel catatan = new JLabel("* wajib diisi");
        catatan.setForeground(Color.GRAY);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(4, 14, 12, 14));
        bawah.add(catatan, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.EAST);
        getRootPane().setDefaultButton(simpan);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        masukan.setLineWrap(true);
        masukan.setWrapStyleWord(true);
        isiOtomatis.setPreferredSize(new Dimension(120, isiOtomatis.getPreferredSize().height));
        masukan.setToolTipText("Link (http/https) atau teks pengumuman beasiswa");
        isiOtomatis.addActionListener(e -> isiOtomatis());
        JPanel otomatis = new JPanel(new BorderLayout(8, 4));
        otomatis.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 14));
        otomatis.add(new JLabel("Opsional: tempel link atau teks pengumuman, lalu klik Isi otomatis"), BorderLayout.NORTH);
        otomatis.add(new JScrollPane(masukan), BorderLayout.CENTER);
        JPanel tombolOtomatis = new JPanel(new BorderLayout());
        tombolOtomatis.add(isiOtomatis, BorderLayout.NORTH);
        otomatis.add(tombolOtomatis, BorderLayout.EAST);

        add(otomatis, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);

        // kursor langsung di kolom yang perlu diisi
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                (namaPengirim.getText().trim().isEmpty() ? namaPengirim : namaBeasiswa).requestFocusInWindow();
            }
        });
    }

    private static void baris(JPanel p, int row, String label, boolean wajib, JComponent field) {
        boolean atas = field instanceof JScrollPane;
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(5, 4, 5, 10);
        c.anchor = atas ? GridBagConstraints.NORTHWEST : GridBagConstraints.WEST;
        p.add(new JLabel("<html>" + label + (wajib ? " <font color='#C62828'>*</font>" : "") + "</html>"), c);
        c.gridx = 1;
        c.insets = new Insets(5, 0, 5, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        p.add(field, c);
    }

    /**
     * Combo yang belum dipilih menampilkan petunjuk abu-abu, bukan kotak kosong.
     */
    private static <E> void pasangPlaceholder(JComboBox<E> box, String teks) {
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value == null ? teks : value,
                        index, isSelected, cellHasFocus);
                if (value == null && !isSelected)
                    c.setForeground(Color.GRAY);
                return c;
            }
        });
    }

    /** Panggilan jaringan berjalan di thread latar supaya jendela tidak membeku. */
    private void isiOtomatis() {
        final String isi = masukan.getText().trim();
        if (isi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tempel link atau teks pengumuman dulu.",
                    "Isi otomatis", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        isiOtomatis.setEnabled(false);
        isiOtomatis.setText("Memproses...");
        new SwingWorker<DraftBeasiswa, Void>() {
            @Override
            protected DraftBeasiswa doInBackground() throws Exception {
                return penarik.tarik(isi);
            }

            @Override
            protected void done() {
                isiOtomatis.setEnabled(true);
                isiOtomatis.setText("Isi otomatis");
                if (!isDisplayable()) return; // dialog sudah ditutup
                try {
                    terapkan(get(), isi);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable sebab = ex.getCause() == null ? ex : ex.getCause();
                    String pesan = sebab.getMessage() == null ? sebab.toString() : sebab.getMessage();
                    JOptionPane.showMessageDialog(FormBeasiswaDialog.this, pesan,
                            "Isi otomatis gagal", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    /** Hanya mengisi field yang ditemukan AI. Pengguna tetap memeriksa dan menekan Simpan sendiri. */
    private void terapkan(DraftBeasiswa d, String isi) {
        if (d.getNamaBeasiswa() != null) namaBeasiswa.setText(d.getNamaBeasiswa());
        if (d.getPenyelenggara() != null) penyelenggara.setText(d.getPenyelenggara());
        if (d.getDeadline() != null)
            deadline.setValue(Date.from(d.getDeadline().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        if (d.getJenjang() != null) jenjang.setSelectedItem(d.getJenjang());
        if (d.getKategori() != null) kategori.setSelectedItem(d.getKategori());
        if (d.getDeskripsi() != null) deskripsi.setText(d.getDeskripsi());
        if (isi.matches("(?i)^https?://\\S+$")) link.setText(isi);
        JOptionPane.showMessageDialog(this,
                "Form sudah diisi. Periksa lagi, terutama deadline, sebelum menekan Simpan.",
                "Isi otomatis", JOptionPane.INFORMATION_MESSAGE);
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
