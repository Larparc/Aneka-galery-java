package aneka.model;

public class Pelanggan implements java.io.Serializable {
    private final int id;
    private String nama;
    private String kontak;

    public Pelanggan(int id, String nama, String kontak) {
        this.id = id;
        setNama(nama);
        this.kontak = kontak;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getKontak() { return kontak; }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public void setKontak(String kontak) { this.kontak = kontak; }

    @Override
    public String toString() { return nama + " (" + kontak + ")"; }
}
