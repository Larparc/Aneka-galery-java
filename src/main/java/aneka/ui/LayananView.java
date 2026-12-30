package aneka.ui;

import aneka.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Locale;

/** Halaman "Kelola Layanan" (Figma 11): layanan cetak, ukuran kertas, jenis warna. Khusus Pemilik. */
class LayananView {
    private enum Jenis { LAYANAN, UKURAN, WARNA }

    private final MainApp app;
    private final ObservableList<LayananCetak> dLayanan = FXCollections.observableArrayList();
    private final ObservableList<UkuranKertas> dUkuran = FXCollections.observableArrayList();
    private final ObservableList<JenisWarna> dWarna = FXCollections.observableArrayList();

    private Jenis jenis = Jenis.WARNA;
    private Object diubah;
    private Label judulForm, lblA, lblB;
    private TextField tfA, tfB;

    LayananView(MainApp app) { this.app = app; }

    private static String desimal(double v) { return String.format(new Locale("id", "ID"), "%.1f", v); }

    void tampil() {
        Label ket = Ui.muted("Hanya Pemilik yang dapat mengubah. Data baru otomatis menjadi pilihan pada Item Pesanan.");
        Button tambahLayanan = Ui.primer("+ Tambah Layanan");
        tambahLayanan.setOnAction(e -> mulai(Jenis.LAYANAN, null));
        HBox barisTambah = Ui.hbox(0, tambahLayanan);

        TableView<LayananCetak> t1 = Ui.tabel(dLayanan, "Belum ada layanan",
                Ui.<LayananCetak>kolom("Nama", 90, LayananCetak::getNama),
                Ui.<LayananCetak>kolom("Harga", 90, l -> Ui.rupiah(l.getHargaDasar())),
                Ui.<LayananCetak>kolomNode("", 50, l -> ubah(Jenis.LAYANAN, l)));
        TableView<UkuranKertas> t2 = Ui.tabel(dUkuran, "Belum ada ukuran",
                Ui.<UkuranKertas>kolom("Ukuran", 90, UkuranKertas::getNama),
                Ui.<UkuranKertas>kolom("Pengali", 90, u -> "×" + desimal(u.getPengali())),
                Ui.<UkuranKertas>kolomNode("", 50, u -> ubah(Jenis.UKURAN, u)));
        TableView<JenisWarna> t3 = Ui.tabel(dWarna, "Belum ada jenis warna",
                Ui.<JenisWarna>kolom("Warna", 90, JenisWarna::getNama),
                Ui.<JenisWarna>kolom("Tambahan", 90, w -> "+" + Ui.rupiah(w.getTambahanHarga())),
                Ui.<JenisWarna>kolomNode("", 50, w -> ubah(Jenis.WARNA, w)));

        VBox k1 = Ui.kartu("Layanan Cetak", t1, tombolTambah(Jenis.LAYANAN));
        VBox k2 = Ui.kartu("Ukuran Kertas", t2, tombolTambah(Jenis.UKURAN));
        VBox k3 = Ui.kartu("Jenis Warna", t3, tombolTambah(Jenis.WARNA));
        for (VBox k : new VBox[]{k1, k2, k3}) k.setSpacing(14);
        HBox tiga = Ui.kolomSama(16, k1, k2, k3);
        tiga.setAlignment(javafx.geometry.Pos.TOP_LEFT);
        for (javafx.scene.Node n : tiga.getChildren()) ((Region) n).setMaxHeight(Region.USE_PREF_SIZE);

        judulForm = Ui.judulKartu("");
        lblA = Ui.label("", "field-label");
        lblB = Ui.label("", "field-label");
        tfA = new TextField();
        tfB = new TextField();
        VBox fa = new VBox(6, lblA, tfA), fb = new VBox(6, lblB, tfB);
        Button simpan = Ui.primer("Simpan");
        simpan.setOnAction(e -> simpan());
        Button batal = Ui.sekunder("Batal");
        batal.setOnAction(e -> mulai(Jenis.WARNA, null));
        HBox baris = new HBox(16, fa, fb, simpan, batal);
        baris.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        HBox.setHgrow(fa, Priority.ALWAYS);
        HBox.setHgrow(fb, Priority.ALWAYS);
        tfA.setMaxWidth(Double.MAX_VALUE);
        tfB.setMaxWidth(Double.MAX_VALUE);
        VBox form = Ui.kartu(judulForm, baris);
        form.setSpacing(12);

        muat();
        mulai(Jenis.WARNA, null);
        app.tampil(MainApp.LAYANAN, "Kelola Layanan", new VBox(16, ket, barisTambah, tiga, form));
    }

