# Aneka Galery Printing - Aplikasi Kasir (JavaFX)

## Struktur
- `aneka.model`   : Pelanggan, LayananCetak, UkuranKertas, JenisWarna, ItemPesanan, Pesanan, Pembayaran, StatusPesanan
- `aneka.service` : LayananToko (proses bisnis)
- `aneka.ui`      : MainApp (tampilan JavaFX)

## Menjalankan
**Maven (JDK 17+):**  `mvn javafx:run`

**IntelliJ / Eclipse / NetBeans:** buka sebagai project Maven, lalu run `aneka.ui.MainApp`.

**Manual (tanpa Maven):**
```
javac --module-path <path-javafx-lib> --add-modules javafx.controls -d out $(find src -name "*.java")
java  --module-path <path-javafx-lib> --add-modules javafx.controls -cp out aneka.ui.MainApp
```
