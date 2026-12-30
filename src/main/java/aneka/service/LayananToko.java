package aneka.service;

import aneka.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** Mengelola proses bisnis: akun, pelanggan, pesanan, status, pembayaran, dan data master layanan. */
public class LayananToko implements java.io.Serializable {
    private final List<Akun> daftarAkun = new ArrayList<>();
    private final List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private final List<LayananCetak> daftarLayanan = new ArrayList<>();
    private final List<UkuranKertas> daftarUkuran = new ArrayList<>();
    private final List<JenisWarna> daftarWarna = new ArrayList<>();
    private final List<Pesanan> daftarPesanan = new ArrayList<>();
    private int nextPelangganId = 1;
    private int nextPesananId = 1;
    private int nextKaryawanNo = 1;

    public LayananToko() { isiDataAwal(); }

    // ---------- Simpan & muat data ----------
    private static final java.io.File FILE_DATA = new java.io.File("data-toko.ser");

    public static LayananToko muat() {
        if (!FILE_DATA.exists()) return new LayananToko();
        try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(new java.io.FileInputStream(FILE_DATA))) {
            return (LayananToko) in.readObject();
        } catch (Exception e) {
            throw new IllegalStateException("Data tidak bisa dibaca: " + FILE_DATA.getAbsolutePath(), e);
        }
    }

    public void simpan() {
        java.io.File tmp = new java.io.File("data-toko.tmp");
        try {
            try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(new java.io.FileOutputStream(tmp))) {
                out.writeObject(this);
            }
            java.nio.file.Files.move(tmp.toPath(), FILE_DATA.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private void isiDataAwal() {
        daftarLayanan.add(new LayananCetak("Fotokopi", 500));
        daftarLayanan.add(new LayananCetak("Print", 1000));
        daftarLayanan.add(new LayananCetak("Jilid", 5000));
        daftarLayanan.add(new LayananCetak("Banner", 20000));
        daftarUkuran.add(new UkuranKertas("A4", 1.0));
        daftarUkuran.add(new UkuranKertas("F4", 1.2));
        daftarUkuran.add(new UkuranKertas("A3", 2.0));
        daftarWarna.add(new JenisWarna("Hitam", 0));
        daftarWarna.add(new JenisWarna("Warna", 500));

        // Akun contoh (password = "password" untuk semua)
        daftarAkun.add(new Akun("PMK-001", "Pemilik Aneka Galery", "0812-0000-0100", "pemilik@mail.com", "password", Role.PEMILIK));
        tambahKaryawan("Rudi Hartono", "0812-0000-0001", "rudi@mail.com", "password");
        tambahKaryawan("Maya Sari", "0812-0000-0002", "maya@mail.com", "password");
        tambahKaryawan("Dedi Kurnia", "0812-0000-0003", "dedi@mail.com", "password");
        daftarAkun.add(new Akun("PLG-001", "Siti Rahma", "0812-0000-0011", "siti@mail.com", "password", Role.PELANGGAN));
        tambahPelanggan("Siti Rahma", "0812-0000-0011");
        tambahPelanggan("Budi Santoso", "0812-0000-0012");
        tambahPelanggan("Andi Wijaya", "0812-0000-0013");
        tambahPelanggan("Rina Putri", "0812-0000-0014");
        tambahPelanggan("Dewi Lestari", "0812-0000-0015");

        // Riwayat pesanan contoh
        Akun rudi = cariAkun("KRY-001"), maya = cariAkun("KRY-002");
        contohPesanan("Dewi Lestari", 210000, MetodeBayar.QRIS, true, StatusPesanan.SELESAI, rudi, 1);
        contohPesanan("Rina Putri", 32000, MetodeBayar.CASH, false, StatusPesanan.SELESAI, maya, 2);
        contohPesanan("Andi Wijaya", 150000, MetodeBayar.QRIS, true, StatusPesanan.SELESAI, rudi, 3);
        contohPesanan("Budi Santoso", 55000, MetodeBayar.CASH, false, StatusPesanan.DITERIMA, maya, 4);
        contohPesanan("Siti Rahma", 85000, MetodeBayar.QRIS, false, StatusPesanan.DITERIMA, rudi, 5);
    }

    private void contohPesanan(String nama, double total, MetodeBayar metode, boolean lunas,
                               StatusPesanan status, Akun karyawan, int tanggal) {
        Pelanggan pl = daftarPelanggan.stream().filter(p -> p.getNama().equals(nama)).findFirst().orElseThrow();
        ItemPesanan it = new ItemPesanan(daftarLayanan.get(1), daftarUkuran.get(0), daftarWarna.get(1), 1);
        it.setHargaManual(total);
        Pesanan p = new Pesanan(nextPesananId++, pl, List.of(it), LocalDateTime.of(2026, 12, tanggal, 10, 0));
        p.setMetode(metode);
        p.setKaryawan(karyawan);
        if (lunas) p.getPembayaran().bayar(total);
        if (status == StatusPesanan.SELESAI) {
            p.ubahStatus(StatusPesanan.DIPROSES);
            p.ubahStatus(StatusPesanan.SELESAI);
        }
        daftarPesanan.add(p);
    }

    // ---------- Akun ----------
    public Akun login(String id, String password) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID User wajib diisi");
        Akun a = cariAkun(id.trim());
        if (a == null || !a.getPassword().equals(password)) {
            throw new IllegalArgumentException("ID User atau password salah");
        }
        return a;
    }

    public Akun cariAkun(String id) {
        return daftarAkun.stream().filter(a -> a.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public List<Akun> getKaryawan() {
        return daftarAkun.stream().filter(a -> a.getRole() == Role.KARYAWAN).collect(Collectors.toList());
    }

    public Akun getPemilik() {
        return daftarAkun.stream().filter(a -> a.getRole() == Role.PEMILIK).findFirst().orElse(null);
    }

    public Akun tambahKaryawan(String nama, String kontak, String email, String password) {
        Akun a = new Akun(String.format("KRY-%03d", nextKaryawanNo++), nama, kontak, email, password, Role.KARYAWAN);
        daftarAkun.add(a);
        return a;
    }

    public void hapusKaryawan(Akun a) {
        if (a.getRole() != Role.KARYAWAN) throw new IllegalArgumentException("Hanya akun karyawan yang bisa dihapus");
        daftarAkun.remove(a);
    }

    /** Pelanggan untuk sebuah akun pelanggan (dibuat otomatis bila belum ada). */
    public Pelanggan pelangganUntuk(Akun akun) {
        return daftarPelanggan.stream().filter(p -> p.getNama().equalsIgnoreCase(akun.getNama())).findFirst()
                .orElseGet(() -> tambahPelanggan(akun.getNama(), akun.getKontak()));
    }

    // ---------- Pelanggan & pesanan ----------
    public Pelanggan tambahPelanggan(String nama, String kontak) {
        Pelanggan p = new Pelanggan(nextPelangganId++, nama, kontak);
        daftarPelanggan.add(p);
        return p;
    }

    public Pelanggan cariAtauBuatPelanggan(String nama, String kontak) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama pelanggan wajib diisi");
        for (Pelanggan p : daftarPelanggan) {
            if (p.getNama().equalsIgnoreCase(nama.trim())) {
                if (kontak != null && !kontak.isBlank()) p.setKontak(kontak.trim());
                return p;
            }
        }
        return tambahPelanggan(nama, kontak == null ? "" : kontak.trim());
    }

    public String kodePesananBerikutnya() { return String.format("PSN-%03d", nextPesananId); }

    public Pesanan buatPesanan(Pelanggan pelanggan, List<ItemPesanan> items) {
        return buatPesanan(pelanggan, items, MetodeBayar.CASH);
    }

    public Pesanan buatPesanan(Pelanggan pelanggan, List<ItemPesanan> items, MetodeBayar metode) {
        if (pelanggan == null) throw new IllegalArgumentException("Pilih pelanggan terlebih dahulu");
        Pesanan p = new Pesanan(nextPesananId++, pelanggan, items);
        p.setMetode(metode);
        // karyawan yang mengerjakan: bergilir
        List<Akun> kary = getKaryawan();
        if (!kary.isEmpty()) p.setKaryawan(kary.get((p.getId() - 1) % kary.size()));
        daftarPesanan.add(p);
        return p;
    }

    public void ubahStatus(Pesanan pesanan, StatusPesanan baru) {
        pesanan.ubahStatus(baru);
    }

    /** Pindah status bertahap (Diterima -> Diproses -> Selesai) sesuai aturan alur. */
    public void ubahStatusBertahap(Pesanan p, StatusPesanan tujuan) {
        if (p.getStatus() == tujuan) return;
        if (tujuan == StatusPesanan.SELESAI && p.getStatus() == StatusPesanan.DITERIMA) {
            p.ubahStatus(StatusPesanan.DIPROSES);
        }
        p.ubahStatus(tujuan);
    }

    public void catatPembayaran(Pesanan pesanan, double nominal) {
        if (pesanan.getStatus() == StatusPesanan.DIBATALKAN) {
            throw new IllegalStateException("Pesanan sudah dibatalkan");
        }
        pesanan.getPembayaran().bayar(nominal);
    }

    /** Menandai pembayaran QRIS lunas. */
    public void lunasi(Pesanan pesanan) {
        double sisa = pesanan.getPembayaran().getSisa();
        if (sisa > 0) catatPembayaran(pesanan, sisa);
    }

    public List<Pesanan> cariPesanan(StatusPesanan filter) {
        if (filter == null) return Collections.unmodifiableList(daftarPesanan);
        return daftarPesanan.stream().filter(p -> p.getStatus() == filter).collect(Collectors.toList());
    }

    public List<Pesanan> getDaftarPesanan() { return Collections.unmodifiableList(daftarPesanan); }

    public List<Pesanan> pesananDalamRentang(LocalDate dari, LocalDate sampai) {
        return daftarPesanan.stream()
                .filter(p -> p.getStatus() != StatusPesanan.DIBATALKAN)
                .filter(p -> !p.getTanggal().toLocalDate().isBefore(dari) && !p.getTanggal().toLocalDate().isAfter(sampai))
                .collect(Collectors.toList());
    }

    // ---------- Data master ----------
    public void tambahLayanan(String nama, double harga) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama layanan wajib diisi");
        daftarLayanan.add(new LayananCetak(nama.trim(), harga));
    }
    public void tambahUkuran(String nama, double pengali) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama ukuran wajib diisi");
        if (pengali <= 0) throw new IllegalArgumentException("Pengali harus lebih dari 0");
        daftarUkuran.add(new UkuranKertas(nama.trim(), pengali));
    }
    public void tambahWarna(String nama, double tambahan) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama warna wajib diisi");
        if (tambahan < 0) throw new IllegalArgumentException("Tambahan harga tidak boleh negatif");
        daftarWarna.add(new JenisWarna(nama.trim(), tambahan));
    }

    public List<Akun> getDaftarAkun() { return daftarAkun; }
    public List<Pelanggan> getDaftarPelanggan() { return daftarPelanggan; }
    public List<LayananCetak> getDaftarLayanan() { return daftarLayanan; }
    public List<UkuranKertas> getDaftarUkuran() { return daftarUkuran; }
    public List<JenisWarna> getDaftarWarna() { return daftarWarna; }
}
