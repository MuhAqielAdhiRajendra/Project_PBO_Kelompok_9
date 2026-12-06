package beasiswa.ui;

import beasiswa.model.Beasiswa;

import java.awt.*;
import java.time.format.DateTimeFormatter;

/** Warna, format tanggal, dan teks status yang dipakai bersama oleh semua kelas di paket ui. */
final class Tampilan {
    static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd MMM yyyy");

    static final Color LATAR = new Color(0xF5F5F7);
    static final Color KARTU = Color.WHITE;
    static final Color GARIS = new Color(0xE1E1E6);
    static final Color TEKS = new Color(0x1D1D1F);
    static final Color TEKS_PUDAR = new Color(0x6E6E73);
    static final Color AKSEN = new Color(0x0071E3);

    static final Color HIJAU = new Color(0x2E7D32);
    static final Color HIJAU_MUDA = new Color(0xE8F5E9);
    static final Color MERAH = new Color(0xC62828);
    static final Color MERAH_MUDA = new Color(0xFDECEA);
    static final Color ABU_MUDA = new Color(0xEDEDF0);

    private Tampilan() {
    }

    static String status(Beasiswa b) {
        long sisa = b.sisaHari();
        if (sisa < 0)
            return "Sudah lewat";
        if (sisa == 0)
            return "Segera tutup (hari ini)";
        if (sisa <= 7)
            return "Segera tutup (" + sisa + " hari)";
        return sisa + " hari lagi";
    }

    /** Warna teks status: abu-abu jika lewat, merah jika segera tutup, selain itu hijau. */
    static Color warnaStatus(Beasiswa b) {
        return b.isLewat() ? TEKS_PUDAR : b.isSegeraTutup() ? MERAH : HIJAU;
    }

    static Color latarStatus(Beasiswa b) {
        return b.isLewat() ? ABU_MUDA : b.isSegeraTutup() ? MERAH_MUDA : HIJAU_MUDA;
    }

    /** Ukuran yang diinginkan, dikecilkan bila perlu supaya muat di layar tempat owner berada (tanpa taskbar). */
    static Dimension muatDiLayar(Component owner, int lebar, int tinggi) {
        GraphicsConfiguration gc = owner != null && owner.getGraphicsConfiguration() != null
                ? owner.getGraphicsConfiguration()
                : GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
        Rectangle layar = gc.getBounds();
        Insets taskbar = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        int maksLebar = layar.width - taskbar.left - taskbar.right - 40;
        int maksTinggi = layar.height - taskbar.top - taskbar.bottom - 40;
        return new Dimension(Math.min(lebar, maksLebar), Math.min(tinggi, maksTinggi));
    }

    /** Warna sebagai teks "#RRGGBB" untuk dipakai di HTML. */
    static String hex(Color c) {
        return String.format("#%06X", c.getRGB() & 0xFFFFFF);
    }
}
