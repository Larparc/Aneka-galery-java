package aneka.model;

/** Aturan per metode pembayaran. Class induk (abstrak). */
public abstract class CaraBayar {
    /** Teks status lunas untuk invoice. */
    public abstract String statusLunas(Pesanan p);

    /** Nilai yang dihitung sebagai pendapatan. */
    public abstract double pendapatan(Pesanan p);

    public static CaraBayar dari(MetodeBayar metode) {
        return metode == MetodeBayar.QRIS ? new BayarQris() : new BayarCash();
    }
}
