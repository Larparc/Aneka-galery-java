package aneka.model;

/** Akun pengguna (login). Satu akun untuk Karyawan, Pemilik, dan Pelanggan; menu mengikuti role. */
public class Akun implements java.io.Serializable {
    private final String id;
    private String nama;
    private String kontak;
    private String email;
    private String password;
    private final Role role;

    public Akun(String id, String nama, String kontak, String email, String password, Role role) {
        this.id = id;
        this.role = role;
        setNama(nama);
        this.kontak = kontak;
        this.email = email;
        this.password = password;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getKontak() { return kontak; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong");
        this.nama = nama.trim();
    }
    public void setKontak(String kontak) { this.kontak = kontak; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) {
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password tidak boleh kosong");
        this.password = password;
    }
}
