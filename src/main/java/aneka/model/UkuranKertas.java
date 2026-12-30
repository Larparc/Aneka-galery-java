package aneka.model;

public class UkuranKertas implements java.io.Serializable {
    private String nama;
    private double pengali; // A4 = 1.0

    public UkuranKertas(String nama, double pengali) {
        this.nama = nama;
        this.pengali = pengali;
    }

    public String getNama() { return nama; }
    public double getPengali() { return pengali; }

    public void setNama(String nama) { this.nama = nama; }
    public void setPengali(double pengali) {
        if (pengali <= 0) throw new IllegalArgumentException("Pengali harus lebih dari 0");
        this.pengali = pengali;
    }

    @Override
    public String toString() { return nama; }
}
