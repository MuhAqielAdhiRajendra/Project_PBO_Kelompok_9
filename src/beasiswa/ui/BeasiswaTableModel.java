package beasiswa.ui;

import beasiswa.model.Beasiswa;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BeasiswaTableModel extends AbstractTableModel {
    static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final String[] KOLOM = { "Nama Beasiswa", "Penyelenggara", "Jenjang", "Kategori", "Deadline",
            "Status" };

    private List<Beasiswa> data = new ArrayList<>();

    public void setData(List<Beasiswa> data) {
        this.data = data;
        fireTableDataChanged();
    }

    public Beasiswa getAt(int row) {
        return data.get(row);
    }

    /**
     * Posisi baris untuk id tertentu, atau -1 jika tidak ada di daftar yang sedang
     * tampil.
     */
    public int indexOfId(String id) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId().equals(id))
                return i;
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int col) {
        return KOLOM[col];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Beasiswa b = data.get(row);
        switch (col) {
            case 0:
                return b.getNamaBeasiswa();
            case 1:
                return b.getPenyelenggara();
            case 2:
                return b.getJenjang();
            case 3:
                return b.getKategori();
            case 4:
                return b.getDeadline().format(TGL);
            default:
                return status(b);
        }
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
}
