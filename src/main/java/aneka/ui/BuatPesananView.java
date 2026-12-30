package aneka.ui;

import aneka.model.*;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

/** Halaman "Buat Pesanan" (Figma 03 / 08L). */
class BuatPesananView {
    private final MainApp app;
    private final DraftPesanan draft;

    BuatPesananView(MainApp app) {
        this.app = app;
        this.draft = app.draft;
    }

    void tampil() {
        boolean pelanggan = app.akun.getRole() == Role.PELANGGAN;
        if (pelanggan && draft.nama.isBlank()) {
            draft.nama = app.akun.getNama();
            if (draft.kontak.isBlank()) draft.kontak = app.akun.getKontak() == null ? "" : app.akun.getKontak();
        }

        // ----- Data Pesanan -----
        TextField tfNama = new TextField(draft.nama);
        tfNama.setPromptText(pelanggan ? "Nama akun yang login" : "Nama pelanggan");
        tfNama.setDisable(pelanggan);
        TextField tfKontak = new TextField(draft.kontak);
        tfKontak.setPromptText("08xx-xxxx-xxxx");
        tfNama.textProperty().addListener((o, a, b) -> draft.nama = b);
        tfKontak.textProperty().addListener((o, a, b) -> draft.kontak = b);
        HBox dataRow = Ui.kolomSama(16, Ui.field("Pelanggan", tfNama), Ui.field("no kontak", tfKontak));
        VBox kartuData = Ui.kartu("Data Pesanan", dataRow);

        // ----- Item Pesanan -----
        ComboBox<LayananCetak> cbLayanan = combo("Pilih layanan", app.toko.getDaftarLayanan());
        ComboBox<UkuranKertas> cbUkuran = combo("Pilih ukuran", app.toko.getDaftarUkuran());
        ComboBox<JenisWarna> cbWarna = combo("Pilih warna", app.toko.getDaftarWarna());
        TextField tfJumlah = new TextField("1");
        HBox pilihan = Ui.kolomSama(12, Ui.field("Layanan", cbLayanan), Ui.field("Ukuran Kertas", cbUkuran),
                Ui.field("Jenis Warna", cbWarna), Ui.field("Jumlah", tfJumlah));

        Label infoPemilik = Ui.hint("Pilihan layanan, ukuran, dan warna diatur oleh Pemilik.");

        Button btnFile = Ui.sekunder("+ Tambah File");
        btnFile.getStyleClass().add("btn-small");
        Label lblFile = Ui.muted(draft.berkas == null ? "" : draft.berkas.getName());
        Label wajib = Ui.label("wajib*", "error-text");
        wajib.visibleProperty().bind(Bindings.createBooleanBinding(() -> lblFile.getText().isEmpty(), lblFile.textProperty()));
        wajib.managedProperty().bind(wajib.visibleProperty());
        btnFile.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Pilih file yang akan dicetak");
            java.io.File f = fc.showOpenDialog(btnFile.getScene().getWindow());
            if (f != null) { draft.berkas = f; lblFile.setText(f.getName()); }
        });
        HBox barisFile = Ui.hbox(10, btnFile, wajib, lblFile);

        Button btnTambah = Ui.sekunder("+ Tambah Item");
        btnTambah.setOnAction(e -> {
            try {
                if (cbLayanan.getValue() == null) throw new IllegalArgumentException("Pilih layanan terlebih dahulu");
                if (cbUkuran.getValue() == null) throw new IllegalArgumentException("Pilih ukuran kertas terlebih dahulu");
                if (cbWarna.getValue() == null) throw new IllegalArgumentException("Pilih jenis warna terlebih dahulu");
                int jumlah;
                try { jumlah = Integer.parseInt(tfJumlah.getText().trim()); }
                catch (NumberFormatException nfe) { throw new IllegalArgumentException("Jumlah harus berupa angka"); }
                draft.items.add(new ItemPesanan(cbLayanan.getValue(), cbUkuran.getValue(), cbWarna.getValue(), jumlah));
                tfJumlah.setText("1");
            } catch (Exception ex) {
                Ui.error(ex.getMessage());
            }
        });

        TableView<ItemPesanan> tv = Ui.tabel(draft.items, "Belum ada item",
                Ui.<ItemPesanan>kolom("Layanan", 110, i -> i.getLayanan().getNama()),
                Ui.<ItemPesanan>kolom("Ukuran", 70, i -> i.getUkuran().getNama()),
                Ui.<ItemPesanan>kolom("Warna", 90, i -> i.getWarna().getNama()),
                Ui.<ItemPesanan>kolom("Jumlah", 70, i -> String.valueOf(i.getJumlah())),
                Ui.<ItemPesanan>kolom("Subtotal", 100, i -> Ui.rupiah(i.hitungSubtotal())),
                Ui.<ItemPesanan>kolomNode("", 60, i -> {
                    Button hapus = Ui.link("Hapus");
                    hapus.setOnAction(e -> draft.items.remove(i));
                    return hapus;
                }));

        VBox kartuItem = Ui.kartu("Item Pesanan", pilihan, infoPemilik, barisFile, btnTambah, tv);
        kartuItem.setSpacing(14);
        VBox kiri = new VBox(16, kartuData, kartuItem);

        // ----- Ringkasan -----
        Label lblJumlah = Ui.label("", "summary-val");
        Label lblSub = Ui.label("", "summary-val");
        Label lblTotal = Ui.label("", "total-big");
        Runnable hitung = () -> {
            int n = draft.items.size();
            lblJumlah.setText(String.valueOf(n));
            lblSub.setText(Ui.rupiah(draft.total()));
            lblTotal.setText(Ui.rupiah(draft.total()));
        };
        draft.items.addListener((javafx.collections.ListChangeListener<ItemPesanan>) c -> hitung.run());
        hitung.run();

        Button btnLanjut = Ui.lebar(Ui.primer("Lanjut: Pilih Metode Pembayaran"));
        btnLanjut.setOnAction(e -> {
            try {
                if (draft.nama.isBlank()) throw new IllegalArgumentException("Nama pelanggan wajib diisi");
                if (draft.items.isEmpty()) throw new IllegalArgumentException("Tambahkan minimal 1 item pesanan");
                if (draft.berkas == null) throw new IllegalArgumentException("File yang akan dicetak wajib ditambahkan");
                new PembayaranView(app).tampil();
            } catch (Exception ex) {
                Ui.error(ex.getMessage());
            }
        });
        Button btnBatal = Ui.lebar(Ui.sekunder("Batal"));
        btnBatal.setOnAction(e -> {
            if (draft.items.isEmpty() && draft.berkas == null
                    || Ui.konfirmasi("Batalkan pesanan?", "Semua isian pesanan ini akan dihapus.", "Ya, batalkan", "Kembali")) {
                draft.kosongkan();
                app.buka(MainApp.BUAT);
            }
        });
        VBox ringkasan = Ui.kartu("Ringkasan Pesanan",
                Ui.baris("Jumlah Item", lblJumlah), Ui.baris("Subtotal", lblSub), Ui.garis(),
                Ui.baris("Total (otomatis)", lblTotal), btnLanjut, btnBatal);
        VBox kanan = new VBox(ringkasan);

        app.tampil(MainApp.BUAT, "Buat Pesanan", Ui.duaKolom(kiri, kanan));
    }

    private <T> ComboBox<T> combo(String prompt, java.util.List<T> data) {
        ComboBox<T> cb = new ComboBox<>(javafx.collections.FXCollections.observableArrayList(data));
        cb.setPromptText(prompt);
        cb.setMaxWidth(Double.MAX_VALUE);
        return cb;
    }
}
