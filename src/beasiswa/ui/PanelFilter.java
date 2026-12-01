package beasiswa.ui;

import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Panel kiri: filter berupa checklist jenjang dan kategori. Boleh mencentang
 * lebih dari satu; tidak ada yang dicentang berarti tampilkan semua.
 */
public class PanelFilter extends JPanel {
    private final Map<Jenjang, JCheckBox> kotakJenjang = new EnumMap<>(Jenjang.class);
    private final Map<Kategori, JCheckBox> kotakKategori = new EnumMap<>(Kategori.class);

    /**
     * saatBerubah dipanggil setiap kali ada kotak yang dicentang/dilepas;
     * saatReset dipanggil saat tombol Reset ditekan (centang sudah dilepas sebelumnya).
     */
    public PanelFilter(Runnable saatBerubah, Runnable saatReset) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tampilan.KARTU);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tampilan.GARIS),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        add(judul("Filter", 16, Font.BOLD, Tampilan.TEKS));
        add(Box.createVerticalStrut(4));
        add(judul("Kosong = tampilkan semua", 12, Font.PLAIN, Tampilan.TEKS_PUDAR));

        add(Box.createVerticalStrut(20));
        add(judul("JENJANG", 11, Font.BOLD, Tampilan.TEKS_PUDAR));
        add(Box.createVerticalStrut(6));
        for (Jenjang j : Jenjang.values()) {
            JCheckBox kotak = kotak(j.toString(), saatBerubah);
            kotakJenjang.put(j, kotak);
            add(kotak);
        }

        add(Box.createVerticalStrut(20));
        add(judul("KATEGORI", 11, Font.BOLD, Tampilan.TEKS_PUDAR));
        add(Box.createVerticalStrut(6));
        for (Kategori k : Kategori.values()) {
            JCheckBox kotak = kotak(k.toString(), saatBerubah);
            kotakKategori.put(k, kotak);
            add(kotak);
        }

        add(Box.createVerticalStrut(20));
        JButton reset = new JButton("Reset");
        reset.setToolTipText("Hapus kata kunci dan semua centang");
        reset.setAlignmentX(LEFT_ALIGNMENT);
        reset.addActionListener(e -> {
            kosongkan();
            saatReset.run();
        });
        add(reset);
        add(Box.createVerticalGlue());

        setPreferredSize(new Dimension(220, 100));
        setMinimumSize(new Dimension(200, 100));
    }

    public Set<Jenjang> jenjangDipilih() {
        Set<Jenjang> hasil = EnumSet.noneOf(Jenjang.class);
        for (Map.Entry<Jenjang, JCheckBox> e : kotakJenjang.entrySet())
            if (e.getValue().isSelected())
                hasil.add(e.getKey());
        return hasil;
    }

    public Set<Kategori> kategoriDipilih() {
        Set<Kategori> hasil = EnumSet.noneOf(Kategori.class);
        for (Map.Entry<Kategori, JCheckBox> e : kotakKategori.entrySet())
            if (e.getValue().isSelected())
                hasil.add(e.getKey());
        return hasil;
    }

    /** Lepas semua centang tanpa memanggil saatBerubah. */
    public void kosongkan() {
        for (JCheckBox k : kotakJenjang.values())
            k.setSelected(false);
        for (JCheckBox k : kotakKategori.values())
            k.setSelected(false);
    }

    private static JCheckBox kotak(String teks, Runnable saatBerubah) {
        JCheckBox k = new JCheckBox(teks);
        k.setOpaque(false);
        k.setForeground(Tampilan.TEKS);
        k.setAlignmentX(LEFT_ALIGNMENT);
        k.addActionListener(e -> saatBerubah.run());
        return k;
    }

    private static JLabel judul(String teks, int ukuran, int gaya, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(gaya, (float) ukuran));
        l.setForeground(warna);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
}
