package aneka.model;

public class JenisWarna implements java.io.Serializable {
    private String nama;
    private double tambahanHarga; // per lembar

    public JenisWarna(String nama, double tambahanHarga) {
        this.nama = nama;
        this.tambahanHarga = tambahanHarga;
    }

    public String getNama() { return nama; }
    public double getTambahanHarga() { return tambahanHarga; }

    public void setNama(String nama) { this.nama = nama; }
    public void setTambahanHarga(double tambahanHarga) {
        if (tambahanHarga < 0) throw new IllegalArgumentException("Tambahan harga tidak boleh negatif");
        this.tambahanHarga = tambahanHarga;
    }

    @Override
    public String toString() { return nama; }
}
