package aneka.ui;

import aneka.model.*;
import javafx.collections.FXCollections;
import javafx.print.PrinterJob;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Halaman "Laporan Penjualan" digital (Figma 13), khusus Pemilik. */
class LaporanView {
    private final MainApp app;
    private DatePicker dpDari, dpSampai;
    private VBox laporan;
    private VBox panelKanan;
    private List<String> teksLaporan = new ArrayList<>();

    LaporanView(MainApp app) { this.app = app; }

    void tampil() {
        LocalDate[] r = PendapatanView.rentangBawaan(app);
        dpDari = PendapatanView.picker(r[0]);
        dpSampai = PendapatanView.picker(r[1]);
        Button buat = Ui.primer("Buat Laporan");
        buat.setOnAction(e -> render());
        HBox filter = new HBox(16, Ui.field("Dari Tanggal", dpDari), Ui.field("Sampai Tanggal", dpSampai), buat);
        filter.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        for (javafx.scene.Node n : filter.getChildren().subList(0, 2)) HBox.setHgrow(n, Priority.ALWAYS);

        laporan = new VBox(12);
        laporan.getStyleClass().add("card");
        panelKanan = new VBox(16);
        render();
        app.tampil(MainApp.LAPORAN, "Laporan Penjualan",
                new VBox(16, Ui.kartu(filter), Ui.duaKolomLebar(laporan, panelKanan, 340)));
    }

    private void render() {
        laporan.getChildren().clear();
        panelKanan.getChildren().clear();
        LocalDate dari = dpDari.getValue(), sampai = dpSampai.getValue();
        if (dari == null || sampai == null || sampai.isBefore(dari)) {
            laporan.getChildren().add(Ui.hint("Isi rentang tanggal dengan benar (format dd/MM/yyyy)."));
            return;
        }
        List<Pesanan> list = app.toko.pesananDalamRentang(dari, sampai).stream()
                .sorted(Comparator.comparingInt(Pesanan::getId).reversed()).collect(Collectors.toList());
        String periode = "Periode " + Ui.tanggal(dari) + " – " + Ui.tanggal(sampai);

        TableView<Pesanan> t1 = Ui.tabel(FXCollections.observableArrayList(list), "Tidak ada pesanan pada periode ini",
                Ui.<Pesanan>kolom("ID Pesanan", 90, Pesanan::getKode),
                Ui.<Pesanan>kolom("Tanggal", 100, p -> Ui.tanggal(p.getTanggal())),
                Ui.<Pesanan>kolom("Pelanggan", 110, p -> p.getPelanggan().getNama()),
                Ui.<Pesanan>kolom("Total", 90, p -> Ui.rupiah(p.hitungTotal())),
                Ui.<Pesanan>kolomNode("Status", 90, Ui::pillStatus));
        TableView<Pesanan> t3 = Ui.tabel(FXCollections.observableArrayList(list), "Tidak ada invoice pada periode ini",
                Ui.<Pesanan>kolom("Invoice", 90, p -> "INV-" + String.format("%03d", p.getId())),
                Ui.<Pesanan>kolom("Tanggal", 100, p -> Ui.tanggal(p.getTanggal())),
                Ui.<Pesanan>kolom("Metode", 80, p -> p.getMetode().toString()),
                Ui.<Pesanan>kolom("Total", 90, p -> Ui.rupiah(p.hitungTotal())),
                Ui.<Pesanan>kolomNode("Status Lunas", 120, Ui::pillLunas));

        laporan.getChildren().addAll(Ui.judulKartu("Laporan Penjualan Digital"), Ui.muted(periode),
                Ui.label("1. Riwayat Pesanan", "bold"), t1, Ui.label("3. Rekap Invoice", "bold"), t3);

        // ---- metode pembayaran ----
        List<String[]> metode = new ArrayList<>();
        double masuk = 0;
        for (MetodeBayar m : MetodeBayar.values()) {
            long n = list.stream().filter(p -> p.getMetode() == m).count();
            double tot = list.stream().filter(p -> p.getMetode() == m)
                    .mapToDouble(p -> aneka.model.CaraBayar.dari(m).pendapatan(p)).sum();
            masuk += tot;
            metode.add(new String[]{m.toString(), String.valueOf(n), Ui.rupiah(tot)});
        }
        TableView<String[]> t2 = Ui.tabel(FXCollections.observableArrayList(metode), "Tidak ada data",
                Ui.<String[]>kolom("Metode", 70, a -> a[0]),
                Ui.<String[]>kolom("Jumlah", 70, a -> a[1]),
                Ui.<String[]>kolom("Total", 110, a -> a[2]));
        String totalPesanan = "Total nilai pesanan (" + list.size() + " pesanan): "
                + Ui.rupiah(list.stream().mapToDouble(Pesanan::hitungTotal).sum());
        String totalMasuk = "Total pendapatan: " + Ui.rupiah(masuk);
        laporan.getChildren().add(Ui.label(totalPesanan, "bold"));
        VBox kartuMetode = Ui.kartu("2. Metode Pembayaran", t2, Ui.label(totalMasuk, "bold"));
        kartuMetode.setSpacing(12);

        Button pdf = Ui.lebar(Ui.primer("Unduh PDF"));
        Button cetak = Ui.lebar(Ui.sekunder("Cetak"));
        VBox kartuEkspor = Ui.kartu("Ekspor", pdf, cetak);
        kartuEkspor.setSpacing(12);
        panelKanan.getChildren().addAll(kartuMetode, kartuEkspor);

        teksLaporan = susunTeks(periode, list, metode);
        teksLaporan.add("");
        teksLaporan.add(totalPesanan);
        teksLaporan.add(totalMasuk);
        pdf.setOnAction(e -> unduhPdf(dari, sampai));
        cetak.setOnAction(e -> cetak());
    }

