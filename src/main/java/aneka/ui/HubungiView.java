package aneka.ui;

import aneka.model.*;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.*;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Halaman "Hubungi": tombol WhatsApp dua arah (Figma H1-H3). */
class HubungiView {
    private final MainApp app;
    private String pratinjau;

    HubungiView(MainApp app) { this.app = app; }

    // ----- pesan otomatis -----
    static String namaDepan(String nama) { return nama.trim().split("\\s+")[0]; }

    static String pesanDariPelanggan(Pesanan p) {
        return "Halo, saya " + p.getPelanggan().getNama() + ". Saya ingin bertanya tentang pesanan " + p.getKode() + ".";
    }
    static String pesanKePelanggan(Akun pengirim, Pesanan p) {
        String dari = pengirim.getRole() == Role.PEMILIK ? "Pemilik Aneka Galery Printing" : namaDepan(pengirim.getNama()) + " dari Aneka Galery Printing";
        return "Halo Kak " + namaDepan(p.getPelanggan().getNama()) + ", saya " + dari
                + ". Saya ingin menginformasikan pesanan " + p.getKode() + ".";
    }

    void tampil() {
        Role role = app.akun.getRole();
        List<Pesanan> berjalan = app.toko.getDaftarPesanan().stream()
                .sorted((a, b) -> Integer.compare(b.getId(), a.getId())).collect(Collectors.toList());

        String ket;
        List<Node> kiri = new ArrayList<>();
        Pesanan acuan = null;

        if (role == Role.PELANGGAN) {
            ket = "Hubungi karyawan yang sedang mengerjakan pesananmu, atau hubungi Pemilik, langsung lewat WhatsApp.";
            VBox k = Ui.kartu("Karyawan yang Mengerjakan Pesanan Saya");
            k.setSpacing(0);
            boolean ada = false;
            for (Pesanan p : berjalan) {
                if (!p.getPelanggan().getNama().equalsIgnoreCase(app.akun.getNama())) continue;
                if (p.getStatus() != StatusPesanan.DITERIMA && p.getStatus() != StatusPesanan.DIPROSES) continue;
                if (p.getKaryawan() == null) continue;
                String pesan = pesanDariPelanggan(p);
                if (pratinjau == null) pratinjau = pesan;
                tambahBaris(k, ada, p.getKaryawan().getNama(),
                        "Karyawan · " + p.getKode() + " · " + p.getKaryawan().getKontak(), true, p.getKaryawan().getKontak(), pesan);
                ada = true;
            }
            if (!ada) k.getChildren().add(Ui.hint("Belum ada karyawan yang mengerjakan pesananmu."));
            kiri.add(k);
            kiri.add(kartuPemilik("Halo, saya " + app.akun.getNama() + ". Saya ingin bertanya."));
        } else if (role == Role.KARYAWAN) {
            ket = "Hubungi pelanggan dari pesanan yang sedang kamu kerjakan, atau hubungi Pemilik, langsung lewat WhatsApp.";
            VBox k = Ui.kartu("Pelanggan dari Pesanan Saya");
            k.setSpacing(0);
            boolean ada = false;
            for (Pesanan p : berjalan) {
                if (p.getKaryawan() == null || !p.getKaryawan().getId().equals(app.akun.getId())) continue;
                if (p.getStatus() != StatusPesanan.DITERIMA && p.getStatus() != StatusPesanan.DIPROSES) continue;
                String pesan = pesanKePelanggan(app.akun, p);
                if (pratinjau == null) pratinjau = pesan;
                tambahBaris(k, ada, p.getPelanggan().getNama(),
                        "Pelanggan · " + p.getKode() + " · " + p.getPelanggan().getKontak(), true, p.getPelanggan().getKontak(), pesan);
                ada = true;
            }
            if (!ada) k.getChildren().add(Ui.hint("Belum ada pesanan yang sedang kamu kerjakan."));
            kiri.add(k);
            kiri.add(kartuPemilik("Halo, saya " + app.akun.getNama() + " (karyawan). Saya ingin bertanya."));
        } else {
            ket = "Hubungi karyawan atau pelanggan langsung lewat WhatsApp.";
            VBox k = Ui.kartu("Karyawan");
            k.setSpacing(0);
            boolean ada = false;
            Pesanan terbaru = berjalan.isEmpty() ? null : berjalan.get(0);
            for (Akun a : app.toko.getKaryawan()) {
                String pesan = "Halo " + namaDepan(a.getNama()) + ", saya Pemilik Aneka Galery Printing."
                        + (terbaru == null ? "" : " Saya ingin menanyakan pesanan " + terbaru.getKode() + ".");
                if (pratinjau == null) pratinjau = pesan;
                tambahBaris(k, ada, a.getNama(), "Karyawan · " + a.getKontak(), false, a.getKontak(), pesan);
                ada = true;
            }
            if (!ada) k.getChildren().add(Ui.hint("Belum ada karyawan."));
            kiri.add(k);

            VBox pl = Ui.kartu("Pelanggan dari Pesanan");
            pl.setSpacing(0);
            boolean adaP = false;
            int n = 0;
            for (Pesanan p : berjalan) {
                if (n++ >= 5) break;
                String pesan = pesanKePelanggan(app.akun, p);
                tambahBaris(pl, adaP, p.getPelanggan().getNama(),
                        "Pelanggan · " + p.getKode() + " · " + p.getPelanggan().getKontak(),
                        p.getStatus() == StatusPesanan.DITERIMA, p.getPelanggan().getKontak(), pesan);
                adaP = true;
            }
            if (!adaP) pl.getChildren().add(Ui.hint("Belum ada pesanan."));
            kiri.add(pl);
        }

        VBox kolKiri = new VBox(16);
        kolKiri.getChildren().addAll(kiri);

        Label bubbleText = Ui.label(pratinjau == null ? "Pesan akan terisi otomatis sesuai kontak yang dipilih." : pratinjau, "summary-val");
        bubbleText.setWrapText(true);
        VBox bubble = new VBox(bubbleText);
        bubble.getStyleClass().add("bubble");
        VBox kartuPesan = Ui.kartu("Pesan Otomatis di WhatsApp", bubble,
                Ui.hint("Tombol Hubungi langsung membuka WhatsApp ke nomor kontak orang yang dituju, dengan pesan di atas sudah terisi."));
        VBox kartuCatatan = Ui.kartu("Catatan", Ui.hint("Nomor WhatsApp diambil dari data kontak masing-masing user."));
        VBox kanan = new VBox(16, kartuPesan, kartuCatatan);

        VBox isi = new VBox(12, Ui.muted(ket), Ui.duaKolomLebar(kolKiri, kanan, 340));
        app.tampil(MainApp.HUBUNGI, "Hubungi", isi);
    }

