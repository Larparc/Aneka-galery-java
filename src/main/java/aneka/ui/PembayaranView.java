package aneka.ui;

import aneka.model.*;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Halaman "Pilih Metode Pembayaran" Cash / QRIS (Figma 04 & 05). */
class PembayaranView {
    private final MainApp app;
    private final DraftPesanan draft;

    PembayaranView(MainApp app) {
        this.app = app;
        this.draft = app.draft;
    }

    void tampil() {
        MetodeBayar m = draft.metode;
        String kode = app.toko.kodePesananBerikutnya();
        double total = draft.total();

        VBox kartuPesanan = Ui.kartu("Pesanan " + kode,
                Ui.baris("Pelanggan", draft.nama),
                Ui.baris("Jumlah Item", String.valueOf(draft.items.size())),
                Ui.baris("Total", Ui.label(Ui.rupiah(total), "summary-val", "bold")));
        kartuPesanan.setSpacing(8);

        HBox pilih = Ui.kolomSama(12, radio(MetodeBayar.CASH, m), radio(MetodeBayar.QRIS, m));
        VBox kartuMetode = Ui.kartu("Metode Pembayaran", pilih);
        kartuMetode.setSpacing(14);

        VBox kartuDetail;
        if (m == MetodeBayar.CASH) {
            kartuDetail = Ui.kartu("Pembayaran Tunai",
                    Ui.hint("Bayar langsung di kasir. Pada metode Cash tidak ada status lunas dan pelunasan."));
        } else {
            Label qr = Ui.label("QRIS", "muted");
            StackPane kotak = new StackPane(qr);
            kotak.getStyleClass().add("qris-box");
            VBox rincian = new VBox(8,
                    Ui.baris("Total Tagihan", Ui.rupiah(total)),
                    Ui.baris("Dibayar", Ui.rupiah(0)),
                    Ui.baris("Sisa Bayar", Ui.rupiah(total)),
                    Ui.baris("Status Lunas", Ui.pill("Belum Lunas", "belum")),
                    Ui.hint("Status lunas dan pelunasan hanya muncul untuk QRIS."));
            HBox.setHgrow(rincian, Priority.ALWAYS);
            HBox isi = new HBox(20, kotak, rincian);
            isi.setAlignment(Pos.TOP_LEFT);
            kartuDetail = Ui.kartu("Pembayaran QRIS", isi);
        }

        VBox kiri = new VBox(16, kartuPesanan, kartuMetode, kartuDetail);

        VBox ringkasan = Ui.kartu("Ringkasan",
                Ui.baris("Metode", m.toString()),
                Ui.baris("Total", Ui.label(Ui.rupiah(total), "summary-val", "bold")));
        if (m == MetodeBayar.QRIS) ringkasan.getChildren().add(Ui.baris("Status Lunas", "Belum Lunas"));
        Button simpan = Ui.lebar(Ui.primer("Simpan Pesanan"));
        simpan.setOnAction(e -> simpan());
        Button kembali = Ui.lebar(Ui.sekunder("Kembali"));
        kembali.setOnAction(e -> new BuatPesananView(app).tampil());
        ringkasan.getChildren().addAll(Ui.garis(), simpan, kembali);
        ringkasan.setSpacing(8);

        app.tampil(MainApp.BUAT, "Pilih Metode Pembayaran – " + m, Ui.duaKolom(kiri, new VBox(ringkasan)));
    }

    private HBox radio(MetodeBayar m, MetodeBayar aktif) {
        Region dot = new Region();
        dot.getStyleClass().add(m == aktif ? "radio-dot-on" : "radio-dot-off");
        HBox h = new HBox(10, dot, new Label(m.toString()));
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("radio-card");
        if (m == aktif) h.getStyleClass().add("selected");
        h.setOnMouseClicked(e -> { draft.metode = m; tampil(); });
        return h;
    }

    private void simpan() {
        try {
            java.io.File berkas = draft.berkas;
            if (berkas == null || !berkas.isFile()) throw new IllegalArgumentException("File tidak ditemukan, pilih ulang filenya");
            Pelanggan pl = app.toko.cariAtauBuatPelanggan(draft.nama, draft.kontak);
            Pesanan p = app.toko.buatPesanan(pl, new java.util.ArrayList<>(draft.items), draft.metode);
            draft.kosongkan();
            Berkas.simpan(p, berkas);
            Ui.info("Pesanan tersimpan", "Pesanan " + p.getKode() + " tersimpan.\nTotal: " + Ui.rupiah(p.hitungTotal())
                    + "\nMetode: " + p.getMetode());
            app.buka(MainApp.RIWAYAT);
        } catch (Exception ex) {
            Ui.error(ex.getMessage());
        }
    }
}
