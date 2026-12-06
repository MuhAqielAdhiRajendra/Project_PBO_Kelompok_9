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
        form.setBackground(Tampilan.KARTU);
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints judulForm = new GridBagConstraints();
        judulForm.gridwidth = 2;
        judulForm.anchor = GridBagConstraints.WEST;
        judulForm.insets = new Insets(0, 4, 6, 4);
        form.add(seksi("DATA BEASISWA"), judulForm);
        int row = 1;
        baris(form, row++, "Nama Pengirim", true, namaPengirim);
        baris(form, row++, "Nama Beasiswa", true, namaBeasiswa);
        baris(form, row++, "Penyelenggara", true, penyelenggara);
        baris(form, row++, "Deadline", true, deadline);
        baris(form, row++, "Jenjang", true, jenjang);
        baris(form, row++, "Kategori", true, kategori);
        baris(form, row++, "Link", false, link);
        baris(form, row, "Deskripsi", false, new JScrollPane(deskripsi));

        JButton simpan = new JButton("Simpan");
        simpan.setFont(simpan.getFont().deriveFont(Font.BOLD));
        JButton batal = new JButton("Batal");
        simpan.addActionListener(e -> simpan());
        batal.addActionListener(e -> dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(batal);
        tombol.add(simpan);
        JLabel catatan = new JLabel("* wajib diisi");
        catatan.setForeground(Tampilan.TEKS_PUDAR);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Tampilan.KARTU);
        bawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tampilan.GARIS),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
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
        // bagian AI dibedakan dengan latar abu-abu muda, seperti area kartu di jendela utama
        JLabel petunjuk = new JLabel("Opsional: tempel link atau teks pengumuman, lalu klik Isi otomatis.");
        petunjuk.setForeground(Tampilan.TEKS_PUDAR);
        JPanel judulOtomatis = new JPanel(new BorderLayout(0, 4));
        judulOtomatis.setOpaque(false);
        judulOtomatis.add(seksi("ISI OTOMATIS DENGAN AI"), BorderLayout.NORTH);
        judulOtomatis.add(petunjuk, BorderLayout.CENTER);
        JScrollPane scrollMasukan = new JScrollPane(masukan);
        scrollMasukan.setBorder(BorderFactory.createLineBorder(Tampilan.GARIS));
        JPanel otomatis = new JPanel(new BorderLayout(8, 8));
        otomatis.setBackground(Tampilan.LATAR);
        otomatis.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tampilan.GARIS),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        otomatis.add(judulOtomatis, BorderLayout.NORTH);
        otomatis.add(scrollMasukan, BorderLayout.CENTER);
        JPanel tombolOtomatis = new JPanel(new BorderLayout());
        tombolOtomatis.setOpaque(false);
        tombolOtomatis.add(isiOtomatis, BorderLayout.NORTH);
        otomatis.add(tombolOtomatis, BorderLayout.EAST);

        // isian di dalam scroll supaya tetap bisa dipakai di layar pendek; tombol Simpan selalu terlihat di bawah
        PanelGulir isiForm = new PanelGulir();
        isiForm.add(otomatis, BorderLayout.NORTH);
        isiForm.add(form, BorderLayout.CENTER);
        JScrollPane scrollIsi = new JScrollPane(isiForm, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollIsi.setBorder(null);
        scrollIsi.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollIsi, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        pack();
        setSize(Tampilan.muatDiLayar(owner, getWidth(), getHeight()));
        setMinimumSize(new Dimension(420, 360));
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
        JLabel l = new JLabel("<html>" + label + (wajib ? " <font color='" + Tampilan.hex(Tampilan.MERAH) + "'>*</font>" : "") + "</html>");
        l.setForeground(Tampilan.TEKS);
        p.add(l, c);
        c.gridx = 1;
        c.insets = new Insets(5, 0, 5, 4);
        // kotak teks panjang (deskripsi) ikut membesar saat dialog ditinggikan
        c.fill = atas ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.weighty = atas ? 1 : 0;
        p.add(field, c);
    }

    /**
     * Isi form di dalam JScrollPane: lebarnya selalu mengikuti dialog, tingginya
     * mengisi dialog bila muat dan baru bisa di-scroll bila dialog lebih pendek.
     */
    private static class PanelGulir extends JPanel implements Scrollable {
        PanelGulir() {
            super(new BorderLayout());
            setBackground(Tampilan.KARTU);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height - 16;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    /** Judul bagian kecil huruf kapital, sama dengan judul JENJANG/KATEGORI di PanelFilter. */
    private static JLabel seksi(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));
        l.setForeground(Tampilan.TEKS_PUDAR);
        return l;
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
                    c.setForeground(Tampilan.TEKS_PUDAR);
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
