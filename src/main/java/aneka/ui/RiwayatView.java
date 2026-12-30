package aneka.ui;

import aneka.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.stream.Collectors;

/** Halaman "Riwayat Pesanan" (Figma 07 & H4/H6). Pelanggan hanya melihat pesanannya sendiri. */
class RiwayatView {
    private final MainApp app;
    private final ObservableList<Pesanan> data = FXCollections.observableArrayList();
    private TextField tfCari;
    private ComboBox<String> cbStatus;

    RiwayatView(MainApp app) { this.app = app; }

    void tampil() {
        boolean pelanggan = !app.isStaf();

        tfCari = new TextField();
        tfCari.setPromptText(pelanggan ? "Cari ID pesanan..." : "Cari...");
        tfCari.setPrefWidth(300);
        cbStatus = new ComboBox<>(FXCollections.observableArrayList("Semua Status", "Belum", "Diproses", "Selesai", "Dibatalkan"));
        cbStatus.getSelectionModel().selectFirst();
        cbStatus.setPrefWidth(180);
        tfCari.textProperty().addListener((o, a, b) -> muat());
        cbStatus.setOnAction(e -> muat());

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox filter = Ui.hbox(12, tfCari, cbStatus, sp);
        if (pelanggan) {
            filter.getChildren().add(Ui.muted("Pelanggan hanya dapat melihat pesanan"));
        } else {
            Button buat = Ui.primer("+ Buat Pesanan");
            buat.setOnAction(e -> app.buka(MainApp.BUAT));
            filter.getChildren().add(buat);
        }

        TableView<Pesanan> tv;
        Node aksi;
        if (pelanggan) {
            tv = Ui.tabel(data, "Belum ada pesanan",
                    Ui.<Pesanan>kolom("ID Pesanan", 80, Pesanan::getKode),
                    Ui.<Pesanan>kolom("Tanggal", 100, p -> Ui.tanggal(p.getTanggal())),
                    Ui.<Pesanan>kolom("Deadline", 100, p -> Ui.tanggal(p.getDeadline())),
                    Ui.<Pesanan>kolom("Total", 90, p -> Ui.rupiah(p.hitungTotal())),
                    Ui.<Pesanan>kolom("Metode", 70, p -> p.getMetode().toString()),
                    Ui.<Pesanan>kolomNode("Status Pesanan", 110, Ui::pillStatus),
                    Ui.<Pesanan>kolomNode("Status Lunas", 110, Ui::pillLunas),
                    Ui.<Pesanan>kolomNode("Aksi", 230, this::aksi));
        } else {
            tv = Ui.tabel(data, "Belum ada pesanan",
                    Ui.<Pesanan>kolom("ID Pesanan", 80, Pesanan::getKode),
                    Ui.<Pesanan>kolom("Pelanggan", 110, p -> p.getPelanggan().getNama()),
                    Ui.<Pesanan>kolom("Tanggal", 100, p -> Ui.tanggal(p.getTanggal())),
                    Ui.<Pesanan>kolom("Total", 90, p -> Ui.rupiah(p.hitungTotal())),
                    Ui.<Pesanan>kolom("Metode", 70, p -> p.getMetode().toString()),
                    Ui.<Pesanan>kolomNode("Status Pesanan", 110, Ui::pillStatus),
                    Ui.<Pesanan>kolomNode("Status Lunas", 110, Ui::pillLunas),
                    Ui.<Pesanan>kolomNode("Aksi", 230, this::aksi));
        }
        VBox kartu = Ui.kartu(pelanggan ? "Riwayat Pesanan Saya" : "Semua Pesanan", tv);
        kartu.setSpacing(12);

        Label catatan = Ui.hint(pelanggan
                ? "Tombol Hubungi muncul di pesanan berstatus Belum. Klik: WhatsApp terbuka ke karyawan yang mengerjakan, pesan terisi otomatis."
                : "Karyawan dan Pemilik dapat melihat dan mengonfirmasi pesanan.");

        muat();
        VBox isi = new VBox(16, filter, kartu, catatan);
        app.tampil(MainApp.RIWAYAT, "Riwayat Pesanan", isi);
    }

    private Node aksi(Pesanan p) {
        Button lihat = Ui.link("Lihat ›");
        lihat.setMinWidth(Region.USE_PREF_SIZE);
        lihat.setOnAction(e -> app.bukaKonfirmasi(p));
        HBox h = Ui.hbox(6, lihat);
        h.setAlignment(Pos.CENTER_LEFT);
        if (p.getStatus() == StatusPesanan.DITERIMA) {
            Button hub = Ui.tombol("Hubungi", "btn-green");
            hub.getStyleClass().add("btn-small");
            hub.setMinWidth(Region.USE_PREF_SIZE);
            hub.setOnAction(e -> {
                if (app.isStaf()) {
                    app.whatsapp(p.getPelanggan().getKontak(), HubungiView.pesanKePelanggan(app.akun, p));
                } else if (p.getKaryawan() != null) {
                    app.whatsapp(p.getKaryawan().getKontak(), HubungiView.pesanDariPelanggan(p));
                } else {
                    Ui.error("Belum ada karyawan yang mengerjakan pesanan ini");
                }
            });
            h.getChildren().add(hub);
        }
        return h;
    }

    private void muat() {
        String cari = tfCari == null ? "" : tfCari.getText().trim().toLowerCase();
        String st = cbStatus == null ? "Semua Status" : cbStatus.getValue();
        List<Pesanan> hasil = app.toko.getDaftarPesanan().stream()
                .filter(p -> app.isStaf() || p.getPelanggan().getNama().equalsIgnoreCase(app.akun.getNama()))
                .filter(p -> "Semua Status".equals(st) || Ui.labelStatus(p.getStatus()).equals(st))
                .filter(p -> cari.isEmpty() || p.getKode().toLowerCase().contains(cari)
                        || p.getPelanggan().getNama().toLowerCase().contains(cari))
                .sorted((a, b) -> Integer.compare(b.getId(), a.getId()))
                .collect(Collectors.toList());
        data.setAll(hasil);
    }
}
