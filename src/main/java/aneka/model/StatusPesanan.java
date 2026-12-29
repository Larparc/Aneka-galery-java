package aneka.model;

public enum StatusPesanan {
    DITERIMA("Diterima"),
    DIPROSES("Diproses"),
    SELESAI("Selesai"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    StatusPesanan(String label) { this.label = label; }

    /** Aturan alur status: DITERIMA -> DIPROSES -> SELESAI; dibatalkan hanya sebelum selesai. */
    public boolean bolehPindahKe(StatusPesanan tujuan) {
        switch (this) {
            case DITERIMA: return tujuan == DIPROSES || tujuan == DIBATALKAN;
            case DIPROSES: return tujuan == SELESAI || tujuan == DIBATALKAN;
            default: return false;
        }
    }

    @Override
    public String toString() { return label; }
}
