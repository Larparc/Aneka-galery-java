package aneka.model;

public class JenisWarna {
    private final String nama;
    private final double tambahanHarga; // per lembar

    public JenisWarna(String nama, double tambahanHarga) {
        this.nama = nama;
        this.tambahanHarga = tambahanHarga;
    }

    public String getNama() { return nama; }
    public double getTambahanHarga() { return tambahanHarga; }

    @Override
    public String toString() { return nama; }
}
