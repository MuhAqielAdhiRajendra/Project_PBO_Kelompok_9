# InfoBeasiswa

Aplikasi desktop Java Swing untuk mencatat dan mencari info beasiswa (Final Project PBO).
Fitur: tambah info, daftar urut deadline, cari, filter jenjang/kategori, dan panel detail.
Deadline ≤ 7 hari tampil merah, info yang sudah lewat tampil abu-abu.

## Menjalankan

Butuh JDK 8 atau lebih baru (`javac` dan `jar` ada di PATH). Jika muncul `'jar' is not recognized`,
tambahkan folder `bin` JDK (mis. `C:\Program Files\Java\jdk-XX\bin`) ke PATH. Shim `Common Files\Oracle\Java\javapath` tidak menyertakan `jar`.

```bat
build.bat
java -jar InfoBeasiswa.jar
```

Data disimpan di `data\beasiswa.json`, relatif terhadap folder tempat aplikasi dijalankan.

## Struktur File

```
ProjectBeasiswa/
├── src/beasiswa/
│   ├── Main.java                  Titik masuk: menyusun repository → service → MainFrame
│   ├── model/                     Data murni, tanpa logika UI/penyimpanan
│   │   ├── Beasiswa.java          Satu info beasiswa + hitung sisa hari ke deadline
│   │   ├── Jenjang.java           Enum jenjang pendidikan (D3, S1, S2, S3, UMUM)
│   │   └── Kategori.java          Enum gabungan cakupan dana × lokasi (Penuh/Parsial × Dalam/Luar Negeri)
│   ├── repository/                Penyimpanan data
│   │   ├── BeasiswaRepository.java       Interface; service dan UI hanya mengenal ini
│   │   ├── FileBeasiswaRepository.java   Simpan ke file JSON (parser JSON buatan sendiri)
│   │   └── InMemoryBeasiswaRepository.java  Simpan di memori, untuk uji/demo
│   ├── service/                   Aturan bisnis
│   │   ├── BeasiswaService.java   Tambah (dengan validasi), cari, filter, urut deadline
│   │   └── ValidasiException.java Error validasi yang pesannya ditampilkan ke pengguna
│   └── ui/                        Tampilan Swing
│       ├── MainFrame.java         Jendela utama: pencarian, filter, tabel, panel detail
│       ├── BeasiswaTableModel.java  Model tabel daftar beasiswa
│       ├── DetailPanel.java       Panel kanan: semua field info yang dipilih
│       └── FormBeasiswaDialog.java  Dialog form tambah info
├── test/SelfTest.java             Uji mandiri berbasis assert (service + repository file)
├── data/beasiswa.json             Data aplikasi (dibuat otomatis, tidak masuk git)
├── build.bat                      Kompilasi ke build/ lalu buat InfoBeasiswa.jar
└── PRD — Aplikasi Info Beasiswa (Final Project PBO).pdf   Dokumen kebutuhan
```

### Alur antar lapisan

```
ui  ──►  service  ──►  repository (interface)  ──►  File / InMemory
 └──────────┴───────────────┴──► model (dipakai semua lapisan)
```

- **Mau ubah tampilan?** Edit di `ui/`.
- **Mau ubah aturan validasi atau urutan?** Edit `service/BeasiswaService.java`.
- **Mau ganti cara simpan (mis. database)?** Buat kelas baru yang meng-*implement* `BeasiswaRepository`, lalu ganti di `Main.java`. UI dan service tidak perlu diubah.
- **Mau tambah field?** Ubah `model/Beasiswa.java`, lalu sesuaikan `FileBeasiswaRepository`, `FormBeasiswaDialog`, `DetailPanel`, dan (jika perlu tampil di tabel) `BeasiswaTableModel`.

## Menjalankan Tes

```bat
build.bat
mkdir test-build
javac -encoding UTF-8 -cp build -d test-build test\SelfTest.java
java -ea -cp build;test-build SelfTest
```

## Catatan

- Jika `beasiswa.json` rusak, file disalin ke `beasiswa.json.rusak` dan aplikasi mulai dengan daftar kosong.
- Jangan buka dua jendela aplikasi sekaligus: keduanya menulis ke file yang sama dan bisa saling menimpa.
