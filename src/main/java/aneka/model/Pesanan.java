package aneka.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pesanan implements java.io.Serializable {
    private final int id;
    private final Pelanggan pelanggan;
    private final List<ItemPesanan> items;
    private final LocalDateTime tanggal;
    private final Pembayaran pembayaran;
    private MetodeBayar metode = MetodeBayar.CASH;
    private Akun karyawan; // karyawan yang mengerjakan
    private StatusPesanan status = StatusPesanan.DITERIMA;

    public Pesanan(int id, Pelanggan pelanggan, List<ItemPesanan> items) {
        this(id, pelanggan, items, LocalDateTime.now());
    }

    public Pesanan(int id, Pelanggan pelanggan, List<ItemPesanan> items, LocalDateTime tanggal) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Pesanan harus memiliki minimal 1 item");
        }
        this.id = id;
        this.pelanggan = pelanggan;
        this.items = new ArrayList<>(items);
        this.tanggal = tanggal;
        this.pembayaran = new Pembayaran(hitungTotal());
    }

    public double hitungTotal() {
        double total = 0;
        for (ItemPesanan it : items) total += it.hitungSubtotal();
        return total;
    }

    /** Dipanggil setelah harga item diubah supaya tagihan ikut berubah. */
    public void sinkronTagihan() { pembayaran.setTagihan(hitungTotal()); }

    public void ubahStatus(StatusPesanan baru) {
        if (!status.bolehPindahKe(baru)) {
            throw new IllegalStateException("Status tidak bisa diubah dari " + status + " ke " + baru);
        }
        status = baru;
    }

    public String getKode() { return String.format("PSN-%03d", id); }
    public int getId() { return id; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public List<ItemPesanan> getItems() { return Collections.unmodifiableList(items); }
    public LocalDateTime getTanggal() { return tanggal; }
    public LocalDateTime getDeadline() { return tanggal.plusDays(3); }
    public StatusPesanan getStatus() { return status; }
    public Pembayaran getPembayaran() { return pembayaran; }
    public MetodeBayar getMetode() { return metode; }
    public void setMetode(MetodeBayar metode) { this.metode = metode; }
    public Akun getKaryawan() { return karyawan; }
    public void setKaryawan(Akun karyawan) { this.karyawan = karyawan; }
}