    private List<String> susunTeks(String periode, List<Pesanan> list, List<String[]> metode) {
        List<String> t = new ArrayList<>();
        t.add("ANEKA GALERY PRINTING");
        t.add("LAPORAN PENJUALAN DIGITAL");
        t.add(periode);
        t.add("");
        t.add("1. RIWAYAT PESANAN");
        t.add(String.format("%-10s %-12s %-18s %-14s %-10s", "ID", "Tanggal", "Pelanggan", "Total", "Status"));
        for (Pesanan p : list) {
            t.add(String.format("%-10s %-12s %-18s %-14s %-10s", p.getKode(), Ui.tanggal(p.getTanggal()),
                    p.getPelanggan().getNama(), Ui.rupiah(p.hitungTotal()), Ui.labelStatus(p.getStatus())));
        }
        t.add("");
        t.add("2. METODE PEMBAYARAN");
        t.add(String.format("%-10s %-8s %-14s", "Metode", "Jumlah", "Total"));
        for (String[] m : metode) t.add(String.format("%-10s %-8s %-14s", m[0], m[1], m[2]));
        t.add("");
        t.add("3. REKAP INVOICE");
        t.add(String.format("%-10s %-12s %-8s %-14s %-12s", "Invoice", "Tanggal", "Metode", "Total", "Status Lunas"));
        for (Pesanan p : list) {
            String lunas = aneka.model.CaraBayar.dari(p.getMetode()).statusLunas(p);
            t.add(String.format("%-10s %-12s %-8s %-14s %-12s", "INV-" + String.format("%03d", p.getId()),
                    Ui.tanggal(p.getTanggal()), p.getMetode(), Ui.rupiah(p.hitungTotal()), lunas));
        }
        return t;
    }

    private void unduhPdf(LocalDate dari, LocalDate sampai) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan laporan PDF");
        fc.setInitialFileName("laporan-penjualan-" + dari + "-sd-" + sampai + ".pdf");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File f = fc.showSaveDialog(laporan.getScene().getWindow());
        if (f == null) return;
        try {
            PdfSederhana.tulis(f.toPath(), teksLaporan);
            Ui.info("Laporan tersimpan", "Laporan disimpan di:\n" + f.getAbsolutePath());
        } catch (Exception ex) {
            Ui.error("Gagal menyimpan PDF: " + ex.getMessage());
        }
    }

    private void cetak() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) { Ui.error("Printer tidak tersedia"); return; }
        if (job.showPrintDialog(laporan.getScene().getWindow())) {
            // cetak teks laporan (sama dengan PDF), dibagi per halaman
            double tinggi = job.getJobSettings().getPageLayout().getPrintableHeight();
            int perHalaman = Math.max(1, (int) (tinggi / 13));
            boolean berhasil = true;
            for (int i = 0; berhasil && i < teksLaporan.size(); i += perHalaman) {
                javafx.scene.text.Text halaman = new javafx.scene.text.Text(String.join("\n",
                        teksLaporan.subList(i, Math.min(i + perHalaman, teksLaporan.size()))));
                halaman.setFont(javafx.scene.text.Font.font("Courier New", 9));
                halaman.setTextOrigin(javafx.geometry.VPos.TOP);
                berhasil = job.printPage(halaman);
            }
            if (berhasil) job.endJob();
            else Ui.error("Pencetakan gagal");
        }
    }
}
