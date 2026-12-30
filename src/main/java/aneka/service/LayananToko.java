package aneka.service;

import aneka.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** Mengelola proses bisnis: pelanggan, pesanan, status, dan pembayaran. */
public class LayananToko {
    private final List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private final List<LayananCetak> daftarLayanan = new ArrayList<>();
    private final List<UkuranKertas> daftarUkuran = new ArrayList<>();
    private final List<JenisWarna> daftarWarna = new ArrayList<>();
    private final List<Pesanan> daftarPesanan = new ArrayList<>();
    private int nextPelangganId = 1;
    private int nextPesananId = 1;

    public LayananToko() { isiDataAwal(); }

    private void isiDataAwal() {
        daftarLayanan.add(new LayananCetak("Fotokopi", 300));
        daftarLayanan.add(new LayananCetak("Print", 500));
        daftarLayanan.add(new LayananCetak("Jilid", 5000));
        daftarLayanan.add(new LayananCetak("Banner", 25000));
        daftarUkuran.add(new UkuranKertas("A4", 1.0));
        daftarUkuran.add(new UkuranKertas("F4", 1.2));
        daftarUkuran.add(new UkuranKertas("A3", 2.0));
        daftarWarna.add(new JenisWarna("Hitam Putih", 0));
        daftarWarna.add(new JenisWarna("Berwarna", 700));
        tambahPelanggan("Budi", "081234567890");
        tambahPelanggan("Sari", "085266778899");
    }

    public Pelanggan tambahPelanggan(String nama, String kontak) {
        Pelanggan p = new Pelanggan(nextPelangganId++, nama, kontak);
        daftarPelanggan.add(p);
        return p;
    }

    public Pesanan buatPesanan(Pelanggan pelanggan, List<ItemPesanan> items) {
        if (pelanggan == null) throw new IllegalArgumentException("Pilih pelanggan terlebih dahulu");
        Pesanan p = new Pesanan(nextPesananId++, pelanggan, items);
        daftarPesanan.add(p);
        return p;
    }

    public void ubahStatus(Pesanan pesanan, StatusPesanan baru) {
        pesanan.ubahStatus(baru);
    }

    public void catatPembayaran(Pesanan pesanan, double nominal) {
        if (pesanan.getStatus() == StatusPesanan.DIBATALKAN) {
            throw new IllegalStateException("Pesanan sudah dibatalkan");
        }
        pesanan.getPembayaran().bayar(nominal);
    }

    public List<Pesanan> cariPesanan(StatusPesanan filter) {
        if (filter == null) return Collections.unmodifiableList(daftarPesanan);
        return daftarPesanan.stream().filter(p -> p.getStatus() == filter).collect(Collectors.toList());
    }

    public List<Pelanggan> getDaftarPelanggan() { return daftarPelanggan; }
    public List<LayananCetak> getDaftarLayanan() { return daftarLayanan; }
    public List<UkuranKertas> getDaftarUkuran() { return daftarUkuran; }
    public List<JenisWarna> getDaftarWarna() { return daftarWarna; }
}
