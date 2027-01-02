package aneka.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import aneka.model.ItemPesanan;
import aneka.model.MetodeBayar;
import aneka.model.Pembayaran;
import aneka.model.Pesanan;
import aneka.model.StatusPesanan;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Halaman "Konfirmasi Pembayaran" (Figma 09). Untuk pelanggan tampil sebagai detail pesanan (hanya baca). */
class KonfirmasiView {
    private final MainApp app;

    KonfirmasiView(MainApp app) { this.app = app; }

    /** Dari menu: buka pesanan tertua yang masih perlu dikonfirmasi. */
    void tampilAntrian() {
        Pesanan p = app.toko.getDaftarPesanan().stream()
                .filter(x -> x.getStatus() != StatusPesanan.DIBATALKAN)
                .filter(x -> x.getStatus() != StatusPesanan.SELESAI
                        || (x.getMetode() == MetodeBayar.QRIS && !x.getPembayaran().isLunas()))
                .min(Comparator.comparingInt(Pesanan::getId)).orElse(null);
        if (p != null) { tampil(p); return; }
        VBox kosong = Ui.kartu("Konfirmasi Pembayaran",
                Ui.hint("Tidak ada pesanan yang perlu dikonfirmasi. Pilih pesanan dari Riwayat Pesanan untuk melihat detailnya."));
        Button ke = Ui.primer("Buka Riwayat Pesanan");
        ke.setOnAction(e -> app.buka(MainApp.RIWAYAT));
        kosong.getChildren().add(ke);
        app.tampil(MainApp.KONFIRMASI, "Konfirmasi Pembayaran", kosong);
    }

