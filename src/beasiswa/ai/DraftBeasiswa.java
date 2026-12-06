package beasiswa.ai;

import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;

import java.time.LocalDate;

/** Hasil tebakan AI. Field yang tidak ditemukan bernilai null dan tidak mengisi form. */
public class DraftBeasiswa {
    private final String namaBeasiswa;
    private final String penyelenggara;
    private final LocalDate deadline;
    private final Jenjang jenjang;
    private final Kategori kategori;
    private final String deskripsi;

    public DraftBeasiswa(String namaBeasiswa, String penyelenggara, LocalDate deadline,
                         Jenjang jenjang, Kategori kategori, String deskripsi) {
        this.namaBeasiswa = namaBeasiswa;
        this.penyelenggara = penyelenggara;
        this.deadline = deadline;
        this.jenjang = jenjang;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
    }

    public String getNamaBeasiswa() { return namaBeasiswa; }
    public String getPenyelenggara() { return penyelenggara; }
    public LocalDate getDeadline() { return deadline; }
    public Jenjang getJenjang() { return jenjang; }
    public Kategori getKategori() { return kategori; }
    public String getDeskripsi() { return deskripsi; }
}