    private VBox kartuPemilik(String pesan) {
        Akun pm = app.toko.getPemilik();
        VBox k = Ui.kartu("Pemilik");
        k.setSpacing(0);
        if (pm == null) { k.getChildren().add(Ui.hint("Data pemilik belum tersedia.")); return k; }
        tambahBaris(k, false, pm.getNama(), "Pemilik · " + pm.getKontak(), false, pm.getKontak(), pesan);
        return k;
    }

    private void tambahBaris(VBox kartu, boolean pakaiGaris, String nama, String sub, boolean belum, String kontak, String pesan) {
        if (pakaiGaris) {
            Region g = Ui.garis();
            VBox.setMargin(g, new javafx.geometry.Insets(10, 0, 10, 0));
            kartu.getChildren().add(g);
        } else {
            kartu.getChildren().get(0).setStyle("-fx-padding: 0 0 10 0;");
        }
        Region av = new Region();
        av.setMinSize(40, 40); av.setMaxSize(40, 40);
        av.setStyle("-fx-background-color: #dedee5; -fx-background-radius: 20;");
        VBox teks = new VBox(2, Ui.label(nama, "summary-val", "bold"), Ui.muted(sub));
        ((Label) teks.getChildren().get(0)).setStyle("-fx-font-size: 14px; -fx-font-weight: 500;");
        HBox kirisHBox = Ui.hbox(12, av, teks);
        if (belum) kirisHBox.getChildren().add(Ui.pill("Belum", "belum"));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Button wa = Ui.tombol("Hubungi via WhatsApp", "btn-green");
        wa.setOnAction(e -> app.whatsapp(kontak, pesan));
        HBox baris = new HBox(12, kirisHBox, sp, wa);
        baris.setAlignment(Pos.CENTER_LEFT);
        kartu.getChildren().add(baris);
    }
}
