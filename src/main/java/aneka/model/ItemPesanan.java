package aneka.model;

public class ItemPesanan {
    private final LayananCetak layanan;
    private final UkuranKertas ukuran;
    private final JenisWarna warna;
    private final int jumlah;

    public ItemPesanan(LayananCetak layanan, UkuranKertas ukuran, JenisWarna warna, int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.layanan = layanan;
        this.ukuran = ukuran;
        this.warna = warna;
        this.jumlah = jumlah;
    }

    public LayananCetak getLayanan() { return layanan; }
    public UkuranKertas getUkuran() { return ukuran; }
    public JenisWarna getWarna() { return warna; }
    public int getJumlah() { return jumlah; }

    /** subtotal = (hargaDasar x pengaliUkuran + tambahanWarna) x jumlah */
    public double hitungSubtotal() {
        return (layanan.getHargaDasar() * ukuran.getPengali() + warna.getTambahanHarga()) * jumlah;
    }
}
