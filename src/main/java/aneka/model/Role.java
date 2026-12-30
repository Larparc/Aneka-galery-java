package aneka.model;

public enum Role {
    PELANGGAN("Pelanggan"), KARYAWAN("Karyawan"), PEMILIK("Pemilik");

    private final String label;
    Role(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
