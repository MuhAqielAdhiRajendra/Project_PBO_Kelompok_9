package beasiswa.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Beasiswa {
    private String id;
    private String namaPengirim;
    private String namaBeasiswa;
    private String penyelenggara;
    private LocalDate deadline;
    private Jenjang jenjang;
    private Kategori kategori;
    private String link;
    private String deskripsi;
    private LocalDateTime dibuatPada;

    public Beasiswa(String id, String namaPengirim, String namaBeasiswa, String penyelenggara,
                    LocalDate deadline, Jenjang jenjang, Kategori kategori,
                    String link, String deskripsi, LocalDateTime dibuatPada) {
        this.id = id;
        this.namaPengirim = namaPengirim;
        this.namaBeasiswa = namaBeasiswa;
        this.penyelenggara = penyelenggara;
        this.deadline = deadline;
        this.jenjang = jenjang;
        this.kategori = kategori;
        this.link = link;
        this.deskripsi = deskripsi;
        this.dibuatPada = dibuatPada;
    }

    /** Sisa hari menuju deadline; negatif berarti sudah lewat. */
    public long sisaHari() {
        return ChronoUnit.DAYS.between(LocalDate.now(), deadline);
    }

    public boolean isSegeraTutup() {
        long sisa = sisaHari();
        return sisa >= 0 && sisa <= 7;
    }

    public boolean isLewat() {
        return sisaHari() < 0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNamaPengirim() { return namaPengirim; }
    public void setNamaPengirim(String namaPengirim) { this.namaPengirim = namaPengirim; }
    public String getNamaBeasiswa() { return namaBeasiswa; }
    public void setNamaBeasiswa(String namaBeasiswa) { this.namaBeasiswa = namaBeasiswa; }
    public String getPenyelenggara() { return penyelenggara; }
    public void setPenyelenggara(String penyelenggara) { this.penyelenggara = penyelenggara; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public Jenjang getJenjang() { return jenjang; }
    public void setJenjang(Jenjang jenjang) { this.jenjang = jenjang; }
    public Kategori getKategori() { return kategori; }
    public void setKategori(Kategori kategori) { this.kategori = kategori; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public LocalDateTime getDibuatPada() { return dibuatPada; }
    public void setDibuatPada(LocalDateTime dibuatPada) { this.dibuatPada = dibuatPada; }
}
