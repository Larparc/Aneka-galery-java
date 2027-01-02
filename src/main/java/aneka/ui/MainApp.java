package aneka.ui;

import aneka.model.*;
import aneka.service.LayananToko;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Kerangka aplikasi: login, sidebar menurut role, dan area konten. Tampilan mengikuti desain Figma. */
public class MainApp extends Application {

    // kunci menu
    static final String BUAT = "Buat Pesanan", RIWAYAT = "Riwayat Pesanan", KONFIRMASI = "Konfirmasi Pembayaran",
            KARYAWAN = "Kelola Karyawan", LAYANAN = "Kelola Layanan", PENDAPATAN = "Pantau Pendapatan",
            LAPORAN = "Laporan Penjualan", HUBUNGI = "Hubungi", PROFIL = "Profil Saya";

    final LayananToko toko = LayananToko.muat();
    Akun akun;
    final DraftPesanan draft = new DraftPesanan();

    private Stage stage;
    private Label lblJudul;
    private Label lblRole;
    private ScrollPane area;
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private String navAktif;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Aneka Galery Printing - Sistem Pencatatan Pesanan");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        tampilLogin();
        stage.show();
    }

    private void pasangScene(Parent root) {
        double w = stage.getScene() == null ? 1280 : stage.getScene().getWidth();
        double h = stage.getScene() == null ? 800 : stage.getScene().getHeight();
        Scene sc = new Scene(root, w, h);
        sc.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setScene(sc);
    }

    // ================= LOGIN =================
    void tampilLogin() {
        akun = null;
        Region logo = new Region();
        logo.getStyleClass().add("logo-box");
        logo.setMinSize(44, 44); logo.setMaxSize(44, 44);
        Label nama = Ui.label("Aneka Galery Printing", "bold");
        nama.setStyle("-fx-font-size: 17px;");
        VBox judul = new VBox(2, nama, Ui.muted("Sistem Pencatatan Pesanan"));
        judul.setAlignment(Pos.CENTER_LEFT);
        HBox kepala = Ui.hbox(12, logo, judul);

        TextField tfId = new TextField();
        tfId.setPromptText("Masukkan ID User");
        PasswordField pf = new PasswordField();
        pf.setPromptText("Password");
        Label err = Ui.label("", "error-text");
        err.setWrapText(true);
        err.managedProperty().bind(err.textProperty().isNotEmpty());
        Button masuk = Ui.lebar(Ui.primer("Masuk"));
        masuk.setDefaultButton(true);
        masuk.setOnAction(e -> {
            try {
                Akun a = toko.login(tfId.getText(), pf.getText());
                tampilShell(a);
            } catch (Exception ex) {
                err.setText(ex.getMessage());
            }
        });

        Label bantuan = Ui.hint("Satu akun untuk Karyawan, Pemilik / Manajer, dan Pelanggan. Menu yang tampil menyesuaikan role.");
        Label contoh = Ui.hint("Contoh akun: PMK-001, KRY-001, PLG-001 (password: password)");

        VBox card = new VBox(16, kepala, Ui.garis(), Ui.label("Login", "login-title"),
                Ui.field("ID User", tfId), Ui.field("Password", pf), err, masuk, bantuan, contoh);
        card.getStyleClass().add("login-card");
        card.setMaxHeight(Region.USE_PREF_SIZE);
        VBox.setMargin(masuk, new Insets(4, 0, 0, 0));

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: #f6f7f9;");
        pasangScene(root);
        tfId.requestFocus();
    }

    // ================= KERANGKA =================
    private String[] menuUntuk(Role r) {
        switch (r) {
            case PELANGGAN: return new String[]{BUAT, RIWAYAT, HUBUNGI};
            case KARYAWAN:  return new String[]{RIWAYAT, BUAT, KONFIRMASI, HUBUNGI};
            default:        return new String[]{RIWAYAT, BUAT, KONFIRMASI, KARYAWAN, LAYANAN, PENDAPATAN, LAPORAN, HUBUNGI, PROFIL};
        }
    }

    void tampilShell(Akun a) {
        this.akun = a;
        draft.kosongkan();
        navButtons.clear();

        // ----- sidebar -----
        Region logo = new Region();
        logo.getStyleClass().add("logo-box");
        Label nama = Ui.label("Aneka Galery\nPrinting", "logo-text");
        HBox kepala = Ui.hbox(10, logo, nama);
        VBox nav = new VBox(6);
        nav.getChildren().add(kepala);
        Region jeda = new Region();
        jeda.setMinHeight(10);
        nav.getChildren().add(jeda);
        for (String key : menuUntuk(a.getRole())) {
            Button b = new Button(key);
            b.getStyleClass().add("nav-item");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> buka(key));
            navButtons.put(key, b);
            nav.getChildren().add(b);
        }
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Region avatar = new Region();
        avatar.getStyleClass().add("avatar");
        Label uNama = Ui.label(a.getNama(), "user-name");
        Button keluar = new Button("Keluar");
        keluar.getStyleClass().add("link-keluar");
        keluar.setOnAction(e -> {
            if (Ui.konfirmasi("Keluar dari akun?",
                    "Anda akan keluar dari sesi ini dan perlu masuk lagi untuk melihat pesanan.", "Keluar", "Batal")) {
                tampilLogin();
            }
        });
        VBox uInfo = new VBox(0, uNama, keluar);
        HBox user = Ui.hbox(10, avatar, uInfo);

        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setMinWidth(240); sidebar.setPrefWidth(240); sidebar.setMaxWidth(240);
        sidebar.getChildren().addAll(nav, spacer, user);

        // ----- topbar + konten -----
        lblJudul = Ui.label("", "page-title");
        lblRole = Ui.label(a.getRole().toString(), "role-label");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(lblJudul, sp, lblRole);
        top.getStyleClass().add("topbar");
        top.setAlignment(Pos.CENTER_LEFT);

        area = new ScrollPane();
        area.setFitToWidth(true);
        area.getStyleClass().add("content-scroll");
        VBox.setVgrow(area, Priority.ALWAYS);

        VBox kanan = new VBox(top, area);
        BorderPane root = new BorderPane();
        root.setLeft(sidebar);
        root.setCenter(kanan);
        pasangScene(root);

        buka(a.getRole() == Role.PELANGGAN ? BUAT : RIWAYAT);
    }

    /** Menampilkan isi halaman di area konten dan menandai menu yang aktif. */
    void tampil(String navKey, String judul, Node isi) {
        navAktif = navKey;
        toko.simpan();
        navButtons.forEach((k, b) -> {
            b.getStyleClass().remove("active");
            if (k.equals(navKey)) b.getStyleClass().add("active");
        });
        lblJudul.setText(judul);
        VBox wrap = new VBox(16, isi);
        if (HUBUNGI.equals(navKey) && isStaf()) wrap.getChildren().add(LogWhatsApp.kartu());
        wrap.getStyleClass().add("content");
        area.setContent(wrap);
        area.setVvalue(0);
    }

    void buka(String key) {
        switch (key) {
            case BUAT:       new BuatPesananView(this).tampil(); break;
            case RIWAYAT:    new RiwayatView(this).tampil(); break;
            case KONFIRMASI: new KonfirmasiView(this).tampilAntrian(); break;
            case KARYAWAN:   new KaryawanView(this).tampil(); break;
            case LAYANAN:    new LayananView(this).tampil(); break;
            case PENDAPATAN: new PendapatanView(this).tampil(); break;
            case LAPORAN:    new LaporanView(this).tampil(); break;
            case HUBUNGI:    new HubungiView(this).tampil(); break;
            case PROFIL:     new ProfilView(this).tampil(); break;
            default: throw new IllegalArgumentException(key);
        }
    }

    void bukaKonfirmasi(Pesanan p) { new KonfirmasiView(this).tampil(p); }

    boolean isStaf() { return akun.getRole() != Role.PELANGGAN; }

    // ================= WhatsApp =================
    static HostServices host;

    void whatsapp(String kontak, String pesan) {
        String digit = kontak == null ? "" : kontak.replaceAll("[^0-9]", "");
        if (digit.startsWith("0")) digit = "62" + digit.substring(1);
        if (digit.isEmpty()) { Ui.error("Nomor kontak belum diisi"); return; }
        String url = "https://wa.me/" + digit + "?text=" + URLEncoder.encode(pesan, StandardCharsets.UTF_8).replace("+", "%20");
        if (host != null) {
            host.showDocument(url);
            LogWhatsApp.catat(akun.getId(), digit, pesan);
        }
    }

    @Override
    public void init() { host = getHostServices(); }

    @Override
    public void stop() { toko.simpan(); }

    public static void main(String[] args) { launch(args); }
}
