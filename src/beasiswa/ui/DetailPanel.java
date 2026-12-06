package beasiswa.ui;

import beasiswa.model.Beasiswa;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.time.format.DateTimeFormatter;

/**
 * Menampilkan semua field dari satu info (dibuka dalam dialog saat kartu diklik).
 * Isinya HTML sederhana di JEditorPane supaya teks panjang (nama, link,
 * deskripsi) otomatis turun baris.
 */
public class DetailPanel extends JPanel {
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final String ABU = Tampilan.hex(Tampilan.TEKS_PUDAR);

    private final JEditorPane isi = new JEditorPane();
    private final JButton bukaLink = new JButton("Buka Link Pendaftaran");
    private final JPanel bawah = new JPanel(new BorderLayout());
    private String link;

    public DetailPanel() {
        super(new BorderLayout());
        setBackground(Tampilan.KARTU);
        setPreferredSize(new Dimension(340, 100));
        setMinimumSize(new Dimension(280, 100));

        isi.setContentType("text/html");
        isi.setEditable(false);
        isi.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        isi.setBackground(Tampilan.KARTU);
        isi.setForeground(Tampilan.TEKS);
        isi.setMargin(new Insets(20, 20, 16, 20));

        bukaLink.setFont(bukaLink.getFont().deriveFont(Font.BOLD));
        bukaLink.addActionListener(e -> bukaBrowser());
        bawah.setBackground(Tampilan.KARTU);
        bawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tampilan.GARIS),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        bawah.add(bukaLink, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        tampilkan(null);
    }

    public void tampilkan(Beasiswa b) {
        link = b == null ? null : b.getLink();
        bawah.setVisible(link != null);
        bukaLink.setToolTipText(link);
        isi.setText(b == null ? kosong() : html(b));
        isi.setCaretPosition(0);
    }

    private static String kosong() {
        return "<html><body><p align='center'><br><br><font color='" + ABU
                + "'>Pilih info untuk melihat detailnya.</font></p></body></html>";
    }

    private static String html(Beasiswa b) {
        String warna = Tampilan.hex(Tampilan.warnaStatus(b));
        StringBuilder sb = new StringBuilder("<html><body>");
        // chip status di atas judul, sama seperti di kartu (HTML Swing tidak mendukung sudut bulat)
        sb.append("<table cellspacing='0' cellpadding='4'><tr><td bgcolor='").append(Tampilan.hex(Tampilan.latarStatus(b)))
                .append("'><b><font color='").append(warna).append("'>&nbsp;").append(esc(Tampilan.status(b)))
                .append("&nbsp;</font></b></td></tr></table>");
        sb.append("<h2 style='margin-top:8'>").append(esc(b.getNamaBeasiswa())).append("</h2>");
        sb.append("<table width='100%' cellspacing='0' cellpadding='3'>");
        baris(sb, "Penyelenggara", esc(b.getPenyelenggara()));
        baris(sb, "Jenjang", esc(b.getJenjang().toString()));
        baris(sb, "Kategori", esc(b.getKategori().toString()));
        baris(sb, "Deadline", esc(b.getDeadline().format(Tampilan.TGL)));
        baris(sb, "Link", b.getLink() == null ? "-" : esc(ringkasLink(b.getLink())));
        baris(sb, "Diposting oleh", esc(b.getNamaPengirim()));
        baris(sb, "Diposting pada", esc(b.getDibuatPada().format(WAKTU)));
        sb.append("</table>");
        sb.append("<p><font color='").append(ABU).append("'>Deskripsi</font><br>")
                .append(b.getDeskripsi() == null ? "-" : esc(b.getDeskripsi())).append("</p>");
        return sb.append("</body></html>").toString();
    }

    private static void baris(StringBuilder sb, String label, String nilai) {
        sb.append("<tr><td width='105' valign='top'><font color='").append(ABU).append("'>")
                .append(label).append("</font></td><td valign='top'>").append(nilai).append("</td></tr>");
    }

    /**
     * URL panjang tidak bisa turun baris di HTML Swing, jadi tampilkan domainnya
     * saja (link lengkap ada di tombol).
     */
    private static String ringkasLink(String url) {
        try {
            String host = new URI(url).getHost();
            if (host != null)
                return host;
        } catch (Exception ignored) {
            // lanjut ke pemotongan biasa
        }
        return url.length() > 30 ? url.substring(0, 30) + "..." : url;
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("\r", "").replace("\n", "<br>");
    }

    private void bukaBrowser() {
        try {
            Desktop.getDesktop().browse(new URI(link));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tidak bisa membuka link:\n" + link,
                    "Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }
}
