package beasiswa.model;

public enum Jenjang {
    D3, S1, S2, S3, UMUM;

    @Override
    public String toString() {
        return this == UMUM ? "Umum" : name();
    }
}
