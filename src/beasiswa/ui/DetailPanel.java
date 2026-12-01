package beasiswa.ui;

import beasiswa.model.Beasiswa;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.time.format.DateTimeFormatter;

/**
 * Panel kanan: menampilkan semua field dari info yang dipilih.
 * Isinya HTML sederhana di JEditorPane supaya teks panjang (nama, link,
 * deskripsi) otomatis turun baris.
 */
public class DetailPanel extends JPanel {
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final String MERAH = "#C62828";
    private static final String HIJAU = "#2E7D32";
    private static final String ABU = "#757575";

    private final JEditorPane isi = new JEditorPane();
    private final JButton bukaLink = new JButton("Buka Link Pendaftaran");
    private String link;

    public DetailPanel() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setPreferredSize(new Dimension(340, 100));
        setMinimumSize(new Dimension(280, 100));

        isi.setContentType("text/html");
        isi.setEditable(false);
        isi.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        isi.setMargin(new Insets(10, 12, 10, 12));

        bukaLink.addActionListener(e -> bukaBrowser());

        add(new JScrollPane(isi), BorderLayout.CENTER);
        add(bukaLink, BorderLayout.SOUTH);
        tampilkan(null);
    }

    public void tampilkan(Beasiswa b) {
        link = b == null ? null : b.getLink();
        bukaLink.setVisible(link != null);
        bukaLink.setToolTipText(link);
        isi.setText(b == null ? kosong() : html(b));
        isi.setCaretPosition(0);
    }

    private static String kosong() {
        return "<html><body><p align='center'><br><br><font color='" + ABU
                + "'>Pilih info di tabel untuk melihat detailnya.</font></p></body></html>";
    }

    private static String html(Beasiswa b) {
        String warna = b.isLewat() ? ABU : b.isSegeraTutup() ? MERAH : HIJAU;
        StringBuilder sb = new StringBuilder("<html><body>");
        sb.append("<h2 style='margin-top:0'>").append(esc(b.getNamaBeasiswa())).append("</h2>");
        sb.append("<p style='margin-top:0'><b><font color='").append(warna).append("'>")
                .append(esc(BeasiswaTableModel.status(b))).append("</font></b></p>");
        sb.append("<table width='100%' cellspacing='0' cellpadding='3'>");
        baris(sb, "Penyelenggara", esc(b.getPenyelenggara()));
        baris(sb, "Jenjang", esc(b.getJenjang().toString()));
        baris(sb, "Kategori", esc(b.getKategori().toString()));
        baris(sb, "Deadline", esc(b.getDeadline().format(BeasiswaTableModel.TGL)));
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
