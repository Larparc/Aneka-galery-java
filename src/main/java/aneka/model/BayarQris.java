package aneka.model;

/** QRIS: pendapatan hanya dari uang yang sudah dibayar. */
public class BayarQris extends CaraBayar {
    @Override
    public String statusLunas(Pesanan p) { return p.getPembayaran().getStatus(); }

    @Override
    public double pendapatan(Pesanan p) { return p.getPembayaran().getTerbayar(); }
}
