# Aneka Galery Printing - Sistem Pencatatan Pesanan (JavaFX)

Tampilan mengikuti desain Figma "Sketsa Aneka Gallery" (login, sidebar per role, kartu putih, aksen biru).

## Struktur
- `aneka.model`   : Akun, Role, Pelanggan, LayananCetak, UkuranKertas, JenisWarna, ItemPesanan, Pesanan, Pembayaran, MetodeBayar, StatusPesanan
- `aneka.service` : LayananToko (proses bisnis + data contoh)
- `aneka.ui`      : MainApp (login + kerangka), halaman: BuatPesananView, PembayaranView, RiwayatView, KonfirmasiView,
                    KaryawanView, LayananView, PendapatanView, LaporanView, HubungiView; `Ui` (komponen), `style.css` (tema)

## Akun contoh (password: `password`)
| ID | Role | Menu |
|----|------|------|
| PLG-001 | Pelanggan | Buat Pesanan, Riwayat Pesanan, Hubungi |
| KRY-001 / 002 / 003 | Karyawan | Riwayat, Buat Pesanan, Konfirmasi Pembayaran, Hubungi |
| PMK-001 | Pemilik | semua menu (+ Kelola Karyawan, Kelola Layanan, Pantau Pendapatan, Laporan Penjualan) |

## Menjalankan
**Maven (JDK 17+):**  `mvn javafx:run`

**IntelliJ / Eclipse / NetBeans:** buka sebagai project Maven, lalu run `aneka.ui.MainApp`.

**Manual (tanpa Maven):**
```
javac --module-path <path-javafx-lib> --add-modules javafx.controls -d out $(find src/main/java -name "*.java")
cp src/main/resources/aneka/ui/style.css out/aneka/ui/
java  --module-path <path-javafx-lib> --add-modules javafx.controls -cp out aneka.ui.MainApp
```

Catatan: data disimpan di memori (hilang saat aplikasi ditutup). Font tampilan memakai Inter bila terpasang di komputer, jika tidak memakai font sistem.
