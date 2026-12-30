package aneka.ui;

import aneka.model.MetodeBayar;
import aneka.model.Pesanan;
import aneka.model.StatusPesanan;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

/** Pembuat komponen UI yang dipakai ulang di semua halaman (mengikuti style.css). */
final class Ui {
    private Ui() {}

    static final String[] BULAN = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};
    static final DateTimeFormatter FMT_TGL_ANGKA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static String rupiah(double v) {
        return "Rp " + NumberFormat.getInstance(new Locale("id", "ID")).format(Math.round(v));
    }

    static String tanggal(LocalDate d) {
        return String.format("%02d %s %d", d.getDayOfMonth(), BULAN[d.getMonthValue() - 1], d.getYear());
    }
    static String tanggal(LocalDateTime d) { return tanggal(d.toLocalDate()); }

    // ---------- teks ----------
    static Label label(String teks, String... kelas) {
        Label l = new Label(teks);
        l.getStyleClass().addAll(kelas);
        return l;
    }
    static Label muted(String teks) { return label(teks, "muted"); }
    static Label hint(String teks) {
        Label l = label(teks, "hint");
        l.setWrapText(true);
        return l;
    }
    static Label judulKartu(String teks) { return label(teks, "card-title"); }

    /** Pill status berwarna. jenis: belum | selesai | batal | proses */
    static Label pill(String teks, String jenis) {
        Label l = label(teks, "pill", "pill-" + jenis);
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    // ---------- tombol ----------
    static Button tombol(String teks, String kelas) {
        Button b = new Button(teks);
        b.getStyleClass().add(kelas);
        return b;
    }
    static Button primer(String teks) { return tombol(teks, "btn-primary"); }
    static Button sekunder(String teks) { return tombol(teks, "btn-secondary"); }
    static Button link(String teks) { return tombol(teks, "link"); }

    static Button lebar(Button b) {
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    // ---------- tata letak ----------
    static VBox kartu(Node... isi) {
        VBox k = new VBox(10, isi);
        k.getStyleClass().add("card");
        return k;
    }
    static VBox kartu(String judul, Node... isi) {
        VBox k = kartu(isi);
        k.getChildren().add(0, judulKartu(judul));
        return k;
    }

    /** Field berlabel (label kecil abu-abu di atas input). */
    static VBox field(String label, Node input) {
        VBox v = new VBox(6, label(label, "field-label"), input);
        if (input instanceof Region) ((Region) input).setMaxWidth(Double.MAX_VALUE);
        return v;
    }

    /** Baris "kunci ........ nilai" untuk ringkasan. */
    static HBox baris(String kunci, Node nilai) {
        Label k = label(kunci, "summary-key");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox h = new HBox(k, sp, nilai);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }
    static HBox baris(String kunci, String nilai) { return baris(kunci, label(nilai, "summary-val")); }
    static HBox barisTebal(String kunci, String nilai) { return baris(kunci, label(nilai, "summary-val", "bold")); }

    static Region garis() {
        Region r = new Region();
        r.getStyleClass().add("divider");
        return r;
    }

    static HBox hbox(double jarak, Node... isi) {
        HBox h = new HBox(jarak, isi);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    static void tumbuh(Node n) {
        HBox.setHgrow(n, Priority.ALWAYS);
        if (n instanceof Region) ((Region) n).setMaxWidth(Double.MAX_VALUE);
    }

    /** Beberapa kolom sama lebar (mis. tiga kartu atau empat statistik). */
    static HBox kolomSama(double jarak, Node... isi) {
        HBox h = new HBox(jarak);
        for (Node n : isi) {
            HBox.setHgrow(n, Priority.ALWAYS);
            if (n instanceof Region) {
                ((Region) n).setMaxWidth(Double.MAX_VALUE);
                ((Region) n).setPrefWidth(10); // lebar dibagi rata
            }
            h.getChildren().add(n);
        }
        return h;
    }

    /** Susunan dua kolom: konten utama + panel kanan selebar 320. */
    static HBox duaKolom(Node utama, Node kanan) {
        if (kanan instanceof Region) {
            ((Region) kanan).setMinWidth(320);
            ((Region) kanan).setPrefWidth(320);
            ((Region) kanan).setMaxWidth(320);
        }
        HBox.setHgrow(utama, Priority.ALWAYS);
        if (utama instanceof Region) ((Region) utama).setMaxWidth(Double.MAX_VALUE);
        HBox h = new HBox(20, utama, kanan);
        h.setAlignment(Pos.TOP_LEFT);
        return h;
    }

    static HBox duaKolomLebar(Node utama, Node kanan, double lebarKanan) {
        HBox h = duaKolom(utama, kanan);
        if (kanan instanceof Region) {
            ((Region) kanan).setMinWidth(lebarKanan);
            ((Region) kanan).setPrefWidth(lebarKanan);
            ((Region) kanan).setMaxWidth(lebarKanan);
        }
        return h;
    }

    // ---------- tabel ----------
    static <T> TableColumn<T, String> kolom(String judul, double lebar, Function<T, String> f) {
        TableColumn<T, String> c = new TableColumn<>(judul);
        c.setPrefWidth(lebar);
        c.setSortable(false);
        c.setReorderable(false);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        return c;
    }

    /** Kolom berisi komponen (pill, tautan "Ubah", tombol). */
    static <T> TableColumn<T, T> kolomNode(String judul, double lebar, Function<T, Node> f) {
        TableColumn<T, T> c = new TableColumn<>(judul);
        c.setPrefWidth(lebar);
        c.setSortable(false);
        c.setReorderable(false);
        c.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>(cd.getValue()));
        c.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                setGraphic(f.apply(item));
            }
        });
        return c;
    }

    @SafeVarargs
    static <T> TableView<T> tabel(ObservableList<T> data, String kosong, TableColumn<T, ?>... kolom) {
        TableView<T> tv = new TableView<>(data);
        tv.getColumns().addAll(kolom);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(new Label(kosong));
        tv.setFixedCellSize(40);
        tv.setSelectionModel(null); // baris tidak perlu dipilih; aksi lewat tombol di baris
        // tinggi mengikuti jumlah baris: header 34 + baris x 40 (minimal 1 baris untuk placeholder)
        tv.prefHeightProperty().bind(Bindings.createDoubleBinding(
                () -> 34 + Math.max(1, data.size()) * 40.0 + 2, data));
        tv.minHeightProperty().bind(tv.prefHeightProperty());
        tv.maxHeightProperty().bind(tv.prefHeightProperty());
        return tv;
    }

    // ---------- dialog ----------
    static void info(String judul, String pesan) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, pesan, ButtonType.OK);
        a.setTitle(judul);
        a.setHeaderText(judul);
        a.showAndWait();
    }
    static void error(String pesan) {
        Alert a = new Alert(Alert.AlertType.ERROR, pesan, ButtonType.OK);
        a.setTitle("Terjadi kesalahan");
        a.setHeaderText("Terjadi kesalahan");
        a.showAndWait();
    }
    static boolean konfirmasi(String judul, String pesan, String ya, String tidak) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pesan, new ButtonType(tidak, ButtonBar.ButtonData.CANCEL_CLOSE),
                new ButtonType(ya, ButtonBar.ButtonData.OK_DONE));
        a.setTitle(judul);
        a.setHeaderText(judul);
        ButtonType hasil = a.showAndWait().orElse(null);
        return hasil != null && hasil.getButtonData() == ButtonBar.ButtonData.OK_DONE;
    }

    static double angka(String teks, String namaField) {
        try {
            String t = teks.trim().replace("Rp", "").replace(".", "").replace(" ", "").replace(",", ".").replace("×", "").replace("+", "");
            if (t.isEmpty()) throw new NumberFormatException();
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
    }

    /** Angka desimal (mis. pengali "1,2" atau "1.2"). */
    static double desimal(String teks, String namaField) {
        try {
            String t = teks.trim().replace("×", "").replace("x", "").replace(",", ".");
            if (t.isEmpty()) throw new NumberFormatException();
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
    }

    // ---------- status pesanan ----------
    /** Label status sesuai desain: "Belum" untuk pesanan yang belum selesai. */
    static String labelStatus(StatusPesanan s) {
        switch (s) {
            case DITERIMA: return "Belum";
            case DIPROSES: return "Diproses";
            case SELESAI: return "Selesai";
            default: return "Dibatalkan";
        }
    }
    static Label pillStatus(Pesanan p) {
        String jenis;
        switch (p.getStatus()) {
            case SELESAI: jenis = "selesai"; break;
            case DIBATALKAN: jenis = "batal"; break;
            case DIPROSES: jenis = "proses"; break;
            default: jenis = "belum";
        }
        return pill(labelStatus(p.getStatus()), jenis);
    }
    /** Status lunas hanya ada untuk QRIS; Cash tidak punya status lunas. */
    static Node pillLunas(Pesanan p) {
        if (p.getMetode() != MetodeBayar.QRIS) return new Label("–");
        return p.getPembayaran().isLunas() ? pill("Lunas", "selesai") : pill("Belum Lunas", "belum");
    }

    static Insets pad(double v) { return new Insets(v); }
}
