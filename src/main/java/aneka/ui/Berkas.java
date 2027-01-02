package aneka.ui;

import aneka.model.Pesanan;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** File cetak disalin ke folder berkas/KODE-PESANAN. */
class Berkas {
    static void simpan(Pesanan p, File asal) {
        try {
            File folder = new File("berkas", p.getKode());
            Files.createDirectories(folder.toPath());
            Files.copy(asal.toPath(), new File(folder, asal.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Ui.error("Pesanan tersimpan, tetapi file gagal disalin: " + e.getMessage());
        }
    }

    static VBox kartu(Pesanan p) {
        VBox kartu = Ui.kartu("File Pesanan");
        kartu.setSpacing(8);
        File[] daftar = new File("berkas", p.getKode()).listFiles();
        if (daftar == null || daftar.length == 0) {
            kartu.getChildren().add(Ui.hint("Tidak ada file untuk pesanan ini."));
            return kartu;
        }
        for (File f : daftar) {
            Button buka = Ui.link("Buka " + f.getName());
            buka.setOnAction(e -> MainApp.host.showDocument(f.getAbsoluteFile().toURI().toString()));
            kartu.getChildren().add(buka);
        }
        return kartu;
    }
}
