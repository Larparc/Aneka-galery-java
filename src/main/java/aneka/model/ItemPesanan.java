package aneka.model;

public class ItemPesanan implements java.io.Serializable {
    private final LayananCetak layanan;
    private final UkuranKertas ukuran;
    private final JenisWarna warna;
    private final int jumlah;
    private final double hargaAwal; // dikunci saat item dibuat
    private Double hargaManual; // diisi karyawan bila harga disesuaikan

    public ItemPesanan(LayananCetak layanan, UkuranKertas ukuran, JenisWarna warna, int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.layanan = layanan;
        this.ukuran = ukuran;
        this.warna = warna;
        this.jumlah = jumlah;
        this.hargaAwal = (layanan.getHargaDasar() * ukuran.getPengali() + warna.getTambahanHarga()) * jumlah;
    }

    public LayananCetak getLayanan() { return layanan; }
    public UkuranKertas getUkuran() { return ukuran; }
    public JenisWarna getWarna() { return warna; }
    public int getJumlah() { return jumlah; }
    public void setHargaManual(Double hargaManual) {
        if (hargaManual != null && hargaManual < 0) throw new IllegalArgumentException("Harga tidak boleh negatif");
        this.hargaManual = hargaManual;
    }

    /** Harga manual bila ada, selain itu harga saat pesanan dibuat. */
    public double hitungSubtotal() {
        return hargaManual != null ? hargaManual : hargaAwal;
    }
}