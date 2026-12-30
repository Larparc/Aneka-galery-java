package aneka.ui;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Penulis PDF teks sederhana (font Courier, A4) tanpa dependensi tambahan. */
final class PdfSederhana {
    private PdfSederhana() {}

    static void tulis(Path tujuan, List<String> baris) throws IOException {
        final int perHalaman = 60;
        List<List<String>> halaman = new ArrayList<>();
        for (int i = 0; i < baris.size(); i += perHalaman) {
            halaman.add(baris.subList(i, Math.min(baris.size(), i + perHalaman)));
        }
        if (halaman.isEmpty()) halaman.add(List.of(""));

        // objek: 1 katalog, 2 daftar halaman, 3 font, lalu (halaman, isi) berpasangan
        List<String> objek = new ArrayList<>();
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < halaman.size(); i++) kids.append(4 + i * 2).append(" 0 R ");
        objek.add("<< /Type /Catalog /Pages 2 0 R >>");
        objek.add("<< /Type /Pages /Kids [" + kids + "] /Count " + halaman.size() + " >>");
        objek.add("<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>");
        for (int i = 0; i < halaman.size(); i++) {
            int isiNo = 5 + i * 2;
            objek.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents " + isiNo + " 0 R >>");
            StringBuilder s = new StringBuilder("BT /F1 9 Tf 12 TL 40 800 Td\n");
            for (String b : halaman.get(i)) s.append('(').append(aman(b)).append(") Tj T*\n");
            s.append("ET");
            byte[] bytes = s.toString().getBytes(StandardCharsets.ISO_8859_1);
            objek.add("<< /Length " + bytes.length + " >>\nstream\n" + s + "\nendstream");
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offset = new ArrayList<>();
        out.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
        for (int i = 0; i < objek.size(); i++) {
            offset.add(out.size());
            out.write(((i + 1) + " 0 obj\n" + objek.get(i) + "\nendobj\n").getBytes(StandardCharsets.ISO_8859_1));
        }
        int xref = out.size();
        StringBuilder x = new StringBuilder("xref\n0 " + (objek.size() + 1) + "\n0000000000 65535 f \n");
        for (int o : offset) x.append(String.format("%010d 00000 n \n", o));
        x.append("trailer\n<< /Size ").append(objek.size() + 1).append(" /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF");
        out.write(x.toString().getBytes(StandardCharsets.ISO_8859_1));
        Files.write(tujuan, out.toByteArray());
    }

    private static String aman(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '–' || c == '—') c = '-';
            else if (c == '×') c = 'x';
            else if (c == '›') c = '>';
            if (c > 255) c = '?';
            if (c == '(' || c == ')' || c == '\\') b.append('\\');
            b.append(c);
        }
        return b.toString();
    }
}
