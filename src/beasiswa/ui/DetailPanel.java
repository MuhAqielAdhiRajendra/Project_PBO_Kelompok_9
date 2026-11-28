package beasiswa.ui;

import beasiswa.model.Beasiswa;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.time.format.DateTimeFormatter;

/** Panel kanan: menampilkan semua field dari info yang dipilih. */
public class DetailPanel extends JPanel {
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final String[] LABEL = {"Penyelenggara", "Jenjang", "Kategori", "Deadline", "Status",
            "Link", "Diposting oleh", "Diposting pada"};

    private final JLabel judul = new JLabel("Pilih info di tabel");
    private final JLabel[] nilai = new JLabel[LABEL.length];
    private final JTextArea deskripsi = new JTextArea();
    private final JButton bukaLink = new JButton("Buka Link Pendaftaran");
    private final JPanel isi = new JPanel(new GridBagLayout());
    private final JScrollPane scroll = new JScrollPane(deskripsi);
    private String link;

    public DetailPanel() {
        super(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));

        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(2, 0, 2, 12);
        for (int i = 0; i < LABEL.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            JLabel l = new JLabel(LABEL[i]);
            l.setForeground(Color.GRAY);
            isi.add(l, c);
            c.gridx = 1;
            c.weightx = 1;
            nilai[i] = new JLabel();
            isi.add(nilai[i], c);
        }

        deskripsi.setEditable(false);
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);
        deskripsi.setFont(UIManager.getFont("Label.font"));
        scroll.setBorder(BorderFactory.createTitledBorder("Deskripsi"));

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.add(isi, BorderLayout.NORTH);
        tengah.add(scroll, BorderLayout.CENTER);

        bukaLink.addActionListener(e -> bukaBrowser());

        add(judul, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bukaLink, BorderLayout.SOUTH);
        tampilkan(null);
    }

    public void tampilkan(Beasiswa b) {
        isi.setVisible(b != null);
        scroll.setVisible(b != null);
        bukaLink.setVisible(false);
        if (b == null) {
            judul.setText("Pilih info di tabel");
            return;
        }
        judul.setText(b.getNamaBeasiswa());
        link = b.getLink();
        String[] v = {b.getPenyelenggara(), b.getJenjang().toString(), b.getKategori().toString(),
                b.getDeadline().format(BeasiswaTableModel.TGL), BeasiswaTableModel.status(b),
                link == null ? "-" : link, b.getNamaPengirim(), b.getDibuatPada().format(WAKTU)};
        for (int i = 0; i < v.length; i++) nilai[i].setText(v[i]);
        deskripsi.setText(b.getDeskripsi() == null ? "-" : b.getDeskripsi());
        deskripsi.setCaretPosition(0);
        bukaLink.setVisible(link != null);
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
