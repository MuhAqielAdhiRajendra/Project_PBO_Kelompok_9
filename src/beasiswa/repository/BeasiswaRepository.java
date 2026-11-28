package beasiswa.repository;

import beasiswa.model.Beasiswa;

import java.io.IOException;
import java.util.List;

/** GUI dan service hanya mengenal interface ini, jadi penyimpanan bisa diganti (file, memori, server). */
public interface BeasiswaRepository {
    void simpan(Beasiswa b) throws IOException;

    List<Beasiswa> ambilSemua() throws IOException;
}
