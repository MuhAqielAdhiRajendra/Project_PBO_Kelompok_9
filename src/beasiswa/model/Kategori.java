package beasiswa.model;

/** Satu dropdown gabungan cakupan dana + lokasi (pertanyaan terbuka PRD, bisa dipecah nanti). */
public enum Kategori {
    PENUH_DALAM("Penuh - Dalam Negeri"),
    PENUH_LUAR("Penuh - Luar Negeri"),
    PARSIAL_DALAM("Parsial - Dalam Negeri"),
    PARSIAL_LUAR("Parsial - Luar Negeri");

    private final String label;

    Kategori(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
