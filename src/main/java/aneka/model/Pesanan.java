package aneka.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pesanan {
    private final int id;
    private final Pelanggan pelanggan;
    private final List<ItemPesanan> items;
    private final LocalDateTime tanggal;
    private final Pembayaran pembayaran;
    private StatusPesanan status = StatusPesanan.DITERIMA;

    public Pesanan(int id, Pelanggan pelanggan, List<ItemPesanan> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Pesanan harus memiliki minimal 1 item");
        }
        this.id = id;
        this.pelanggan = pelanggan;
        this.items = new ArrayList<>(items);
        this.tanggal = LocalDateTime.now();
        this.pembayaran = new Pembayaran(hitungTotal());
    }

    public double hitungTotal() {
        double total = 0;
        for (ItemPesanan it : items) total += it.hitungSubtotal();
        return total;
    }

    public void ubahStatus(StatusPesanan baru) {
        if (!status.bolehPindahKe(baru)) {
            throw new IllegalStateException("Status tidak bisa diubah dari " + status + " ke " + baru);
        }
        status = baru;
    }

    public int getId() { return id; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public List<ItemPesanan> getItems() { return Collections.unmodifiableList(items); }
    public LocalDateTime getTanggal() { return tanggal; }
    public StatusPesanan getStatus() { return status; }
    public Pembayaran getPembayaran() { return pembayaran; }
}
