package aneka.model;

public class LayananCetak implements java.io.Serializable {
    private String nama;
    private double hargaDasar; // per lembar (atau per jilid)

    public LayananCetak(String nama, double hargaDasar) {
        this.nama = nama;
        setHargaDasar(hargaDasar);
    }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public double getHargaDasar() { return hargaDasar; }

    public void setHargaDasar(double hargaDasar) {
        if (hargaDasar < 0) throw new IllegalArgumentException("Harga tidak boleh negatif");
        this.hargaDasar = hargaDasar;
    }

    @Override
    public String toString() { return nama; }
}
