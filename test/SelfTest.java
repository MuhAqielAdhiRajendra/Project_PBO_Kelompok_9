import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;
import beasiswa.repository.FileBeasiswaRepository;
import beasiswa.repository.InMemoryBeasiswaRepository;
import beasiswa.service.BeasiswaService;
import beasiswa.service.ValidasiException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

/** Jalankan: java -ea -cp build;test-build SelfTest */
public class SelfTest {
    public static void main(String[] args) throws Exception {
        LocalDate now = LocalDate.now();

        // validasi + urut deadline + filter (tanpa file)
        BeasiswaService s = new BeasiswaService(new InMemoryBeasiswaRepository());
        s.tambah("Ani", "LPDP", "Kemenkeu", now.plusDays(20), Jenjang.S2, Kategori.PENUH_LUAR, "https://lpdp.go.id", null);
        s.tambah("Budi", "KIP", "Kemendikbud", now.plusDays(3), Jenjang.S1, Kategori.PENUH_DALAM, "", "biaya hidup");
        assert s.cari("", null, null).get(0).getNamaBeasiswa().equals("KIP") : "harus urut deadline";
        assert s.cari("lpdp", null, null).size() == 1;
        assert s.cari("", EnumSet.of(Jenjang.S1), null).size() == 1;
        assert s.cari("", EnumSet.of(Jenjang.S1, Jenjang.S2), null).size() == 2 : "beberapa jenjang dicentang";
        assert s.cari("", EnumSet.noneOf(Jenjang.class), EnumSet.noneOf(Kategori.class)).size() == 2 : "kosong = semua";
        assert s.cari("", null, EnumSet.of(Kategori.PENUH_LUAR, Kategori.PARSIAL_DALAM)).size() == 1;
        assert s.cari("BIAYA", null, EnumSet.of(Kategori.PENUH_DALAM)).size() == 1 : "cari di deskripsi, tanpa beda huruf besar";
        assert s.cari("", null, null).get(0).isSegeraTutup();
        gagal(() -> s.tambah("", "X", "Y", now, Jenjang.S1, Kategori.PENUH_DALAM, null, null));
        gagal(() -> s.tambah("A", "X", "Y", now.minusDays(1), Jenjang.S1, Kategori.PENUH_DALAM, null, null));
        gagal(() -> s.tambah("A", "X", "Y", now, Jenjang.S1, Kategori.PENUH_DALAM, "lpdp.go.id", null));
        gagal(() -> s.tambah("A", "X", "Y", now, null, Kategori.PENUH_DALAM, null, null));

        // simpan ke file lalu baca ulang (teks dengan kutip, enter, backslash)
        Path dir = Files.createTempDirectory("beasiswa");
        Path file = dir.resolve("data").resolve("beasiswa.json");
        new BeasiswaService(new FileBeasiswaRepository(file))
                .tambah("Cici \"C\"", "Djarum", "Yayasan\\Djarum", now, Jenjang.UMUM, Kategori.PARSIAL_DALAM,
                        null, "baris1\nbaris2\tTab é");
        List<Beasiswa> dibaca = new FileBeasiswaRepository(file).ambilSemua();
        assert dibaca.size() == 1;
        Beasiswa b = dibaca.get(0);
        assert b.getNamaPengirim().equals("Cici \"C\"");
        assert b.getPenyelenggara().equals("Yayasan\\Djarum");
        assert b.getDeskripsi().equals("baris1\nbaris2\tTab é");
        assert b.getLink() == null && b.getDeadline().equals(now) && b.getJenjang() == Jenjang.UMUM;

        // file rusak: tidak crash, dibackup, daftar kosong
        Files.write(file, "[{rusak".getBytes(StandardCharsets.UTF_8));
        FileBeasiswaRepository rusak = new FileBeasiswaRepository(file);
        try {
            rusak.ambilSemua();
            assert false : "harus lapor file rusak";
        } catch (java.io.IOException expected) {
        }
        assert Files.exists(dir.resolve("data").resolve("beasiswa.json.rusak"));
        assert rusak.ambilSemua().isEmpty();

        // jumlah kolom kartu mengikuti lebar panel (kartu min 260px, jarak 16px)
        assert beasiswa.ui.PanelKartu.kolomUntuk(300) == 1;
        assert beasiswa.ui.PanelKartu.kolomUntuk(567) == 1 : "568 baru muat 2 kolom";
        assert beasiswa.ui.PanelKartu.kolomUntuk(568) == 2;
        assert beasiswa.ui.PanelKartu.kolomUntuk(900) == 3;
        assert beasiswa.ui.PanelKartu.kolomUntuk(3000) == 4;

        System.out.println("Semua tes lulus");
    }

    interface Aksi { void jalan() throws Exception; }

    static void gagal(Aksi a) throws Exception {
        try {
            a.jalan();
            assert false : "harus ValidasiException";
        } catch (ValidasiException expected) {
        }
    }
}
