package aneka.ui;

import aneka.model.ItemPesanan;
import aneka.model.MetodeBayar;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;

/** Isian pesanan yang sedang dibuat; dipertahankan saat berpindah antara halaman Buat Pesanan dan Pembayaran. */
class DraftPesanan {
    final ObservableList<ItemPesanan> items = FXCollections.observableArrayList();
    String nama = "";
    String kontak = "";
    File berkas;
    MetodeBayar metode = MetodeBayar.CASH;

    double total() {
        double t = 0;
        for (ItemPesanan i : items) t += i.hitungSubtotal();
        return t;
    }

    void kosongkan() {
        items.clear();
        nama = "";
        kontak = "";
        berkas = null;
        metode = MetodeBayar.CASH;
    }
}
