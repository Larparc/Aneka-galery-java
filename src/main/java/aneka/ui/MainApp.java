package aneka.ui;

import aneka.model.*;
import aneka.service.LayananToko;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Optional;

public class MainApp extends Application {

    private final LayananToko toko = new LayananToko();
    private final ObservableList<ItemPesanan> itemBaru = FXCollections.observableArrayList();
    private final ObservableList<Pesanan> tabelPesanan = FXCollections.observableArrayList();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ComboBox<Pelanggan> cbPelanggan;
    private Label lblTotalBaru;
    private TableView<Pesanan> tvPesanan;
    private ComboBox<Object> cbFilter;

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane(
                tab("Pesanan Baru", buildTabPesananBaru()),
                tab("Daftar Pesanan", buildTabDaftar()),
                tab("Layanan & Harga", buildTabLayanan()));
        stage.setTitle("Aneka Galery Printing - Kasir");
        stage.setScene(new Scene(tabs, 900, 560));
        stage.show();
        muatPesanan();
    }

    private Tab tab(String judul, javafx.scene.Node isi) {
        Tab t = new Tab(judul, isi);
        t.setClosable(false);
        return t;
    }

    // ---------- Tab 1: Pesanan baru ----------
    private VBox buildTabPesananBaru() {
        cbPelanggan = new ComboBox<>(FXCollections.observableArrayList(toko.getDaftarPelanggan()));
        cbPelanggan.setPromptText("Pilih pelanggan");
        cbPelanggan.setPrefWidth(260);
        Button btnPelangganBaru = new Button("+ Pelanggan Baru");
        btnPelangganBaru.setOnAction(e -> dialogPelangganBaru());
        HBox barisPelanggan = new HBox(10, new Label("Pelanggan:"), cbPelanggan, btnPelangganBaru);
        barisPelanggan.setAlignment(Pos.CENTER_LEFT);

        Button btnTambah = new Button("+ Tambah Pesanan");
        btnTambah.setOnAction(e -> dialogTambahItem());
        HBox barisItem = new HBox(btnTambah);

        TableView<ItemPesanan> tvItem = new TableView<>(itemBaru);
        tvItem.getColumns().add(kolom("Layanan", 150, (ItemPesanan i) -> i.getLayanan().getNama()));
        tvItem.getColumns().add(kolom("Ukuran", 80, (ItemPesanan i) -> i.getUkuran().getNama()));
        tvItem.getColumns().add(kolom("Warna", 120, (ItemPesanan i) -> i.getWarna().getNama()));
        tvItem.getColumns().add(kolom("Jumlah", 80, (ItemPesanan i) -> String.valueOf(i.getJumlah())));
        tvItem.getColumns().add(kolom("Subtotal", 130, (ItemPesanan i) -> rupiah(i.hitungSubtotal())));
        VBox.setVgrow(tvItem, Priority.ALWAYS);

        lblTotalBaru = new Label("Total: Rp 0");
        lblTotalBaru.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Button btnHapus = new Button("Hapus Item Terpilih");
        Button btnSimpan = new Button("Simpan Pesanan");
        btnSimpan.setDefaultButton(true);
        HBox barisBawah = new HBox(15, btnHapus, lblTotalBaru, btnSimpan);
        barisBawah.setAlignment(Pos.CENTER_RIGHT);

        btnHapus.setOnAction(e -> {
            ItemPesanan sel = tvItem.getSelectionModel().getSelectedItem();
            if (sel != null) { itemBaru.remove(sel); updateTotalBaru(); }
        });
        btnSimpan.setOnAction(e -> {
            try {
                Pesanan p = toko.buatPesanan(cbPelanggan.getValue(), new ArrayList<>(itemBaru));
                itemBaru.clear();
                updateTotalBaru();
                muatPesanan();
                info("Pesanan #" + p.getId() + " tersimpan.\nTotal: " + rupiah(p.hitungTotal()));
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        VBox root = new VBox(12, barisPelanggan, barisItem, tvItem, barisBawah);
        root.setPadding(new Insets(15));
        return root;
    }

    private void updateTotalBaru() {
        double total = 0;
        for (ItemPesanan i : itemBaru) total += i.hitungSubtotal();
        lblTotalBaru.setText("Total: " + rupiah(total));
    }

    private void dialogTambahItem() {
        ComboBox<LayananCetak> cbLayanan = new ComboBox<>(FXCollections.observableArrayList(toko.getDaftarLayanan()));
        ComboBox<String> cbUkuran = new ComboBox<>();
        ComboBox<JenisWarna> cbWarna = new ComboBox<>(FXCollections.observableArrayList(toko.getDaftarWarna()));
        TextField tfPanjang = new TextField();
        TextField tfLebar = new TextField();
        Spinner<Integer> spJumlah = new Spinner<>(1, 10000, 1);
        spJumlah.setEditable(true);
        Label lblPanjang = new Label();
        Label lblLebar = new Label();

        // pilihan ukuran & warna menyesuaikan layanan
        cbLayanan.setOnAction(e -> {
            boolean banner = cbLayanan.getValue().getNama().equals("Banner");
            if (banner) cbUkuran.getItems().setAll("1 x 1 m", "2 x 1 m", "3 x 1 m", "Custom");
            else cbUkuran.getItems().setAll("A4", "F4", "A3", "Custom");
            cbUkuran.getSelectionModel().selectFirst();
            lblPanjang.setText(banner ? "Panjang (m):" : "Panjang (cm):");
            lblLebar.setText(banner ? "Lebar (m):" : "Lebar (cm):");
            cbWarna.getSelectionModel().selectFirst();
            cbWarna.setDisable(banner); // banner selalu full color
        });
        cbLayanan.getSelectionModel().selectFirst();
        cbLayanan.getOnAction().handle(null);

        tfPanjang.disableProperty().bind(cbUkuran.valueProperty().isNotEqualTo("Custom"));
        tfLebar.disableProperty().bind(tfPanjang.disableProperty());

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(15));
        g.addRow(0, new Label("Layanan:"), cbLayanan);
        g.addRow(1, new Label("Ukuran:"), cbUkuran);
        g.addRow(2, lblPanjang, tfPanjang);
        g.addRow(3, lblLebar, tfLebar);
        g.addRow(4, new Label("Warna:"), cbWarna);
        g.addRow(5, new Label("Jumlah:"), spJumlah);

        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Tambah Pesanan");
        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // cek input saat OK ditekan; kalau salah, popup tetap terbuka
        dlg.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            try {
                spJumlah.increment(0);
                boolean banner = cbLayanan.getValue().getNama().equals("Banner");
                String nama = cbUkuran.getValue();
                double pengali;
                if (nama.equals("Custom")) {
                    double p = Double.parseDouble(tfPanjang.getText().trim().replace(',', '.'));
                    double l = Double.parseDouble(tfLebar.getText().trim().replace(',', '.'));
                    if (!(p > 0 && l > 0)) throw new IllegalArgumentException("Ukuran harus lebih dari 0");
                    nama = tfPanjang.getText().trim() + " x " + tfLebar.getText().trim() + (banner ? " m" : " cm");
                    pengali = banner ? p * l : (p * l) / (21.0 * 29.7); // banner per m2, kertas dibanding A4
                } else if (banner) {
                    pengali = Double.parseDouble(nama.split(" ")[0]); // lebarnya 1 m
                } else {
                    pengali = 1;
                    for (UkuranKertas u : toko.getDaftarUkuran())
                        if (u.getNama().equals(nama)) pengali = u.getPengali();
                }
                JenisWarna warna = banner ? new JenisWarna("Full Color", 0) : cbWarna.getValue();
                itemBaru.add(new ItemPesanan(cbLayanan.getValue(), new UkuranKertas(nama, pengali),
                        warna, spJumlah.getValue()));
                updateTotalBaru();
            } catch (NumberFormatException nfe) {
                error("Panjang, lebar, dan jumlah harus berupa angka");
                ev.consume();
            } catch (Exception ex) {
                error(ex.getMessage());
                ev.consume();
            }
        });
        dlg.showAndWait();
    }

    private void dialogPelangganBaru() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Pelanggan Baru");
        TextField tfNama = new TextField();
        TextField tfKontak = new TextField();
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(15));
        g.addRow(0, new Label("Nama:"), tfNama);
        g.addRow(1, new Label("Kontak:"), tfKontak);
        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> hasil = dlg.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            try {
                Pelanggan p = toko.tambahPelanggan(tfNama.getText(), tfKontak.getText());
                cbPelanggan.getItems().add(p);
                cbPelanggan.setValue(p);
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        }
    }

    // ---------- Tab 2: Daftar pesanan ----------
    private VBox buildTabDaftar() {
        cbFilter = new ComboBox<>();
        cbFilter.getItems().add("Semua");
        cbFilter.getItems().addAll((Object[]) StatusPesanan.values());
        cbFilter.getSelectionModel().selectFirst();
        cbFilter.setOnAction(e -> muatPesanan());
        HBox atas = new HBox(10, new Label("Filter status:"), cbFilter);
        atas.setAlignment(Pos.CENTER_LEFT);

        tvPesanan = new TableView<>(tabelPesanan);
        tvPesanan.getColumns().add(kolom("ID", 50, (Pesanan p) -> String.valueOf(p.getId())));
        tvPesanan.getColumns().add(kolom("Tanggal", 130, (Pesanan p) -> p.getTanggal().format(FMT)));
        tvPesanan.getColumns().add(kolom("Pelanggan", 130, (Pesanan p) -> p.getPelanggan().getNama()));
        tvPesanan.getColumns().add(kolom("Item", 50, (Pesanan p) -> String.valueOf(p.getItems().size())));
        tvPesanan.getColumns().add(kolom("Total", 110, (Pesanan p) -> rupiah(p.hitungTotal())));
        tvPesanan.getColumns().add(kolom("Status", 90, (Pesanan p) -> p.getStatus().toString()));
        tvPesanan.getColumns().add(kolom("Pembayaran", 110, (Pesanan p) -> p.getPembayaran().getStatus()));
        tvPesanan.getColumns().add(kolom("Sisa", 110, (Pesanan p) -> rupiah(p.getPembayaran().getSisa())));
        VBox.setVgrow(tvPesanan, Priority.ALWAYS);

        Button btnProses = new Button("Proses");
        Button btnSelesai = new Button("Selesai");
        Button btnBatal = new Button("Batalkan");
        Button btnBayar = new Button("Catat Pembayaran");
        btnProses.setOnAction(e -> aksiStatus(StatusPesanan.DIPROSES));
        btnSelesai.setOnAction(e -> aksiStatus(StatusPesanan.SELESAI));
        btnBatal.setOnAction(e -> aksiStatus(StatusPesanan.DIBATALKAN));
        btnBayar.setOnAction(e -> aksiBayar());
        HBox bawah = new HBox(10, btnProses, btnSelesai, btnBatal, btnBayar);

        VBox root = new VBox(12, atas, tvPesanan, bawah);
        root.setPadding(new Insets(15));
        return root;
    }

    private void muatPesanan() {
        Object f = cbFilter == null ? null : cbFilter.getValue();
        StatusPesanan filter = (f instanceof StatusPesanan) ? (StatusPesanan) f : null;
        tabelPesanan.setAll(toko.cariPesanan(filter));
    }

    private void aksiStatus(StatusPesanan baru) {
        Pesanan p = tvPesanan.getSelectionModel().getSelectedItem();
        if (p == null) { error("Pilih pesanan terlebih dahulu"); return; }
        try {
            toko.ubahStatus(p, baru);
            muatPesanan();
        } catch (Exception ex) {
            error(ex.getMessage());
        }
    }

    private void aksiBayar() {
        Pesanan p = tvPesanan.getSelectionModel().getSelectedItem();
        if (p == null) { error("Pilih pesanan terlebih dahulu"); return; }
        TextInputDialog dlg = new TextInputDialog(String.valueOf((long) p.getPembayaran().getSisa()));
        dlg.setTitle("Pembayaran");
        dlg.setHeaderText("Pesanan #" + p.getId() + " - sisa " + rupiah(p.getPembayaran().getSisa()));
        dlg.setContentText("Nominal (Rp):");
        dlg.showAndWait().ifPresent(teks -> {
            try {
                toko.catatPembayaran(p, Double.parseDouble(teks.trim()));
                muatPesanan();
            } catch (NumberFormatException nfe) {
                error("Nominal harus berupa angka");
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });
    }

    // ---------- Tab 3: Layanan & harga ----------
    private VBox buildTabLayanan() {
        ObservableList<LayananCetak> data = FXCollections.observableArrayList(toko.getDaftarLayanan());
        TableView<LayananCetak> tv = new TableView<>(data);
        tv.getColumns().add(kolom("Layanan", 200, (LayananCetak l) -> l.getNama()));
        tv.getColumns().add(kolom("Harga dasar (A4)", 160, (LayananCetak l) -> rupiah(l.getHargaDasar())));
        VBox.setVgrow(tv, Priority.ALWAYS);

        Button btnUbah = new Button("Ubah Harga");
        btnUbah.setOnAction(e -> {
            LayananCetak l = tv.getSelectionModel().getSelectedItem();
            if (l == null) { error("Pilih layanan terlebih dahulu"); return; }
            TextInputDialog dlg = new TextInputDialog(String.valueOf((long) l.getHargaDasar()));
            dlg.setTitle("Ubah Harga");
            dlg.setHeaderText(l.getNama());
            dlg.setContentText("Harga baru (Rp):");
            dlg.showAndWait().ifPresent(teks -> {
                try {
                    l.setHargaDasar(Double.parseDouble(teks.trim()));
                    tv.refresh();
                } catch (NumberFormatException nfe) {
                    error("Harga harus berupa angka");
                } catch (Exception ex) {
                    error(ex.getMessage());
                }
            });
        });
        Label catatan = new Label("Rumus: subtotal = (harga dasar x pengali ukuran + tambahan warna) x jumlah. "
                + "Perubahan harga hanya berlaku untuk pesanan berikutnya.");
        catatan.setWrapText(true);

        VBox root = new VBox(12, tv, btnUbah, catatan);
        root.setPadding(new Insets(15));
        return root;
    }

    // ---------- Util ----------
    private <T> TableColumn<T, String> kolom(String judul, double lebar, java.util.function.Function<T, String> f) {
        TableColumn<T, String> c = new TableColumn<>(judul);
        c.setPrefWidth(lebar);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        return c;
    }

    private String rupiah(double v) {
        return String.format("Rp %,.0f", v).replace(',', '.');
    }

    private void error(String pesan) { new Alert(Alert.AlertType.ERROR, pesan).showAndWait(); }
    private void info(String pesan) { new Alert(Alert.AlertType.INFORMATION, pesan).showAndWait(); }

    public static void main(String[] args) { launch(args); }
}
