package beasiswa.ui;

import beasiswa.model.Beasiswa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/**
 * Satu kotak info beasiswa. Seluruh kotak bisa diklik, tombol "Lihat Detail"
 * hanya penegas. Semua baris satu baris (teks panjang dipotong "..." dan
 * lengkapnya ada di tooltip) supaya tinggi semua kartu sama.
 */
public class KartuBeasiswa extends JPanel {
    private static final int SUDUT = 16;

    private final Beasiswa beasiswa;
    private boolean sorot; // pointer sedang di atas kartu

    public KartuBeasiswa(Beasiswa b, Consumer<Beasiswa> saatDibuka) {
        this.beasiswa = b;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Color judulWarna = b.isLewat() ? Tampilan.TEKS_PUDAR : Tampilan.TEKS;

        JLabel judul = teks(b.getNamaBeasiswa(), 16, Font.BOLD, judulWarna);
        judul.setToolTipText(b.getNamaBeasiswa());
        JLabel penyelenggara = teks(b.getPenyelenggara(), 13, Font.PLAIN, Tampilan.TEKS_PUDAR);
        penyelenggara.setToolTipText(b.getPenyelenggara());
        String jenisTeks = b.getJenjang() + "  ·  " + b.getKategori();
        JLabel jenis = teks(jenisTeks, 13, Font.PLAIN, Tampilan.TEKS);
        jenis.setToolTipText(jenisTeks);
        JLabel deadline = teks("Deadline  " + b.getDeadline().format(Tampilan.TGL), 13, Font.PLAIN, Tampilan.TEKS_PUDAR);

        JButton lihat = new JButton("Lihat Detail");
        lihat.setAlignmentX(LEFT_ALIGNMENT);
        lihat.setMaximumSize(new Dimension(Integer.MAX_VALUE, lihat.getPreferredSize().height));
        lihat.addActionListener(e -> saatDibuka.accept(b));

        add(new Chip(Tampilan.status(b), Tampilan.warnaStatus(b), Tampilan.latarStatus(b)));
        add(Box.createVerticalStrut(12));
        add(judul);
        add(Box.createVerticalStrut(2));
        add(penyelenggara);
        add(Box.createVerticalStrut(12));
        add(jenis);
        add(Box.createVerticalStrut(4));
        add(deadline);
        add(Box.createVerticalStrut(16));
        add(lihat);

        // Umpan balik langsung saat pointer masuk/keluar; buka detail saat klik dilepas di dalam kartu.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                aturSorot(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // keluar ke tombol di dalam kartu tidak dihitung keluar
                aturSorot(getMousePosition(true) != null);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (contains(e.getPoint()))
                    saatDibuka.accept(b);
            }
        });
    }

    public Beasiswa getBeasiswa() {
        return beasiswa;
    }

    private void aturSorot(boolean nilai) {
        if (sorot != nilai) {
            sorot = nilai;
            repaint();
        }
    }

    private static JLabel teks(String isi, int ukuran, int gaya, Color warna) {
        JLabel l = new JLabel(isi);
        l.setFont(l.getFont().deriveFont(gaya, (float) ukuran));
        l.setForeground(warna);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D.Float bentuk = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, SUDUT, SUDUT);
        g2.setColor(Tampilan.KARTU);
        g2.fill(bentuk);
        g2.setColor(sorot ? Tampilan.AKSEN : Tampilan.GARIS);
        g2.draw(bentuk);
        g2.dispose();
    }

    /** Label kecil berlatar bulat untuk status deadline. */
    private static class Chip extends JLabel {
        Chip(String isi, Color teks, Color latar) {
            super(isi);
            setFont(getFont().deriveFont(Font.BOLD, 12f));
            setForeground(teks);
            setBackground(latar);
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
            setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
