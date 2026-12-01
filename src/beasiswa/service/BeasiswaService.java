package beasiswa.service;

import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;
import beasiswa.repository.BeasiswaRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class BeasiswaService {
    private final BeasiswaRepository repository;

    public BeasiswaService(BeasiswaRepository repository) {
        this.repository = repository;
    }

    public Beasiswa tambah(String namaPengirim, String namaBeasiswa, String penyelenggara, LocalDate deadline,
                           Jenjang jenjang, Kategori kategori, String link, String deskripsi)
            throws ValidasiException, IOException {
        List<String> salah = new ArrayList<>();
        if (kosong(namaPengirim)) salah.add("Nama pengirim wajib diisi.");
        if (kosong(namaBeasiswa)) salah.add("Nama beasiswa wajib diisi.");
        if (kosong(penyelenggara)) salah.add("Penyelenggara wajib diisi.");
        if (deadline == null) salah.add("Deadline wajib diisi.");
        else if (deadline.isBefore(LocalDate.now())) salah.add("Deadline tidak boleh tanggal yang sudah lewat.");
        if (jenjang == null) salah.add("Jenjang wajib dipilih.");
        if (kategori == null) salah.add("Kategori wajib dipilih.");
        if (!kosong(link) && !link.trim().toLowerCase(Locale.ROOT).matches("^https?://\\S+$"))
            salah.add("Link harus diawali http:// atau https://");
        if (!salah.isEmpty()) throw new ValidasiException(String.join("\n", salah));

        Beasiswa b = new Beasiswa(UUID.randomUUID().toString(), namaPengirim.trim(), namaBeasiswa.trim(),
                penyelenggara.trim(), deadline, jenjang, kategori,
                kosong(link) ? null : link.trim(), kosong(deskripsi) ? null : deskripsi.trim(),
                LocalDateTime.now());
        repository.simpan(b);
        return b;
    }

    /**
     * Cari + filter, urut deadline terdekat; yang sudah lewat ditaruh paling bawah.
     * jenjang/kategori berisi pilihan yang dicentang; null atau kosong = semua.
     */
    public List<Beasiswa> cari(String kataKunci, Set<Jenjang> jenjang, Set<Kategori> kategori) throws IOException {
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        return repository.ambilSemua().stream()
                .filter(b -> tanpaFilter(jenjang) || jenjang.contains(b.getJenjang()))
                .filter(b -> tanpaFilter(kategori) || kategori.contains(b.getKategori()))
                .filter(b -> kunci.isEmpty() || cocok(b, kunci))
                .sorted(Comparator.comparing(Beasiswa::isLewat).thenComparing(Beasiswa::getDeadline))
                .collect(Collectors.toList());
    }

    private static boolean tanpaFilter(Set<?> pilihan) {
        return pilihan == null || pilihan.isEmpty();
    }

    private static boolean cocok(Beasiswa b, String kunci) {
        return berisi(b.getNamaBeasiswa(), kunci) || berisi(b.getPenyelenggara(), kunci)
                || berisi(b.getDeskripsi(), kunci) || berisi(b.getNamaPengirim(), kunci);
    }

    private static boolean berisi(String teks, String kunci) {
        return teks != null && teks.toLowerCase(Locale.ROOT).contains(kunci);
    }

    private static boolean kosong(String s) {
        return s == null || s.trim().isEmpty();
    }
}
