package beasiswa.repository;

import beasiswa.model.Beasiswa;

import java.util.ArrayList;
import java.util.List;

/** Untuk uji/demo tanpa file. */
public class InMemoryBeasiswaRepository implements BeasiswaRepository {
    private final List<Beasiswa> data = new ArrayList<>();

    @Override
    public void simpan(Beasiswa b) {
        data.add(b);
    }

    @Override
    public List<Beasiswa> ambilSemua() {
        return new ArrayList<>(data);
    }
}
