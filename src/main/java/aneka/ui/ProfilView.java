package aneka.ui;

import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** Ubah nama dan password sendiri (karyawan dan pemilik). */
class ProfilView {
    private final MainApp app;

    ProfilView(MainApp app) { this.app = app; }

    void tampil() {
        TextField nama = new TextField(app.akun.getNama());
        PasswordField lama = new PasswordField();
        PasswordField baru = new PasswordField();
        PasswordField ulang = new PasswordField();
        Button simpan = Ui.primer("Simpan");
        simpan.setOnAction(e -> {
            try {
                if (!app.akun.getPassword().equals(lama.getText())) throw new IllegalArgumentException("Password lama salah");
                if (nama.getText().isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong");
                if (!baru.getText().equals(ulang.getText())) throw new IllegalArgumentException("Ulangi password tidak sama");
                app.akun.setNama(nama.getText());
                if (!baru.getText().isEmpty()) app.akun.setPassword(baru.getText());
                app.toko.simpan();
                Ui.info("Profil tersimpan", "Perubahan sudah disimpan.");
                app.tampilShell(app.akun);
            } catch (Exception ex) {
                Ui.error(ex.getMessage());
            }
        });
        VBox kartu = Ui.kartu("Profil " + app.akun.getId(),
                Ui.field("Nama", nama), Ui.field("Password Lama", lama),
                Ui.field("Password Baru (kosongkan jika tidak diganti)", baru),
                Ui.field("Ulangi Password Baru", ulang), simpan);
        kartu.setSpacing(12);
        app.tampil(MainApp.PROFIL, "Profil Saya", kartu);
    }
}