    private Button tombolTambah(Jenis j) {
        Button b = Ui.sekunder("+ Tambah");
        b.setOnAction(e -> mulai(j, null));
        return b;
    }

    private Button ubah(Jenis j, Object o) {
        Button b = Ui.link("Ubah");
        b.setOnAction(e -> mulai(j, o));
        return b;
    }

    private void muat() {
        dLayanan.setAll(app.toko.getDaftarLayanan());
        dUkuran.setAll(app.toko.getDaftarUkuran());
        dWarna.setAll(app.toko.getDaftarWarna());
    }

    private void mulai(Jenis j, Object o) {
        jenis = j;
        diubah = o;
        boolean baru = o == null;
        switch (j) {
            case LAYANAN:
                judulForm.setText(baru ? "Tambah Layanan Baru" : "Ubah Layanan");
                lblA.setText("Nama Layanan"); lblB.setText("Harga Dasar (A4)");
                tfA.setPromptText("mis. Laminasi"); tfB.setPromptText("Rp 0");
                tfA.setText(baru ? "" : ((LayananCetak) o).getNama());
                tfB.setText(baru ? "" : String.valueOf((long) ((LayananCetak) o).getHargaDasar()));
                break;
            case UKURAN:
                judulForm.setText(baru ? "Tambah Ukuran Kertas Baru" : "Ubah Ukuran Kertas");
                lblA.setText("Nama Ukuran"); lblB.setText("Pengali Harga");
                tfA.setPromptText("mis. A5"); tfB.setPromptText("1,0");
                tfA.setText(baru ? "" : ((UkuranKertas) o).getNama());
                tfB.setText(baru ? "" : String.valueOf(((UkuranKertas) o).getPengali()));
                break;
            default:
                judulForm.setText(baru ? "Tambah Jenis Warna Baru" : "Ubah Jenis Warna");
                lblA.setText("Nama Warna"); lblB.setText("Tambahan Harga");
                tfA.setPromptText("mis. Foto Glossy"); tfB.setPromptText("Rp 0");
                tfA.setText(baru ? "" : ((JenisWarna) o).getNama());
                tfB.setText(baru ? "" : String.valueOf((long) ((JenisWarna) o).getTambahanHarga()));
        }
    }

    private void simpan() {
        try {
            String nama = tfA.getText();
            if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama wajib diisi");
            switch (jenis) {
                case LAYANAN: {
                    double harga = Ui.angka(tfB.getText(), "Harga");
                    if (diubah == null) app.toko.tambahLayanan(nama, harga);
                    else { LayananCetak l = (LayananCetak) diubah; l.setNama(nama.trim()); l.setHargaDasar(harga); }
                    break;
                }
                case UKURAN: {
                    double p = Ui.desimal(tfB.getText(), "Pengali");
                    if (diubah == null) app.toko.tambahUkuran(nama, p);
                    else { UkuranKertas u = (UkuranKertas) diubah; u.setPengali(p); u.setNama(nama.trim()); }
                    break;
                }
                default: {
                    double t = Ui.angka(tfB.getText(), "Tambahan harga");
                    if (diubah == null) app.toko.tambahWarna(nama, t);
                    else { JenisWarna w = (JenisWarna) diubah; w.setTambahanHarga(t); w.setNama(nama.trim()); }
                }
            }
            muat();
            // refresh tampilan tabel agar nilai yang diubah ikut diperbarui
            mulai(Jenis.WARNA, null);
        } catch (Exception ex) {
            Ui.error(ex.getMessage());
        }
    }
}
