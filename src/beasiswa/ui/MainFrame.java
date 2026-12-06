package beasiswa.ui;

import beasiswa.ai.PenarikInfo;
import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;
import beasiswa.service.BeasiswaService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class MainFrame extends JFrame {
    /** Di bawah lebar ini panel filter disembunyikan dan dibuka lewat tombol Filter. */
    private static final int LEBAR_SEMPIT = 820;
    /** Di bawah lebar ini judul disembunyikan dan teks tombol dipendekkan supaya kolom cari tetap lega. */
    private static final int LEBAR_SANGAT_SEMPIT = 600;

    private final BeasiswaService service;
    private final PenarikInfo penarik;
    private final PanelKartu kartu = new PanelKartu();
    private final PanelFilter filter = new PanelFilter(this::muatUlang, this::resetFilter);
    private final JScrollPane scrollFilter = new JScrollPane(filter, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    private final JTextField cari = new HintField(22, "Cari beasiswa...");
    private final JLabel judul = new JLabel("Info Beasiswa");
    private final JToggleButton tombolFilter = new JToggleButton("Filter");
    private final JButton tambah = new JButton("+ Tambah Info");
    private final JLabel jumlah = new JLabel();
    private Boolean sempit; // null sampai tata letak pertama kali diatur
    private String pengirimTerakhir = "";
    private String galatTerakhir;
    private boolean menahan; // true saat beberapa kontrol diubah sekaligus, supaya daftar dimuat sekali saja

    public MainFrame(BeasiswaService service, PenarikInfo penarik) {
        super("Info Beasiswa");
        this.service = service;
        this.penarik = penarik;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cari.setToolTipText("Cari di nama beasiswa, penyelenggara, deskripsi, atau pengirim");
        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                muatUlang();
            }

            public void removeUpdate(DocumentEvent e) {
                muatUlang();
            }

            public void changedUpdate(DocumentEvent e) {
                muatUlang();
            }
        });

        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));
        judul.setForeground(Tampilan.TEKS);
        tambah.setFont(tambah.getFont().deriveFont(Font.BOLD));
        tambah.setToolTipText("Tambah info beasiswa baru");
        tambah.addActionListener(e -> bukaForm());
        tombolFilter.setToolTipText("Tampilkan atau sembunyikan filter jenjang dan kategori");
        tombolFilter.addActionListener(e -> {
            scrollFilter.setVisible(tombolFilter.isSelected());
            revalidate();
        });

        JPanel tombolAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombolAtas.setOpaque(false);
        tombolAtas.add(tombolFilter);
        tombolAtas.add(tambah);

        JPanel atas = new JPanel(new BorderLayout(16, 0));
        atas.setBackground(Tampilan.KARTU);
        atas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tampilan.GARIS),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        atas.add(judul, BorderLayout.WEST);
        atas.add(cari, BorderLayout.CENTER);
        atas.add(tombolAtas, BorderLayout.EAST);

        // filter bisa di-scroll kalau jendela pendek
        scrollFilter.setBorder(null);
        scrollFilter.getVerticalScrollBar().setUnitIncrement(16);

        JScrollPane scroll = new JScrollPane(kartu, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Tampilan.LATAR);

        jumlah.setForeground(Tampilan.TEKS_PUDAR);
        jumlah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tampilan.GARIS),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));

        add(atas, BorderLayout.NORTH);
        add(scrollFilter, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);
        add(jumlah, BorderLayout.SOUTH);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                aturTataLetak();
            }
        });
        setSize(1180, 720);
        setMinimumSize(new Dimension(460, 420));
        setLocationRelativeTo(null);
        aturTataLetak();
    }

    /** Sesuaikan header dan panel filter dengan lebar jendela. */
    private void aturTataLetak() {
        int lebar = getWidth();
        boolean sempitBaru = lebar < LEBAR_SEMPIT;
        if (!Boolean.valueOf(sempitBaru).equals(sempit)) {
            sempit = sempitBaru;
            // lebar: filter selalu tampil; sempit: tersembunyi sampai tombol Filter ditekan
            tombolFilter.setVisible(sempitBaru);
            tombolFilter.setSelected(false);
            scrollFilter.setVisible(!sempitBaru);
        }
        boolean sangatSempit = lebar < LEBAR_SANGAT_SEMPIT;
        judul.setVisible(!sangatSempit);
        tambah.setText(sangatSempit ? "+ Tambah" : "+ Tambah Info");
        revalidate();
    }

    /**
     * Dipanggil sekali saat aplikasi dibuka. File hilang/rusak tidak membuat
     * aplikasi crash.
     */
    public void muatAwal() {
        muatUlang();
    }

    private void muatUlang() {
        muatUlang(null);
    }

    /** Muat ulang kartu sesuai pencarian + centang filter. Jika idGulir diisi, daftar digulir ke kartu itu. */
    private void muatUlang(String idGulir) {
        if (menahan)
            return;
        Set<Jenjang> j = filter.jenjangDipilih();
        Set<Kategori> k = filter.kategoriDipilih();
        int dicentang = j.size() + k.size();
        // saat panel filter tersembunyi, tombol tetap memberi tahu ada filter aktif
        tombolFilter.setText(dicentang > 0 ? "Filter (" + dicentang + ")" : "Filter");
        boolean adaFilter = !cari.getText().trim().isEmpty() || !j.isEmpty() || !k.isEmpty();
        String pesanKosong = adaFilter
                ? "Tidak ada info yang cocok.\nCoba ubah kata kunci atau filter."
                : "Belum ada info beasiswa.\nKlik \"+ Tambah Info\" untuk menambahkan.";

        List<Beasiswa> daftar;
        try {
            daftar = service.cari(cari.getText(), j, k);
            galatTerakhir = null;
        } catch (IOException ex) {
            daftar = new ArrayList<>();
            if (!Objects.equals(ex.getMessage(), galatTerakhir)) {
                galatTerakhir = ex.getMessage();
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memuat data", JOptionPane.WARNING_MESSAGE);
            }
        }
        kartu.tampilkan(daftar, this::bukaDetail, pesanKosong);
        if (idGulir != null)
            kartu.gulirKe(idGulir);

        int segera = 0;
        for (Beasiswa b : daftar)
            if (b.isSegeraTutup())
                segera++;
        jumlah.setText(daftar.size() + " info ditampilkan" + (segera > 0 ? "  ·  " + segera + " segera tutup" : ""));
    }

    /** Hapus kata kunci dan centang tanpa memuat ulang daftar. */
    private void kosongkanFilter() {
        menahan = true;
        cari.setText("");
        filter.kosongkan();
        menahan = false;
    }

    private void resetFilter() {
        kosongkanFilter();
        muatUlang();
    }

    private void bukaDetail(Beasiswa b) {
        JDialog dialog = new JDialog(this, "Detail Beasiswa", true);
        DetailPanel isi = new DetailPanel();
        isi.tampilkan(b);
        dialog.add(isi);
        dialog.setSize(Tampilan.muatDiLayar(this, 460, 540));
        dialog.setMinimumSize(new Dimension(320, 300));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void bukaForm() {
        FormBeasiswaDialog dialog = new FormBeasiswaDialog(this, service, penarik, pengirimTerakhir);
        dialog.setVisible(true);
        if (dialog.isTersimpan()) {
            pengirimTerakhir = dialog.getNamaPengirim();
            kosongkanFilter(); // supaya info baru pasti tampil, lalu daftar digulir ke kartunya
            muatUlang(dialog.getHasil().getId());
        }
    }

    /** Kolom isian dengan teks petunjuk abu-abu selama masih kosong. */
    private static class HintField extends JTextField {
        private final String hint;

        HintField(int kolom, String hint) {
            super(kolom);
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Color.GRAY);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, getInsets().left + 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }
}
