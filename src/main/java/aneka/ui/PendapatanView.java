package aneka.ui;

import aneka.model.*;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Halaman "Pantau Pendapatan" / Riwayat Pendapatan (Figma 12), khusus Pemilik. */
class PendapatanView {
    private final MainApp app;
    private DatePicker dpDari, dpSampai;
    private VBox hasil;

    PendapatanView(MainApp app) { this.app = app; }

    static DatePicker picker(LocalDate nilai) {
        DatePicker dp = new DatePicker(nilai);
        dp.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate d) { return d == null ? "" : Ui.FMT_TGL_ANGKA.format(d); }
            @Override public LocalDate fromString(String s) {
                try { return s == null || s.isBlank() ? null : LocalDate.parse(s.trim(), Ui.FMT_TGL_ANGKA); }
                catch (Exception e) { return null; }
            }
        });
        dp.setEditable(true);
        dp.setMaxWidth(Double.MAX_VALUE);
        return dp;
    }

    /** Rentang bawaan: dari pesanan paling awal sampai paling akhir. */
    static LocalDate[] rentangBawaan(MainApp app) {
        List<LocalDate> tgl = app.toko.getDaftarPesanan().stream().map(p -> p.getTanggal().toLocalDate()).sorted().collect(Collectors.toList());
        if (tgl.isEmpty()) return new LocalDate[]{LocalDate.now(), LocalDate.now()};
        return new LocalDate[]{tgl.get(0), tgl.get(tgl.size() - 1)};
    }

    void tampil() {
        LocalDate[] r = rentangBawaan(app);
        dpDari = picker(r[0]);
        dpSampai = picker(r[1]);
        Button tampilkan = Ui.primer("Tampilkan");
        tampilkan.setOnAction(e -> render());
        HBox filter = new HBox(16, Ui.field("Dari Tanggal", dpDari), Ui.field("Sampai Tanggal", dpSampai), tampilkan);
        filter.setAlignment(Pos.BOTTOM_LEFT);
        for (javafx.scene.Node n : filter.getChildren().subList(0, 2)) HBox.setHgrow(n, Priority.ALWAYS);
        VBox kartuFilter = Ui.kartu(filter);

        hasil = new VBox(16);
        render();
        app.tampil(MainApp.PENDAPATAN, "Riwayat Pendapatan", new VBox(16, kartuFilter, hasil));
    }

    private void render() {
        hasil.getChildren().clear();
        LocalDate dari = dpDari.getValue(), sampai = dpSampai.getValue();
        if (dari == null || sampai == null || sampai.isBefore(dari)) {
            hasil.getChildren().add(Ui.kartu(Ui.hint("Isi rentang tanggal dengan benar (format dd/MM/yyyy).")));
            return;
        }
        List<Pesanan> list = app.toko.pesananDalamRentang(dari, sampai);
        double cash = 0, qris = 0, belum = 0;
        for (Pesanan p : list) {
            if (p.getMetode() == MetodeBayar.CASH) cash += p.hitungTotal();
            else { qris += p.getPembayaran().getTerbayar(); belum += p.getPembayaran().getSisa(); }
        }
        hasil.getChildren().add(Ui.kolomSama(16, stat("Total Pendapatan", cash + qris), stat("Pendapatan Cash", cash),
                stat("Pendapatan QRIS", qris), stat("Belum Lunas (QRIS)", belum)));

        // ---- per hari ----
        TreeMap<LocalDate, double[]> perHari = new TreeMap<>(); // [jumlah, cash, qris]
        for (Pesanan p : list) {
            double[] v = perHari.computeIfAbsent(p.getTanggal().toLocalDate(), k -> new double[3]);
            v[0]++;
            if (p.getMetode() == MetodeBayar.CASH) v[1] += p.hitungTotal(); else v[2] += p.getPembayaran().getTerbayar();
        }
        double maks = perHari.values().stream().mapToDouble(v -> v[1] + v[2]).max().orElse(1);
        if (maks <= 0) maks = 1;
        HBox bars = new HBox();
        bars.setAlignment(Pos.BOTTOM_CENTER);
        bars.setMinHeight(110);
        List<LocalDate> kunci = new ArrayList<>(perHari.keySet());
        if (kunci.size() > 14) kunci = kunci.subList(kunci.size() - 14, kunci.size());
        for (LocalDate d : kunci) {
            double[] v = perHari.get(d);
            Region bar = new Region();
            bar.getStyleClass().add("bar");
            double tinggi = Math.max(6, 80 * (v[1] + v[2]) / maks);
            bar.setMinSize(36, tinggi); bar.setPrefSize(36, tinggi); bar.setMaxSize(36, tinggi);
            Label lb = Ui.label(String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue()), "bar-label");
            VBox kolom = new VBox(6, bar, lb);
            kolom.setAlignment(Pos.BOTTOM_CENTER);
            Tooltip.install(kolom, new Tooltip(Ui.tanggal(d) + ": " + Ui.rupiah(v[1] + v[2])));
            HBox.setHgrow(kolom, Priority.ALWAYS);
            kolom.setMaxWidth(Double.MAX_VALUE);
            bars.getChildren().add(kolom);
        }
        if (kunci.isEmpty()) bars.getChildren().add(Ui.hint("Tidak ada data pada rentang ini."));
        hasil.getChildren().add(Ui.kartu("Pendapatan per Hari", bars));

        // ---- rincian ----
        List<Map.Entry<LocalDate, double[]>> baris = new ArrayList<>(perHari.entrySet());
        Collections.reverse(baris);
        TableView<Map.Entry<LocalDate, double[]>> tv = Ui.tabel(FXCollections.observableArrayList(baris), "Tidak ada data pada rentang ini",
                Ui.<Map.Entry<LocalDate, double[]>>kolom("Tanggal", 120, e -> Ui.tanggal(e.getKey())),
                Ui.<Map.Entry<LocalDate, double[]>>kolom("Jumlah Pesanan", 110, e -> String.valueOf((int) e.getValue()[0])),
                Ui.<Map.Entry<LocalDate, double[]>>kolom("Cash", 110, e -> Ui.rupiah(e.getValue()[1])),
                Ui.<Map.Entry<LocalDate, double[]>>kolom("QRIS", 110, e -> Ui.rupiah(e.getValue()[2])),
                Ui.<Map.Entry<LocalDate, double[]>>kolom("Total", 110, e -> Ui.rupiah(e.getValue()[1] + e.getValue()[2])));
        VBox rincian = Ui.kartu("Rincian per Tanggal", tv);
        rincian.setSpacing(12);
        hasil.getChildren().add(rincian);
    }

    private VBox stat(String judul, double nilai) {
        VBox k = Ui.kartu(Ui.label(judul, "muted"), Ui.label(Ui.rupiah(nilai), "stat-value"));
        k.setSpacing(12);
        return k;
    }
}
