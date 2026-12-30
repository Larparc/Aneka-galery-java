package aneka.model;

public class Pembayaran implements java.io.Serializable {
    private double tagihan;
    private double terbayar;

    public Pembayaran(double tagihan) { this.tagihan = tagihan; }

    public double getTagihan() { return tagihan; }
    public void setTagihan(double tagihan) { this.tagihan = tagihan; }
    public double getTerbayar() { return terbayar; }
    public double getSisa() { return tagihan - terbayar; }
    public boolean isLunas() { return terbayar >= tagihan; }
    public String getStatus() { return isLunas() ? "Lunas" : "Belum Lunas"; }

    public void bayar(double nominal) {
        if (nominal <= 0) throw new IllegalArgumentException("Nominal harus lebih dari 0");
        if (nominal > getSisa()) {
            throw new IllegalArgumentException("Nominal melebihi sisa tagihan (Rp " + (long) getSisa() + ")");
        }
        terbayar += nominal;
    }
}
