package aneka.model;

public class UkuranKertas {
    private final String nama;
    private final double pengali; // A4 = 1.0

    public UkuranKertas(String nama, double pengali) {
        this.nama = nama;
        this.pengali = pengali;
    }

    public String getNama() { return nama; }
    public double getPengali() { return pengali; }

    @Override
    public String toString() { return nama; }
}
