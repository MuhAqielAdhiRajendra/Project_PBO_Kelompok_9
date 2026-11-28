package beasiswa.ui;

import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;
import beasiswa.service.BeasiswaService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private static final String SEMUA = "Semua";
    private static final Color MERAH = new Color(0xC62828);

    private final BeasiswaService service;
    private final BeasiswaTableModel tableModel = new BeasiswaTableModel();
    private final JTable table = new JTable(tableModel);
    private final DetailPanel detail = new DetailPanel();
    private final JTextField cari = new JTextField(20);
    private final JComboBox<Object> filterJenjang = new JComboBox<>();
    private final JComboBox<Object> filterKategori = new JComboBox<>();
    private final JLabel jumlah = new JLabel();
    private String pengirimTerakhir = "";

    public MainFrame(BeasiswaService service) {
        super("Info Beasiswa");
        this.service = service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        filterJenjang.addItem(SEMUA);
        for (Jenjang j : Jenjang.values()) filterJenjang.addItem(j);
        filterJenjang.setPrototypeDisplayValue("Semua   ");
        filterKategori.addItem(SEMUA);
        for (Kategori k : Kategori.values()) filterKategori.addItem(k);

        JButton tambah = new JButton("+ Tambah Info");
        tambah.addActionListener(e -> bukaForm());
        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { muatUlang(); }
            public void removeUpdate(DocumentEvent e) { muatUlang(); }
            public void changedUpdate(DocumentEvent e) { muatUlang(); }
        });
        filterJenjang.addActionListener(e -> muatUlang());
        filterKategori.addActionListener(e -> muatUlang());

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        atas.add(new JLabel("Cari:"));
        atas.add(cari);
        atas.add(new JLabel("Jenjang:"));
        atas.add(filterJenjang);
        atas.add(new JLabel("Kategori:"));
        atas.add(filterKategori);
        atas.add(tambah);

        table.setRowHeight(24);
        table.setAutoCreateRowSorter(false); // urutan sudah dari service (deadline terdekat)
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new StatusRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                detail.tampilkan(row < 0 ? null : tableModel.getAt(row));
            }
        });

        JSplitPane tengah = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), detail);
        tengah.setResizeWeight(0.65);

        jumlah.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(jumlah, BorderLayout.SOUTH);
        setSize(1100, 600);
        setLocationRelativeTo(null);
    }

    /** Dipanggil sekali saat aplikasi dibuka. File hilang/rusak tidak membuat aplikasi crash. */
    public void muatAwal() {
        muatUlang();
    }

    private void muatUlang() {
        Jenjang j = filterJenjang.getSelectedItem() instanceof Jenjang ? (Jenjang) filterJenjang.getSelectedItem() : null;
        Kategori k = filterKategori.getSelectedItem() instanceof Kategori ? (Kategori) filterKategori.getSelectedItem() : null;
        try {
            tableModel.setData(service.cari(cari.getText(), j, k));
        } catch (IOException ex) {
            tableModel.setData(new ArrayList<>());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memuat data", JOptionPane.WARNING_MESSAGE);
        }
        jumlah.setText(tableModel.getRowCount() + " info ditampilkan");
        detail.tampilkan(null);
    }

    private void bukaForm() {
        FormBeasiswaDialog dialog = new FormBeasiswaDialog(this, service, pengirimTerakhir);
        dialog.setVisible(true);
        if (dialog.isTersimpan()) {
            pengirimTerakhir = dialog.getNamaPengirim();
            muatUlang();
        }
    }

    /** Merah untuk "segera tutup", abu-abu redup untuk yang sudah lewat. */
    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            if (!selected) {
                Beasiswa b = tableModel.getAt(row);
                setForeground(b.isLewat() ? Color.GRAY : b.isSegeraTutup() && col == 5 ? MERAH : t.getForeground());
            }
            return this;
        }
    }
}