    void tampil(Pesanan p) {
        boolean staf = app.isStaf();
        boolean terkunci = p.getStatus() == StatusPesanan.DIBATALKAN;

        Button kembaliLink = Ui.link("‹ Riwayat Pesanan");
        kembaliLink.setOnAction(e -> app.buka(MainApp.RIWAYAT));
        Label crumb = Ui.muted("/  " + p.getKode());
        HBox breadcrumb = Ui.hbox(8, kembaliLink, crumb);

        // ----- Info Pesanan (2 kolom) -----
        GridPane info = new GridPane();
        info.setHgap(28);
        info.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints(), c2 = new ColumnConstraints();
        c1.setPercentWidth(50); c2.setPercentWidth(50);
        info.getColumnConstraints().addAll(c1, c2);
        info.add(Ui.baris("Pelanggan", p.getPelanggan().getNama()), 0, 0);
        info.add(Ui.baris("Deadline", Ui.tanggal(p.getDeadline())), 1, 0);
        info.add(Ui.baris("Tanggal", Ui.tanggal(p.getTanggal())), 0, 1);
        info.add(Ui.baris("Metode", p.getMetode().toString()), 1, 1);
        VBox kartuInfo = Ui.kartu("Info Pesanan", info);

        // ----- Item + harga -----
        List<TextField> hargaField = new ArrayList<>();
        GridPane grid = new GridPane();
        grid.setStyle("-fx-border-color: #d9d9e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        String[] kepala = {"Layanan", "Ukuran", "Warna", "Jumlah", "Harga"};
        double[] pct = {24, 17, 22, 17, 20};
        for (int i = 0; i < kepala.length; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(pct[i]);
            grid.getColumnConstraints().add(cc);
            Label h = Ui.label(kepala[i], "muted", "bold");
            h.setStyle("-fx-font-weight: 500;");
            StackPane cell = new StackPane(h);
            cell.setAlignment(Pos.CENTER_LEFT);
            cell.setPadding(new Insets(9, 12, 9, 12));
            cell.setStyle("-fx-background-color: #f6f7f9; -fx-background-radius: " + (i == 0 ? "8 0 0 0" : i == kepala.length - 1 ? "0 8 0 0" : "0") + ";");
            grid.add(cell, i, 0);
        }
        int r = 1;
        for (ItemPesanan it : p.getItems()) {
            String[] v = {it.getLayanan().getNama(), it.getUkuran().getNama(), it.getWarna().getNama(), String.valueOf(it.getJumlah())};
            for (int i = 0; i < v.length; i++) grid.add(sel(new Label(v[i])), i, r);
            if (staf && !terkunci) {
                TextField tf = new TextField(Ui.rupiah(it.hitungSubtotal()));
                tf.setPrefHeight(32); tf.setMinHeight(32);
                tf.setStyle("-fx-font-size: 13px;");
                hargaField.add(tf);
                StackPane cell = new StackPane(tf);
                cell.setPadding(new Insets(4, 8, 4, 8));
                cell.setStyle("-fx-border-color: #e9e9ee; -fx-border-width: 1 0 0 0;");
                grid.add(cell, 4, r);
            } else {
                grid.add(sel(new Label(Ui.rupiah(it.hitungSubtotal()))), 4, r);
            }
            r++;
        }
        Label total = Ui.label(Ui.rupiah(p.hitungTotal()), "total-big");
        total.setStyle("-fx-font-size: 18px;");
        VBox kartuItem = Ui.kartu("Item Pesanan dan Harga", grid,
                Ui.hint(staf ? "Karyawan dapat mengubah harga sesuai pesanan." : "Harga ditentukan oleh karyawan sesuai pesanan."),
                Ui.garis(), Ui.baris("Total", total));
        kartuItem.setSpacing(12);

        VBox kiri = new VBox(16, kartuInfo, kartuItem, Berkas.kartu(p));

        // ----- Pembayaran -----
        VBox kartuBayar;
        Pembayaran pb = p.getPembayaran();
        if (p.getMetode() == MetodeBayar.QRIS) {
            kartuBayar = Ui.kartu("Pembayaran QRIS",
                    Ui.baris("Total Tagihan", Ui.rupiah(pb.getTagihan())),
                    Ui.baris("Dibayar", Ui.rupiah(pb.getTerbayar())),
                    Ui.baris("Sisa Bayar", Ui.rupiah(pb.getSisa())),
                    Ui.baris("Status Lunas", Ui.pillLunas(p)));
            if (adaBanner(p)) {
                kartuBayar.getChildren().add(Ui.hint("Banner via QRIS wajib DP 50%: " + Ui.rupiah(p.hitungTotal() / 2)));
            }
        } else {
            kartuBayar = Ui.kartu("Pembayaran Cash",
                    Ui.baris("Total Tagihan", Ui.rupiah(pb.getTagihan())),
                    Ui.hint("Bayar langsung di kasir. Pada metode Cash tidak ada status lunas dan pelunasan."));
        }
        kartuBayar.setSpacing(8);
        VBox kanan = new VBox(16, kartuBayar);

        // ----- Konfirmasi (khusus karyawan / pemilik) -----
        if (staf) {
            ComboBox<String> cbStatus = new ComboBox<>(FXCollections.observableArrayList("Belum", "Diproses", "Selesai", "Dibatalkan"));
            cbStatus.setValue(Ui.labelStatus(p.getStatus()));
            cbStatus.setMaxWidth(Double.MAX_VALUE);
            cbStatus.setDisable(terkunci);
            TextField tfNominal = new TextField();
            tfNominal.setPromptText("Kosongkan jika belum bayar");
            tfNominal.setDisable(terkunci);
            Button ya = Ui.lebar(Ui.primer("Ya, Konfirmasi"));
            ya.setDisable(terkunci);
            ya.setOnAction(e -> konfirmasi(p, hargaField, cbStatus.getValue(), tfNominal.getText()));
            Button tidak = Ui.lebar(Ui.sekunder("Tidak"));
            tidak.setOnAction(e -> app.buka(MainApp.RIWAYAT));
            VBox kartuKonf = Ui.kartu("Konfirmasi", Ui.field("Status Pesanan", cbStatus));
            if (p.getMetode() == MetodeBayar.QRIS) {
                kartuKonf.getChildren().add(Ui.field("Nominal Dibayar Sekarang", tfNominal));
            }
            kartuKonf.getChildren().addAll(
                    Ui.hint(terkunci ? "Pesanan sudah dibatalkan dan tidak dapat diubah."
                            : "Pesanan dikonfirmasi jika karyawan memilih Ya."),
                    ya, tidak);
            kartuKonf.setSpacing(12);
            kanan.getChildren().add(kartuKonf);
        }

        VBox isi = new VBox(14, breadcrumb, Ui.duaKolomLebar(kiri, kanan, 340));
        app.tampil(staf ? MainApp.KONFIRMASI : MainApp.RIWAYAT, staf ? "Konfirmasi Pembayaran" : "Detail Pesanan", isi);
    }

    private boolean adaBanner(Pesanan p) {
        return p.getItems().stream().anyMatch(i -> i.getLayanan().getNama().equalsIgnoreCase("Banner"));
    }

    private StackPane sel(Label l) {
        StackPane s = new StackPane(l);
        s.setAlignment(Pos.CENTER_LEFT);
        s.setPadding(new Insets(12));
        s.setStyle("-fx-border-color: #e9e9ee; -fx-border-width: 1 0 0 0;");
        return s;
    }

    private void konfirmasi(Pesanan p, List<TextField> hargaField, String statusLabel, String teksNominal) {
        try {
            // 1. validasi harga dan nominal sebelum ada yang diubah
            List<ItemPesanan> items = p.getItems();
            List<Double> baru = new ArrayList<>();
            double totalBaru = 0;
            for (int i = 0; i < hargaField.size(); i++) {
                double harga = Ui.angka(hargaField.get(i).getText(), "Harga item " + (i + 1));
                if (harga < 0) throw new IllegalArgumentException("Harga tidak boleh negatif");
                baru.add(harga);
                totalBaru += harga;
            }
            double nominal = teksNominal.isBlank() ? 0 : Ui.angka(teksNominal, "Nominal");
            double terbayar = p.getPembayaran().getTerbayar();
            if (nominal < 0) throw new IllegalArgumentException("Nominal tidak boleh negatif");
            if (nominal > 0 && nominal > totalBaru - terbayar) {
                throw new IllegalArgumentException("Nominal melebihi sisa bayar");
            }

            StatusPesanan tujuan = p.getStatus();
            switch (statusLabel) {
                case "Belum": tujuan = StatusPesanan.DITERIMA; break;
                case "Diproses": tujuan = StatusPesanan.DIPROSES; break;
                case "Selesai": tujuan = StatusPesanan.SELESAI; break;
                case "Dibatalkan": tujuan = StatusPesanan.DIBATALKAN; break;
                default: break;
            }
            // 2. aturan DP banner via QRIS
            boolean dikerjakan = tujuan == StatusPesanan.DIPROSES || tujuan == StatusPesanan.SELESAI;
            if (dikerjakan && p.getMetode() == MetodeBayar.QRIS && adaBanner(p)
                    && terbayar + nominal < totalBaru / 2) {
                throw new IllegalStateException("Banner via QRIS wajib DP 50% (" + Ui.rupiah(totalBaru / 2) + ")");
            }
            // 3. terapkan status, harga, lalu pembayaran
            if (tujuan != p.getStatus()) app.toko.ubahStatusBertahap(p, tujuan);
            for (int i = 0; i < baru.size(); i++) {
                if (Math.round(baru.get(i)) != Math.round(items.get(i).hitungSubtotal())) items.get(i).setHargaManual(baru.get(i));
            }
            p.sinkronTagihan();
            if (nominal > 0) app.toko.catatPembayaran(p, nominal);
            Ui.info("Pesanan dikonfirmasi", p.getKode() + " berhasil dikonfirmasi.");
            app.buka(MainApp.RIWAYAT);
        } catch (Exception ex) {
            Ui.error(ex.getMessage());
        }
    }
}