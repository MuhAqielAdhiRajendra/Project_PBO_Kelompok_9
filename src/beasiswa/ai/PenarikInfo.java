package beasiswa.ai;

import java.io.IOException;

/**
 * Mengubah link atau teks pengumuman menjadi draf isian form. Form hanya mengenal interface ini,
 * jadi penyedia AI bisa diganti tanpa mengubah tampilan.
 */
public interface PenarikInfo {
    /**
     * @param masukan link http(s) atau teks pengumuman beasiswa
     * @throws IOException pesannya sudah ramah pengguna dan langsung bisa ditampilkan
     */
    DraftBeasiswa tarik(String masukan) throws IOException;
}
