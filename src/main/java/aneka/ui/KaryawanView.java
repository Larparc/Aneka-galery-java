package aneka.ui;

import aneka.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.stream.Collectors;

/** Halaman "Kelola Karyawan" (Figma 10), khusus Pemilik. */
class KaryawanView {
    private final MainApp app;
    private final ObservableList<Akun> data = FXCollections.observableArrayList();
    private TextField tfCari;
    private Akun diubah;       // null saat mode tambah
    private boolean aktif;     // form aktif atau tidak
    private VBox form;
    private Label judulForm;
    private TextField tfNama, tfKontak, tfEmail;
    private PasswordField pfPass;
    private Button btnSimpan, btnBatal, btnHapus;

    KaryawanView(MainApp app) { this.app = app; }

    void tampil() {
        tfCari = new TextField();
        tfCari.setPromptText("Cari...");
        tfCari.setPrefWidth(300);
        tfCari.textProperty().addListener((o, a, b) -> muat());
        Button tambah = Ui.primer("+ Tambah Karyawan");
        tambah.setOnAction(e -> mulaiForm(null));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox atas = Ui.hbox(12, tfCari, sp, tambah);

        TableView<Akun> tv = Ui.tabel(data, "Belum ada karyawan",
                Ui.<Akun>kolom("ID Karyawan", 100, Akun::getId),
                Ui.<Akun>kolom("Nama", 130, Akun::getNama),
                Ui.<Akun>kolom("Kontak", 120, Akun::getKontak),
                Ui.<Akun>kolom("Email", 130, Akun::getEmail),
                Ui.<Akun>kolom("Role", 100, a -> a.getRole().toString()),
                Ui.<Akun>kolomNode("Aksi", 80, a -> {
                    Button b = Ui.link("Ubah");
                    b.setOnAction(e -> mulaiForm(a));
                    return b;
                }));
        VBox daftar = Ui.kartu("Daftar Karyawan", tv);
        daftar.setSpacing(12);

        judulForm = Ui.judulKartu("Ubah Data Karyawan");
        tfNama = new TextField(); tfKontak = new TextField(); tfEmail = new TextField(); pfPass = new PasswordField();
        HBox fields = Ui.kolomSama(16, Ui.field("Nama", tfNama), Ui.field("Kontak", tfKontak),
                Ui.field("Email", tfEmail), Ui.field("Password", pfPass));
        btnSimpan = Ui.primer("Simpan");
        btnBatal = Ui.sekunder("Batal");
        btnHapus = Ui.tombol("Hapus Karyawan", "btn-danger");
        btnSimpan.setOnAction(e -> simpan());
        btnBatal.setOnAction(e -> tutupForm());
        btnHapus.setOnAction(e -> hapus());
        form = Ui.kartu(judulForm, fields, Ui.hbox(10, btnSimpan, btnBatal, btnHapus));
        form.setSpacing(14);

        tutupForm();
        muat();
        app.tampil(MainApp.KARYAWAN, "Kelola Karyawan", new VBox(16, atas, daftar, form));
    }

    private void muat() {
        String c = tfCari == null ? "" : tfCari.getText().trim().toLowerCase();
        data.setAll(app.toko.getKaryawan().stream()
                .filter(a -> c.isEmpty() || a.getNama().toLowerCase().contains(c) || a.getId().toLowerCase().contains(c)
                        || (a.getEmail() != null && a.getEmail().toLowerCase().contains(c)))
                .collect(Collectors.toList()));
    }

    private void aturForm(boolean aktif) {
        this.aktif = aktif;
        form.getStyleClass().remove("disabled");
        if (!aktif) form.getStyleClass().add("disabled");
        for (javafx.scene.Node n : new javafx.scene.Node[]{tfNama, tfKontak, tfEmail, pfPass, btnSimpan, btnBatal, btnHapus}) n.setDisable(!aktif);
    }

    private void mulaiForm(Akun a) {
        diubah = a;
        aturForm(true);
        judulForm.setText(a == null ? "Tambah Karyawan" : "Ubah Data Karyawan");
        tfNama.setText(a == null ? "" : a.getNama());
        tfKontak.setText(a == null ? "" : a.getKontak());
        tfEmail.setText(a == null ? "" : a.getEmail());
        pfPass.setText(a == null ? "" : a.getPassword());
        btnHapus.setDisable(a == null);
        tfNama.requestFocus();
    }

    private void tutupForm() {
        diubah = null;
        judulForm.setText("Ubah Data Karyawan");
        tfNama.setText(""); tfKontak.setText(""); tfEmail.setText(""); pfPass.setText("");
        aturForm(false);
    }

    private void simpan() {
        try {
            if (diubah == null) {
                if (pfPass.getText().isBlank()) throw new IllegalArgumentException("Password wajib diisi");
                app.toko.tambahKaryawan(tfNama.getText(), tfKontak.getText().trim(), tfEmail.getText().trim(), pfPass.getText());
            } else {
                diubah.setNama(tfNama.getText());
                diubah.setKontak(tfKontak.getText().trim());
                diubah.setEmail(tfEmail.getText().trim());
                diubah.setPassword(pfPass.getText());
            }
            muat();
            tutupForm();
        } catch (Exception ex) {
            Ui.error(ex.getMessage());
        }
    }

    private void hapus() {
        if (diubah == null) return;
        if (Ui.konfirmasi("Hapus karyawan?", diubah.getNama() + " akan dihapus dari daftar karyawan.", "Hapus", "Batal")) {
            app.toko.hapusKaryawan(diubah);
            muat();
            tutupForm();
        }
    }
}
