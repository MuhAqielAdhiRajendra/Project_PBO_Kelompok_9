package beasiswa.ui;

import beasiswa.model.Beasiswa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import java.util.function.Consumer;

/**
 * Kumpulan kartu dalam grid 1 sampai 4 kolom (menyesuaikan lebar jendela).
 * Dipasang di JScrollPane: lebarnya mengikuti jendela, tingginya bertambah
 * sesuai jumlah kartu sehingga bisa di-scroll ke bawah.
 */
public class PanelKartu extends JPanel implements Scrollable {
    private static final int JARAK = 16;
    private static final int LEBAR_MIN_KARTU = 260;
    private static final int KOLOM_MAKS = 4;

    private final JPanel grid = new JPanel(new GridLayout(0, 3, JARAK, JARAK));
    private int kolom = 3;

    public PanelKartu() {
        super(new BorderLayout());
        setBackground(Tampilan.LATAR);
        setBorder(BorderFactory.createEmptyBorder(JARAK, JARAK, JARAK, JARAK));
        grid.setOpaque(false);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int baru = kolomUntuk(getWidth());
                if (baru != kolom) {
                    kolom = baru;
                    grid.setLayout(new GridLayout(0, kolom, JARAK, JARAK));
                    revalidate();
                }
            }
        });
    }

    /** Kolom sebanyak mungkin selama tiap kartu tetap selebar LEBAR_MIN_KARTU (minimal 1, maksimal 4). */
    public static int kolomUntuk(int lebarPanel) {
        int muat = (lebarPanel - 2 * JARAK + JARAK) / (LEBAR_MIN_KARTU + JARAK);
        return Math.max(1, Math.min(KOLOM_MAKS, muat));
    }

    /** Ganti isi dengan kartu untuk daftar ini; jika kosong, tampilkan pesan. */
    public void tampilkan(List<Beasiswa> daftar, Consumer<Beasiswa> saatDibuka, String pesanKosong) {
        removeAll();
        grid.removeAll();
        if (daftar.isEmpty()) {
            String html = "<html><div style='text-align:center'>" + pesanKosong.replace("\n", "<br>") + "</div></html>";
            JLabel pesan = new JLabel(html, SwingConstants.CENTER);
            pesan.setForeground(Tampilan.TEKS_PUDAR);
            pesan.setBorder(BorderFactory.createEmptyBorder(80, 0, 0, 0));
            add(pesan, BorderLayout.CENTER);
        } else {
            for (Beasiswa b : daftar)
                grid.add(new KartuBeasiswa(b, saatDibuka));
            add(grid, BorderLayout.NORTH);
        }
        revalidate();
        repaint();
    }

    /** Gulir sampai kartu dengan id ini terlihat (jika ada di daftar). */
    public void gulirKe(String id) {
        // tunggu tata letak selesai dulu, baru posisi kartu bisa dibaca
        SwingUtilities.invokeLater(() -> {
            for (Component c : grid.getComponents()) {
                if (c instanceof KartuBeasiswa && ((KartuBeasiswa) c).getBeasiswa().getId().equals(id)) {
                    scrollRectToVisible(SwingUtilities.convertRectangle(grid, c.getBounds(), this));
                    return;
                }
            }
        });
    }

    // --- Scrollable: lebar mengikuti jendela, scroll hanya vertikal ---

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 32;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return visibleRect.height - 32;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
