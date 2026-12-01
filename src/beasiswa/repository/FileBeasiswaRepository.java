package beasiswa.repository;

import beasiswa.model.Beasiswa;
import beasiswa.model.Jenjang;
import beasiswa.model.Kategori;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menyimpan semua info ke satu file JSON. Parser JSON ditulis sendiri (Java
 * murni),
 * cukup untuk format yang ditulis kelas ini: array berisi objek datar bernilai
 * string.
 */
public class FileBeasiswaRepository implements BeasiswaRepository {
    private static final String[] FIELD = { "id", "namaPengirim", "namaBeasiswa", "penyelenggara",
            "deadline", "jenjang", "kategori", "link", "deskripsi", "dibuatPada" };

    private final Path file;
    private List<Beasiswa> cache;

    public FileBeasiswaRepository(Path file) {
        this.file = file;
    }

    @Override
    public synchronized List<Beasiswa> ambilSemua() throws IOException {
        if (cache == null) {
            List<Beasiswa> dibaca = new ArrayList<>();
            if (Files.exists(file)) {
                byte[] isi = Files.readAllBytes(file); // gagal baca: IOException, cache tetap null
                try {
                    dibaca.addAll(parse(new String(isi, StandardCharsets.UTF_8)));
                } catch (RuntimeException e) {
                    Path backup = file.resolveSibling(file.getFileName() + ".rusak");
                    Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
                    cache = new ArrayList<>(); // sudah dibackup, boleh mulai dari daftar kosong
                    throw new IOException(
                            "File data rusak, disalin ke " + backup + ".\nAplikasi mulai dengan daftar kosong.", e);
                }
            }
            cache = dibaca; // diisi hanya setelah baca + parse berhasil
        }
        return new ArrayList<>(cache);
    }

    @Override
    public synchronized void simpan(Beasiswa b) throws IOException {
        List<Beasiswa> baru;
        try {
            baru = ambilSemua();
        } catch (IOException e) {
            if (cache == null)
                throw e; // gagal baca (bukan rusak): jangan timpa file lama
            baru = new ArrayList<>(cache); // file rusak sudah dibackup, lanjut dari daftar kosong
        }
        baru.add(b);
        if (file.getParent() != null)
            Files.createDirectories(file.getParent());
        // tulis ke file sementara lalu pindahkan, supaya file lama tidak setengah
        // tertulis kalau gagal
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, toJson(baru).getBytes(StandardCharsets.UTF_8));
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        cache = baru;
    }

    // ---------- tulis JSON ----------

    static String toJson(List<Beasiswa> list) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            Beasiswa b = list.get(i);
            String[] nilai = { b.getId(), b.getNamaPengirim(), b.getNamaBeasiswa(), b.getPenyelenggara(),
                    b.getDeadline().toString(), b.getJenjang().name(), b.getKategori().name(),
                    b.getLink(), b.getDeskripsi(), b.getDibuatPada().toString() };
            sb.append("  {");
            for (int f = 0; f < FIELD.length; f++) {
                if (f > 0)
                    sb.append(", ");
                sb.append('"').append(FIELD[f]).append("\": ");
                if (nilai[f] == null)
                    sb.append("null");
                else
                    sb.append('"').append(escape(nilai[f])).append('"');
            }
            sb.append(i < list.size() - 1 ? "},\n" : "}\n");
        }
        return sb.append("]\n").toString();
    }

    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20)
                        sb.append(String.format("\\u%04x", (int) c));
                    else
                        sb.append(c);
            }
        }
        return sb.toString();
    }

    // ---------- baca JSON ----------

    static List<Beasiswa> parse(String json) {
        Parser p = new Parser(json);
        List<Beasiswa> hasil = new ArrayList<>();
        p.expect('[');
        if (!p.tryConsume(']')) {
            do {
                Map<String, String> m = p.object();
                hasil.add(new Beasiswa(m.get("id"), m.get("namaPengirim"), m.get("namaBeasiswa"),
                        m.get("penyelenggara"), LocalDate.parse(m.get("deadline")),
                        Jenjang.valueOf(m.get("jenjang")), Kategori.valueOf(m.get("kategori")),
                        m.get("link"), m.get("deskripsi"), LocalDateTime.parse(m.get("dibuatPada"))));
            } while (p.tryConsume(','));
            p.expect(']');
        }
        return hasil;
    }

    private static class Parser {
        private final String s;
        private int pos;

        Parser(String s) {
            this.s = s;
        }

        Map<String, String> object() {
            Map<String, String> m = new LinkedHashMap<>();
            expect('{');
            if (tryConsume('}'))
                return m;
            do {
                String key = string();
                expect(':');
                m.put(key, valueOrNull());
            } while (tryConsume(','));
            expect('}');
            return m;
        }

        String valueOrNull() {
            skipSpace();
            if (s.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            return string();
        }

        String string() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = s.charAt(pos++);
                if (c == '"')
                    return sb.toString();
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char e = s.charAt(pos++);
                switch (e) {
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'b':
                        sb.append('\b');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'u':
                        sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                        pos += 4;
                        break;
                    default:
                        sb.append(e); // \" \\ \/
                }
            }
        }

        void expect(char c) {
            if (!tryConsume(c))
                throw new IllegalStateException("JSON: diharapkan '" + c + "' di posisi " + pos);
        }

        boolean tryConsume(char c) {
            skipSpace();
            if (pos < s.length() && s.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        void skipSpace() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos)))
                pos++;
        }
    }
}
