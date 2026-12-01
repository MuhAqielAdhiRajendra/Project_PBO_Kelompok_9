package beasiswa.ui;

import beasiswa.ai.PenarikInfo;
import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;
import beasiswa.service.BeasiswaService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MainFrame extends JFrame {
    private static final String SEMUA = "Semua";
    private static final Color MERAH = new Color(0xC62828);
    private static final Color ABU = new Color(0x8A8A8A);
    private static final Color ZEBRA = new Color(0xF5F7FA);
    private static final Color GARIS = new Color(0xE3E6EA);
    private static final int[] LEBAR_KOLOM = { 200, 150, 60, 150, 95, 150 };

    private final BeasiswaService service;
    private final PenarikInfo penarik;
    private final BeasiswaTableModel tableModel = new BeasiswaTableModel();
    private final JTable table = new JTable(tableModel) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            gambarPesanKosong(g, this);
        }

        /** Tooltip berisi isi sel penuh, berguna kalau teksnya terpotong. */
        @Override
        public String getToolTipText(MouseEvent e) {
            int r = rowAtPoint(e.getPoint());
            int c = columnAtPoint(e.getPoint());
            if (r < 0 || c < 0)
                return null;
            Object v = getValueAt(r, c);
            return v == null ? null : v.toString();
        }
    };
    private final DetailPanel detail = new DetailPanel();
    private final JTextField cari = new HintField(22, "Cari beasiswa...");
    private final JComboBox<Object> filterJenjang = new JComboBox<>();
    private final JComboBox<Object> filterKategori = new JComboBox<>();
    private final JLabel jumlah = new JLabel();
    private String pengirimTerakhir = "";
    private String pesanKosong = "";
    private String galatTerakhir;
    private boolean menahan; // true saat beberapa kontrol diubah sekaligus, supaya daftar dimuat sekali saja

    public MainFrame(BeasiswaService service, PenarikInfo penarik) {
        super("Info Beasiswa");
        this.service = service;
        this.penarik = penarik;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        filterJenjang.addItem(SEMUA);
        for (Jenjang j : Jenjang.values())
            filterJenjang.addItem(j);
        filterKategori.addItem(SEMUA);
        for (Kategori k : Kategori.values())
            filterKategori.addItem(k);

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
        filterJenjang.addActionListener(e -> muatUlang());
        filterKategori.addActionListener(e -> muatUlang());

        JButton reset = new JButton("Reset");
        reset.setToolTipText("Hapus kata kunci dan filter");
        reset.addActionListener(e -> resetFilter());
        JButton tambah = new JButton("+ Tambah Info");
        tambah.setFont(tambah.getFont().deriveFont(Font.BOLD));
        tambah.addActionListener(e -> bukaForm());

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.add(cari);
        kiri.add(new JLabel("Jenjang:"));
        kiri.add(filterJenjang);
        kiri.add(new JLabel("Kategori:"));
        kiri.add(filterKategori);
        kiri.add(reset);
        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        atas.add(kiri, BorderLayout.WEST);
        atas.add(tambah, BorderLayout.EAST);

        aturTabel();
        JScrollPane scrollTabel = new JScrollPane(table);
        scrollTabel.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, GARIS));

        JSplitPane tengah = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollTabel, detail);
        tengah.setResizeWeight(0.8);
        tengah.setDividerLocation(830);
        tengah.setBorder(null);

        jumlah.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(jumlah, BorderLayout.SOUTH);
        setSize(1150, 640);
        setMinimumSize(new Dimension(900, 480));
        setLocationRelativeTo(null);
    }

    private void aturTabel() {
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(GARIS);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setPreferredScrollableViewportSize(new Dimension(830, 400));
        table.setAutoCreateRowSorter(false); // urutan sudah dari service (deadline terdekat)
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new StatusRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                detail.tampilkan(row < 0 ? null : tableModel.getAt(row));
            }
        });
        for (int i = 0; i < LEBAR_KOLOM.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(LEBAR_KOLOM[i]);
        }
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setFont(header.getFont().deriveFont(Font.BOLD));
        if (header.getDefaultRenderer() instanceof DefaultTableCellRenderer) {
            ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        }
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

    /**
     * Muat ulang daftar sesuai pencarian + filter. Baris yang sedang dipilih (atau
     * idPilih) tetap terpilih.
     */
    private void muatUlang(String idPilih) {
        if (menahan)
            return;
        if (idPilih == null && table.getSelectedRow() >= 0) {
            idPilih = tableModel.getAt(table.getSelectedRow()).getId();
        }
        Jenjang j = filterJenjang.getSelectedItem() instanceof Jenjang ? (Jenjang) filterJenjang.getSelectedItem()
                : null;
        Kategori k = filterKategori.getSelectedItem() instanceof Kategori ? (Kategori) filterKategori.getSelectedItem()
                : null;
        boolean adaFilter = !cari.getText().trim().isEmpty() || j != null || k != null;
        pesanKosong = adaFilter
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
        tableModel.setData(daftar);

        int idx = idPilih == null ? -1 : tableModel.indexOfId(idPilih);
        if (idx >= 0) {
            table.setRowSelectionInterval(idx, idx);
            table.scrollRectToVisible(table.getCellRect(idx, 0, true));
        } else {
            detail.tampilkan(null);
        }

        int segera = 0;
        for (Beasiswa b : daftar)
            if (b.isSegeraTutup())
                segera++;
        jumlah.setText(daftar.size() + " info ditampilkan" + (segera > 0 ? "  ·  " + segera + " segera tutup" : ""));
    }

    private void resetFilter() {
        menahan = true;
        cari.setText("");
        filterJenjang.setSelectedIndex(0);
        filterKategori.setSelectedIndex(0);
        menahan = false;
    }

    private void bukaForm() {
        FormBeasiswaDialog dialog = new FormBeasiswaDialog(this, service, penarik, pengirimTerakhir);
        dialog.setVisible(true);
        if (dialog.isTersimpan()) {
            pengirimTerakhir = dialog.getNamaPengirim();
            resetFilter(); // supaya info baru pasti tampil, lalu langsung terpilih
            muatUlang(dialog.getHasil().getId());
        }
    }

    /** Tulisan abu-abu di tengah tabel saat tidak ada baris. */
    private void gambarPesanKosong(Graphics g, JComponent c) {
        if (tableModel.getRowCount() > 0 || pesanKosong.isEmpty())
            return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(ABU);
        FontMetrics fm = g2.getFontMetrics();
        int y = 70;
        for (String baris : pesanKosong.split("\n")) {
            g2.drawString(baris, (c.getWidth() - fm.stringWidth(baris)) / 2, y);
            y += fm.getHeight() + 4;
        }
        g2.dispose();
    }

    /**
     * Baris selang-seling, abu-abu untuk info yang sudah lewat, kolom status tebal
     * (merah jika segera tutup).
     */
    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            Beasiswa b = tableModel.getAt(row);
            setFont(t.getFont().deriveFont(col == 5 ? Font.BOLD : Font.PLAIN));
            if (!selected) {
                setBackground(row % 2 == 0 ? t.getBackground() : ZEBRA);
                setForeground(b.isLewat() ? ABU : b.isSegeraTutup() && col == 5 ? MERAH : t.getForeground());
            }
            return this;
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
