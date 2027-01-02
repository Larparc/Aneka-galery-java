package aneka.model;

/** Cash: tidak punya status lunas. */
public class BayarCash extends CaraBayar {
    @Override
    public String statusLunas(Pesanan p) { return "-"; }

    @Override
    public double pendapatan(Pesanan p) { return p.hitungTotal(); }
}
