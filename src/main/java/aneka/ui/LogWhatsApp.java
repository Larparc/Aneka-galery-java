package aneka.ui;

import javafx.scene.layout.VBox;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Log kontak WhatsApp (F-12), disimpan di log-whatsapp.txt. */
class LogWhatsApp {
    private static final Path FILE = Path.of("log-whatsapp.txt");

    static void catat(String idAkun, String nomor, String pesan) {
        String baris = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                + " | " + idAkun + " | " + nomor + " | " + pesan.replaceAll("\\s+", " ");
        try {
            Files.write(FILE, List.of(baris), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            Ui.error("Log WhatsApp gagal disimpan: " + e.getMessage());
        }
    }

    static VBox kartu() {
        VBox kartu = Ui.kartu("Log Kontak WhatsApp (10 terakhir)");
        kartu.setSpacing(8);
        try {
            List<String> semua = Files.exists(FILE) ? Files.readAllLines(FILE, StandardCharsets.UTF_8) : List.of();
            for (int i = semua.size() - 1; i >= Math.max(0, semua.size() - 10); i--) {
                kartu.getChildren().add(Ui.hint(semua.get(i)));
            }
            if (semua.isEmpty()) kartu.getChildren().add(Ui.hint("Belum ada kontak."));
        } catch (IOException e) {
            kartu.getChildren().add(Ui.hint("Log tidak bisa dibaca."));
        }
        return kartu;
    }
}
