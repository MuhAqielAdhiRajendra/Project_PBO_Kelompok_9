import beasiswa.ai.DraftBeasiswa;
import beasiswa.ai.PenarikGemini;
import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;
import beasiswa.repository.FileBeasiswaRepository;
import beasiswa.repository.InMemoryBeasiswaRepository;
import beasiswa.service.BeasiswaService;
import beasiswa.service.ValidasiException;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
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

        tesIsiOtomatis(now);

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

    /** Fitur isi otomatis: seluruhnya diuji offline dengan server Gemini palsu di localhost. */
    static void tesIsiOtomatis(LocalDate now) throws Exception {
        // .env: komentar, kutip, export, baris kosong
        Path env = Files.createTempFile("env", ".txt");
        Files.write(env, ("# komentar\n\nGEMINI_API_KEY=\"abc123\"\nexport GEMINI_MODEL = gemini-x\nRUSAK\n")
                .getBytes(StandardCharsets.UTF_8));
        assert PenarikGemini.bacaEnv(env).get("GEMINI_API_KEY").equals("abc123");
        assert PenarikGemini.bacaEnv(env).get("GEMINI_MODEL").equals("gemini-x");
        assert PenarikGemini.bacaEnv(env.resolveSibling("tidak-ada.env")).isEmpty();

        // html jadi teks
        String teks = PenarikGemini.htmlKeTeks(
                "<html><head><script>var rahasia=1;</script><style>p{}</style></head>"
                + "<body><h1>Judul &amp; Co</h1><p>Baris&nbsp;satu</p><p>Dua &#233;</p></body></html>");
        assert teks.contains("Judul & Co") && teks.contains("Dua \u00e9") && !teks.contains("rahasia") : teks;

        // jawaban model: pagar kode, bagian "thought" diabaikan, nilai tidak dikenal jadi null
        String jawaban = "{\"candidates\":[{\"content\":{\"parts\":["
                + "{\"thought\":true,\"text\":\"{abaikan}\"},"
                + "{\"text\":\"```json\\n{\\\"namaBeasiswa\\\":\\\"Beasiswa Contoh\\\",\\\"penyelenggara\\\":\\\"Yayasan Contoh\\\","
                + "\\\"deadline\\\":\\\"2027-03-31\\\",\\\"jenjang\\\":\\\"s2\\\",\\\"kategori\\\":\\\"ASAL\\\","
                + "\\\"deskripsi\\\":\\\"Syarat A.\\\"}\\n```\"}]}}]}";
        DraftBeasiswa d = PenarikGemini.bacaRespons(jawaban);
        assert d.getNamaBeasiswa().equals("Beasiswa Contoh") && d.getPenyelenggara().equals("Yayasan Contoh");
        assert d.getDeadline().equals(LocalDate.of(2027, 3, 31)) && d.getJenjang() == Jenjang.S2;
        assert d.getKategori() == null && d.getDeskripsi().equals("Syarat A.");
        gagalIO(() -> PenarikGemini.bacaRespons("{\"candidates\":[]}"));
        gagalIO(() -> PenarikGemini.bacaRespons("bukan json"));
        gagalIO(() -> PenarikGemini.bacaRespons("{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"{\\\"deadline\\\":\\\"ngawur\\\"}\"}]}}]}"));

        // server palsu: jawaban benar hanya untuk kunci "kunci-tes"
        StringBuilder isiHalaman = new StringBuilder("<html><body><h1>Beasiswa Contoh</h1><p>");
        for (int i = 0; i < 40; i++) isiHalaman.append("Pendaftaran dibuka untuk mahasiswa S2 berprestasi. ");
        isiHalaman.append("</p></body></html>");
        final String[] bodyTerakhir = new String[1];
        final String[] kunciTerakhir = new String[1];
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/halaman", x -> kirimBalasan(x, 200, "text/html; charset=UTF-8", isiHalaman.toString()));
        server.createContext("/pindah", x -> {
            x.getResponseHeaders().add("Location", "/halaman");
            kirimBalasan(x, 302, "text/plain", "");
        });
        server.createContext("/gambar", x -> kirimBalasan(x, 200, "image/png", "xxxx"));
        server.createContext("/v1beta/models/model-tes:generateContent", x -> {
            kunciTerakhir[0] = x.getRequestHeaders().getFirst("x-goog-api-key");
            byte[] masuk = new byte[16384];
            int n = x.getRequestBody().read(masuk);
            bodyTerakhir[0] = new String(masuk, 0, Math.max(n, 0), StandardCharsets.UTF_8);
            if (!"kunci-tes".equals(kunciTerakhir[0]))
                kirimBalasan(x, 403, "application/json", "{\"error\":{\"message\":\"API key not valid\"}}");
            else
                kirimBalasan(x, 200, "application/json", jawaban);
        });
        server.start();
        try {
            String dasar = "http://127.0.0.1:" + server.getAddress().getPort();
            PenarikGemini benar = new PenarikGemini("kunci-tes", "models/model-tes", dasar);

            DraftBeasiswa dariTeks = benar.tarik("Pengumuman beasiswa \"unik\"\nDeadline 31 Maret");
            assert dariTeks.getNamaBeasiswa().equals("Beasiswa Contoh");
            assert "kunci-tes".equals(kunciTerakhir[0]);
            assert bodyTerakhir[0].contains("TEKS PENGUMUMAN") && bodyTerakhir[0].contains("\\\"unik\\\"")
                    : "teks pengguna harus ikut terkirim dengan kutip ter-escape";

            assert benar.tarik(dasar + "/halaman").getDeadline() != null;
            assert bodyTerakhir[0].contains("Pendaftaran dibuka") : "isi halaman harus ikut terkirim";
            assert bodyTerakhir[0].contains("Beasiswa Contoh") && !bodyTerakhir[0].contains("<h1>") : "tag harus dibuang";
            assert benar.tarik(dasar + "/pindah").getJenjang() == Jenjang.S2 : "redirect harus diikuti";

            gagalIO(() -> benar.tarik(dasar + "/gambar"));
            gagalIO(() -> benar.tarik(dasar + "/tidak-ada"));
            gagalIO(() -> benar.tarik("   "));
            gagalIO(() -> new PenarikGemini("", "model-tes", dasar).tarik("teks"));
            try {
                new PenarikGemini("salah", "model-tes", dasar).tarik("teks");
                assert false : "kunci salah harus gagal";
            } catch (IOException e) {
                assert e.getMessage().contains("GEMINI_API_KEY") && e.getMessage().contains("API key not valid") : e.getMessage();
            }
            try {
                benar.getClass();
                new PenarikGemini("kunci-tes", "model-lain", dasar).tarik("teks");
                assert false : "model tidak ada harus gagal";
            } catch (IOException e) {
                assert e.getMessage().contains("GEMINI_MODEL") : e.getMessage();
            }
        } finally {
            server.stop(0);
        }
        // server mati: pesan koneksi, bukan crash
        gagalIO(() -> new PenarikGemini("k", "model-tes", "http://127.0.0.1:1").tarik("teks"));
    }

    static void kirimBalasan(com.sun.net.httpserver.HttpExchange x, int kode, String tipe, String isi) throws IOException {
        byte[] b = isi.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().add("Content-Type", tipe);
        x.sendResponseHeaders(kode, b.length == 0 ? -1 : b.length);
        if (b.length > 0) {
            try (OutputStream out = x.getResponseBody()) {
                out.write(b);
            }
        }
        x.close();
    }

    static void gagalIO(Aksi a) throws Exception {
        try {
            a.jalan();
            assert false : "harus IOException";
        } catch (IOException expected) {
            assert expected.getMessage() != null && !expected.getMessage().isEmpty();
        }
    }
}
